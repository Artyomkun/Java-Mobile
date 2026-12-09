package homework.DZ_14.src.main;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String TAG = "MainActivity";

    public static final int REQUEST_ADD_NOTE = 1;
    public static final int REQUEST_EDIT_NOTE = 2;

    public static final String EXTRA_NOTE_TITLE = "note_title";
    public static final String EXTRA_NOTE_BODY = "note_body";
    public static final String EXTRA_NOTE_POSITION = "note_position";
    public static final String EXTRA_NOTE_CATEGORY = "note_category";
    public static final String EXTRA_NOTE_DATE = "note_date";
    public static final String EXTRA_NOTE_COLOR = "note_color";

    private static final String PREFERENCES_NAME = "notes";
    private static final String KEY_NOTES = "saved_notes";
    private static final String KEY_SAMPLES_ADDED = "samples_added";
    private static final String CATEGORY_PERSONAL = "ЛИЧНОЕ";
    private static final int[] CARD_COLORS = {
            0xFFFFFFFF,
            0xFFF9F6EE,
            0xFFF0F7F4,
            0xFFF6F3F9
    };

    private final List<Note> notes = new ArrayList<>();
    private NoteAdapter adapter;
    private TextView notesCount;
    private Note contextMenuNote;
    private int addedCounter = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences preferences = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE);
        notesCount = findViewById(R.id.notes_count);
        RecyclerView recyclerView = findViewById(R.id.notes_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setItemAnimator(new androidx.recyclerview.widget.DefaultItemAnimator());
        recyclerView.addItemDecoration(new NotesSpacingDecoration(
                (int) (12 * getResources().getDisplayMetrics().density)));
        adapter = new NoteAdapter();
        adapter.setMainActivity(this);
        recyclerView.setAdapter(adapter);
        adapter.setNotes(notes);

        registerForContextMenu(recyclerView);

        loadNotes(preferences);
        if (notes.isEmpty() && !preferences.getBoolean(KEY_SAMPLES_ADDED, false)) {
            addSampleNotes(preferences);
        }
        updateList();

        findViewById(R.id.add_note_button).setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, NoteEditorActivity.class);
            startActivityForResult(intent, REQUEST_ADD_NOTE);
        });
    }

    private void addSampleNotes(SharedPreferences preferences) {
        notes.add(new Note("Идеи для выходных",
                "Съездить за город, взять термос и фотоаппарат. Посмотреть маршрут до озера.",
                CATEGORY_PERSONAL, currentDate(), CARD_COLORS[1]));
        notes.add(new Note("Купить домой",
                "Лампы для кухни, кофе, свежие цветы и корм для кота.",
                "ПОКУПКИ", "ВЧЕРА · 18:20", CARD_COLORS[2]));
        notes.add(new Note("Планы на неделю",
                "Закончить проект, записаться к стоматологу и не забыть позвонить маме.",
                "ПЛАНЫ", "24 НОЯБРЯ", CARD_COLORS[3]));
        saveNotes();
        preferences.edit().putBoolean(KEY_SAMPLES_ADDED, true).apply();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.setHeaderTitle(getString(R.string.edit_note));
        menu.add(0, 1, 0, getString(R.string.edit));
        menu.add(0, 2, 0, getString(R.string.delete));
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextMenuNote == null || !notes.contains(contextMenuNote)) {
            return super.onContextItemSelected(item);
        }
        int id = item.getItemId();
        if (id == 1) {
            Note note = contextMenuNote;
            Intent intent = new Intent(MainActivity.this, NoteEditorActivity.class);
            intent.putExtra(EXTRA_NOTE_TITLE, note.getTitle());
            intent.putExtra(EXTRA_NOTE_BODY, note.getBody());
            intent.putExtra(EXTRA_NOTE_CATEGORY, note.getCategory());
            intent.putExtra(EXTRA_NOTE_DATE, note.getDate());
            intent.putExtra(EXTRA_NOTE_COLOR, note.getColor());
            intent.putExtra(EXTRA_NOTE_POSITION, notes.indexOf(note));
            startActivityForResult(intent, REQUEST_EDIT_NOTE);
            return true;
        } else if (id == 2) {
            Note note = contextMenuNote;
            notes.remove(note);
            contextMenuNote = null;
            saveNotes();
            updateList();
            Toast.makeText(this, getString(R.string.delete_note_message, note.getTitle()), Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK || data == null) {
            return;
        }
        String title = data.getStringExtra(EXTRA_NOTE_TITLE);
        String body = data.getStringExtra(EXTRA_NOTE_BODY);
        int position = data.getIntExtra(EXTRA_NOTE_POSITION, -1);

        if (title == null || title.trim().isEmpty()) {
            title = getString(R.string.untitled_note);
        }
        if (body == null) {
            body = "";
        }

        if (requestCode == REQUEST_ADD_NOTE) {
            int color = CARD_COLORS[addedCounter % CARD_COLORS.length];
            addedCounter++;
            notes.add(0, new Note(title, body, CATEGORY_PERSONAL, currentDate(), color));
        } else if (requestCode == REQUEST_EDIT_NOTE && position >= 0 && position < notes.size()) {
            Note note = notes.get(position);
            note.setTitle(title);
            note.setBody(body);
        }
        saveNotes();
        updateList();
        Toast.makeText(this, R.string.notes_saved, Toast.LENGTH_SHORT).show();
    }

    private void updateList() {
        adapter.setNotes(notes);
        notesCount.setText(getResources().getQuantityString(
                R.plurals.notes_count, notes.size(), notes.size()));
    }

    private void loadNotes(SharedPreferences preferences) {
        String saved = preferences.getString(KEY_NOTES, null);
        if (saved == null) {
            return;
        }
        try {
            JSONArray array = new JSONArray(saved);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                notes.add(new Note(
                        item.getString("title"),
                        item.getString("body"),
                        item.getString("category"),
                        item.getString("date"),
                        item.getInt("color")));
            }
        } catch (JSONException exception) {
            Log.e(TAG, "Failed to load notes", exception);
            notes.clear();
            preferences.edit().remove(KEY_NOTES).apply();
        }
    }

    private void saveNotes() {
        JSONArray array = new JSONArray();
        for (Note note : notes) {
            JSONObject item = new JSONObject();
            try {
                item.put("title", note.getTitle());
                item.put("body", note.getBody());
                item.put("category", note.getCategory());
                item.put("date", note.getDate());
                item.put("color", note.getColor());
                array.put(item);
            } catch (JSONException exception) {
                Log.e(TAG, "Failed to save note: " + note.getTitle(), exception);
            }
        }
        getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE).edit().putString(KEY_NOTES, array.toString()).apply();
    }

    private String currentDate() {
        return new SimpleDateFormat("d MMMM · HH:mm", new Locale("ru")).format(new Date()).toUpperCase(new Locale("ru"));
    }

    public void setContextMenuNote(Note note) {
        this.contextMenuNote = note;
    }
}
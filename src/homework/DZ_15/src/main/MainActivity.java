package homework.DZ_15.src.main;

import android.app.Activity;
import android.content.Intent;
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
    public static final String EXTRA_NOTE_ID = "note_id";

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
    private int contextMenuPosition = -1;
    private NotesDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new NotesDatabaseHelper(this);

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

        loadNotes();
        if (notes.isEmpty()) {
            addSampleNotes();
        }
        updateList();

        findViewById(R.id.fab_add_note).setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, NoteEditorActivity.class);
            startActivityForResult(intent, REQUEST_ADD_NOTE);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    private void addSampleNotes() {
        Note note1 = new Note("Идеи для выходных",
                "Съездить за город, взять термос и фотоаппарат. Посмотреть маршрут до озера.",
                CATEGORY_PERSONAL, currentDate(), CARD_COLORS[1]);
        dbHelper.insertNote(note1);

        Note note2 = new Note("Купить домой",
                "Лампы для кухни, кофе, свежие цветы и корм для кота.",
                "ПОКУПКИ", "ВЧЕРА · 18:20", CARD_COLORS[2]);
        dbHelper.insertNote(note2);

        Note note3 = new Note("Планы на неделю",
                "Закончить проект, записаться к стоматологу и не забыть позвонить маме.",
                "ПЛАНЫ", "24 НОЯБРЯ", CARD_COLORS[3]);
        dbHelper.insertNote(note3);

        loadNotes();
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
        if (contextMenuPosition < 0 || contextMenuPosition >= notes.size()) {
            return super.onContextItemSelected(item);
        }
        int id = item.getItemId();
        Note note = notes.get(contextMenuPosition);
        if (id == 1) {
            Intent intent = new Intent(MainActivity.this, NoteEditorActivity.class);
            intent.putExtra(EXTRA_NOTE_TITLE, note.getTitle());
            intent.putExtra(EXTRA_NOTE_BODY, note.getBody());
            intent.putExtra(EXTRA_NOTE_CATEGORY, note.getCategory());
            intent.putExtra(EXTRA_NOTE_DATE, note.getDate());
            intent.putExtra(EXTRA_NOTE_COLOR, note.getColor());
            intent.putExtra(EXTRA_NOTE_POSITION, contextMenuPosition);
            intent.putExtra(EXTRA_NOTE_ID, note.getId());
            startActivityForResult(intent, REQUEST_EDIT_NOTE);
            return true;
        } else if (id == 2) {
            dbHelper.deleteNote(note.getId());
            notes.remove(contextMenuPosition);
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
        long noteId = data.getLongExtra(EXTRA_NOTE_ID, -1);

        if (title == null) {
            title = getString(R.string.untitled_note);
        }
        if (body == null) {
            body = "";
        }

        if (requestCode == REQUEST_ADD_NOTE) {
            Note note = new Note(title, body, CATEGORY_PERSONAL, currentDate(), CARD_COLORS[notes.size() % CARD_COLORS.length]);
            dbHelper.insertNote(note);
        } else if (requestCode == REQUEST_EDIT_NOTE && noteId != -1) {
            Note note = findNoteById(noteId);
            if (note != null) {
                note.setTitle(title);
                note.setBody(body);
                dbHelper.updateNote(note);
            }
        }
        loadNotes();
        updateList();
        Toast.makeText(this, R.string.notes_saved, Toast.LENGTH_SHORT).show();
    }

    private void updateList() {
        adapter.setNotes(notes);
        notesCount.setText(getResources().getQuantityString(
                R.plurals.notes_count, notes.size(), notes.size()));
    }

    private void loadNotes() {
        notes.clear();
        notes.addAll(dbHelper.getAllNotes());
    }

    private Note findNoteById(long id) {
        for (Note note : notes) {
            if (note.getId() == id) {
                return note;
            }
        }
        return null;
    }

    private String currentDate() {
        return new SimpleDateFormat("d MMMM · HH:mm", new Locale("ru"))
                .format(new Date()).toUpperCase(new Locale("ru"));
    }

    public void setContextMenuPosition(int position) {
        this.contextMenuPosition = position;
    }
}
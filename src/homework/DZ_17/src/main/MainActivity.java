package homework.DZ_17.src.main;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.text.Editable;
import android.text.TextWatcher;

public class MainActivity extends Activity {
    private static final String CHANNEL_ID = "notes_channel";
    private static final int NOTIFICATION_ID = 1001;
    private static final int REQUEST_NOTIFICATION_PERMISSION = 100;
    public static final int REQUEST_ADD_NOTE = 1;
    public static final int REQUEST_EDIT_NOTE = 2;
    public static final String EXTRA_NOTE_TITLE = "note_title";
    public static final String EXTRA_NOTE_BODY = "note_body";
    public static final String EXTRA_NOTE_POSITION = "note_position";
    public static final String EXTRA_NOTE_CATEGORY = "note_category";
    public static final String EXTRA_NOTE_DATE = "note_date";
    public static final String EXTRA_NOTE_COLOR = "note_color";
    public static final String EXTRA_NOTE_ID = "note_id";
    private static final int[] CARD_COLORS = {
        0xFFFFFFFF,
        0xFFFFF4E6,
        0xFFE6F2EA,
        0xFFEFEAF6,
        0xFFE6EDF7
    };
    private final List<Note> notes = new ArrayList<>();
    private final List<Note> allNotes = new ArrayList<>();
    private NoteAdapter adapter;
    private TextView notesCount;
    private View emptyView;
    private TextInputEditText searchInput;
    private FloatingActionButton fabAddNote;
    private FloatingActionButton fabNotify;
    private int contextMenuPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        createNotificationChannel();
        ensureNotificationPermission();

        notesCount = findViewById(R.id.notes_count);
        emptyView = findViewById(R.id.empty_view);
        if (emptyView instanceof LinearLayout) {
            ((LinearLayout) emptyView).setVisibility(View.GONE);
        }
        searchInput = findViewById(R.id.search_input);
        fabAddNote = findViewById(R.id.fab_add_note);
        fabNotify = findViewById(R.id.fab_notify);

        RecyclerView recyclerView = findViewById(R.id.notes_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter();
        adapter.setMainActivity(this);
        recyclerView.setAdapter(adapter);

        registerForContextMenu(recyclerView);

        loadNotes();
        if (allNotes.isEmpty()) {
            addSampleNotes();
        }

        recyclerView.setVisibility(View.VISIBLE);
        if (emptyView != null) {
            emptyView.setVisibility(View.GONE);
        }

        fabAddNote.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NoteEditorActivity.class);
            intent.putExtra(NoteEditorActivity.EXTRA_COLOR, CARD_COLORS[allNotes.size() % CARD_COLORS.length]);
            startActivityForResult(intent, REQUEST_ADD_NOTE);
        });

        fabNotify.setOnClickListener(v -> notifyNotesSaved());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription(getString(R.string.notification_channel_desc));
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private boolean hasNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private void ensureNotificationPermission() {
        if (hasNotificationPermission()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                    new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_NOTIFICATION_PERMISSION);
        }
    }

    private void notifyNotesSaved() {
        if (!hasNotificationPermission()) {
            ensureNotificationPermission();
            return;
        }
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent contentIntent = PendingIntent.getActivity(
                this,
                0,
                open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String text = getString(R.string.notification_text, allNotes.size());
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_note)
                .setContentTitle(getString(R.string.notification_title))
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    private void addSampleNotes() {
        notes.add(new Note("Идеи для выходных",
                "Съездить за город, взять термос и фотоаппарат. Посмотреть маршрут до озера.",
                "ЛИЧНОЕ", "18 ДЕКАБРЯ · 12:00", CARD_COLORS[1]));
        notes.add(new Note("Купить домой",
                "Лампы для кухни, кофе, свежие цветы и корм для кота.",
                "ПОКУПКИ", "ВЧЕРА · 18:20", CARD_COLORS[2]));
        notes.add(new Note("Планы на неделю",
                "Закончить проект, записаться к стоматологу и не забыть позвонить маме.",
                "ПЛАНЫ", "24 НОЯБРЯ", CARD_COLORS[3]));
        notes.add(new Note("Покупки для дома",
                "Шторки в спальню и новые подушки для кресла.",
                "ПОКУПКИ", "12 ДЕКАБРЯ", CARD_COLORS[4]));
        allNotes.clear();
        allNotes.addAll(notes);
    }

    private void loadNotes() {
        allNotes.clear();
        allNotes.addAll(notes);
        applyFilter(searchInput == null ? "" : searchInput.getText() == null ? "" : searchInput.getText().toString().trim());
    }

    private void updateCount(int count) {
        notesCount.setText(getResources().getQuantityString(R.plurals.notes_count, count, count));
        if (emptyView != null && emptyView instanceof TextView) {
            ((TextView) emptyView).setText(count == 0 && (searchInput == null || searchInput.getText() == null || searchInput.getText().toString().trim().isEmpty()) ? R.string.empty_notes : R.string.search_empty);
        }
    }

    private void applyFilter(String query) {
        List<Note> filtered = new ArrayList<>();
        String lower = query.toLowerCase(Locale.getDefault());
        for (Note note : allNotes) {
            if (lower.isEmpty() || note.getTitle().toLowerCase(Locale.getDefault()).contains(lower) || note.getBody().toLowerCase(Locale.getDefault()).contains(lower)) {
                filtered.add(note);
            }
        }
        adapter.setNotes(filtered);
        notesCount.setText(getResources().getQuantityString(R.plurals.notes_count, filtered.size(), filtered.size()));

        if (emptyView != null) {
            boolean showEmpty = filtered.isEmpty();
            emptyView.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
            if (showEmpty && emptyView instanceof TextView) {
                ((TextView) emptyView).setText(query.isEmpty() ? R.string.empty_notes : R.string.search_empty);
            }
        }
        recyclerView().setVisibility(View.VISIBLE);
    }

    private RecyclerView recyclerView() {
        return findViewById(R.id.notes_list);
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
            notes.remove(contextMenuPosition);
            allNotes.remove(note);
            applyFilter(searchInput.getText() == null ? "" : searchInput.getText().toString().trim());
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
        String title = data.getStringExtra(NoteEditorActivity.EXTRA_TITLE);
        String body = data.getStringExtra(NoteEditorActivity.EXTRA_BODY);
        int position = data.getIntExtra(NoteEditorActivity.EXTRA_POSITION, -1);
        long noteId = data.getLongExtra(NoteEditorActivity.EXTRA_ID, -1);
        int color = data.getIntExtra(NoteEditorActivity.EXTRA_COLOR, 0xFFFFFFFF);

        if (requestCode == REQUEST_ADD_NOTE) {
            Note note = new Note(
                title.isEmpty() ? getString(R.string.untitled_note) : title,
                body,
                "ЛИЧНОЕ",
                new SimpleDateFormat("d MMMM · HH:mm", new Locale("ru")).format(new Date()).toUpperCase(new Locale("ru")),
                color
            );
            note.setId(System.currentTimeMillis());
            notes.add(note);
        } else if (requestCode == REQUEST_EDIT_NOTE) {
            Note note = findNoteById(noteId);
            if (note != null) {
                note.setTitle(title.isEmpty() ? getString(R.string.untitled_note) : title);
                note.setBody(body);
            }
        }
        applyFilter("");
    }

    private Note findNoteById(long id) {
        for (Note note : notes) {
            if (note.getId() == id) {
                return note;
            }
        }
        return null;
    }

    public void setContextMenuPosition(int position) {
        this.contextMenuPosition = position;
    }
}

package homework.DZ_17.src.main;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import homework.DZ_17.src.main.R;
import homework.DZ_17.src.main.model.Note;
import homework.DZ_17.src.main.presenter.NotesPresenter;
import homework.DZ_17.src.main.presenter.NotesPresenterImpl;
import homework.DZ_17.src.main.presenter.NotesRepository;
import homework.DZ_17.src.main.presenter.NotesView;
import homework.DZ_17.src.main.view.NoteAdapter;

public class MainActivity extends Activity implements NotesView {
    public static final int REQUEST_ADD_NOTE = 1;
    public static final int REQUEST_EDIT_NOTE = 2;
    private static final int[] CARD_COLORS = {
        0xFFFFFFFF,
        0xFFFFF4E6,
        0xFFE6F2EA,
        0xFFEFEAF6,
        0xFFE6EDF7
    };

    private NotesPresenter presenter;
    private NotesRepository repository;
    private NoteAdapter adapter;

    private TextView notesCount;
    private View emptyView;
    private TextInputEditText searchInput;
    private FloatingActionButton fabAddNote;
    private FloatingActionButton fabNotify;
    private int contextMenuPosition = -1;

    private static final int REQUEST_POST_NOTIFICATIONS = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = new NotesRepository(this);
        presenter = new NotesPresenterImpl(this, repository);

        notesCount = findViewById(R.id.notes_count);
        emptyView = findViewById(R.id.empty_view);
        searchInput = findViewById(R.id.search_input);
        fabAddNote = findViewById(R.id.fab_add_note);
        fabNotify = findViewById(R.id.fab_notify);
        fabNotify.setVisibility(View.VISIBLE);
        RecyclerView recyclerView = findViewById(R.id.notes_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter(position -> contextMenuPosition = position);
        recyclerView.setAdapter(adapter);

        registerForContextMenu(recyclerView);

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                presenter.load(s == null ? "" : s.toString().trim());
            }
        });

        fabAddNote.setOnClickListener(v -> openEditor(null, -1));
        fabNotify.setOnClickListener(v -> {
            v.startAnimation(android.view.animation.AnimationUtils.loadAnimation(this, R.anim.fab_rotate));
            requestNotificationPermission();
        });

        presenter.load("");
    }

    @Override
    protected void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }

    @Override
    public void showNotes(List<Note> notes) {
        adapter.submit(notes);
    }

    @Override
    public void showEmpty(boolean show, int matchedCount, boolean hasQuery) {
        if (emptyView == null) {
            return;
        }
        emptyView.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            if (emptyView instanceof TextView) {
                ((TextView) emptyView).setText(hasQuery ? R.string.search_empty : R.string.empty_notes);
            }
        }
        notesCount.setText(getResources().getQuantityString(R.plurals.notes_count, matchedCount, matchedCount));
    }

    @Override
    public void showNotification(String text) {
        android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showError(String message) {
        new AlertDialog.Builder(this).setTitle(R.string.error_title).setMessage(message).setPositiveButton(android.R.string.ok, null).show();
    }

    private void showToast(int messageRes) {
        android.widget.Toast.makeText(this, messageRes, android.widget.Toast.LENGTH_SHORT).show();
    }

    private void openEditor(Note existing, long id) {
        Intent intent = new Intent(this, NoteEditorActivity.class);
        if (existing != null) {
            intent.putExtra(NoteEditorActivity.EXTRA_TITLE, existing.getTitle());
            intent.putExtra(NoteEditorActivity.EXTRA_BODY, existing.getBody());
            intent.putExtra(NoteEditorActivity.EXTRA_ID, id);
            intent.putExtra(NoteEditorActivity.EXTRA_COLOR, existing.getColor());
        } else {
            intent.putExtra(NoteEditorActivity.EXTRA_COLOR, CARD_COLORS[repository.count() % CARD_COLORS.length]);
        }
        startActivityForResult(intent, existing == null ? REQUEST_ADD_NOTE : REQUEST_EDIT_NOTE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK || data == null) {
            return;
        }
        String title = data.getStringExtra(NoteEditorActivity.EXTRA_TITLE);
        String body = data.getStringExtra(NoteEditorActivity.EXTRA_BODY);
        long id = data.getLongExtra(NoteEditorActivity.EXTRA_ID, -1);
        int color = data.getIntExtra(NoteEditorActivity.EXTRA_COLOR, 0xFFFFFFFF);

        if (requestCode == REQUEST_ADD_NOTE) {
            presenter.addNote(title == null ? "" : title, body == null ? "" : body, color);
            showToast(R.string.note_added);
        } else if (requestCode == REQUEST_EDIT_NOTE && id != -1L) {
            presenter.updateNote(id, title == null ? "" : title, body == null ? "" : body, color);
            showToast(R.string.note_updated);
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_POST_NOTIFICATIONS);
        } else {
            presenter.notifySaved();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_POST_NOTIFICATIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                presenter.notifySaved();
            } else {
                showError(getString(R.string.notification_permission_denied));
            }
        }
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
        if (contextMenuPosition < 0) {
            return super.onContextItemSelected(item);
        }
        List<Note> current = adapter.getCurrentList();
        if (contextMenuPosition >= current.size()) {
            return super.onContextItemSelected(item);
        }
        Note note = current.get(contextMenuPosition);
        int id = item.getItemId();
        if (id == 1) {
            openEditor(note, note.getId());
        } else if (id == 2) {
            presenter.deleteNote(note.getId());
        }
        return true;
    }
}

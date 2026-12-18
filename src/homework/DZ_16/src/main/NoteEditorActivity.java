package homework.DZ_16.src.main;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class NoteEditorActivity extends Activity {
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_BODY = "body";
    public static final String EXTRA_POSITION = "position";
    public static final String EXTRA_ID = "id";
    public static final String EXTRA_COLOR = "color";
    private TextInputLayout titleLayout;
    private TextInputEditText titleInput;
    private TextInputEditText bodyInput;
    private LinearLayout container;
    private int position = -1;
    private long noteId = -1;
    private int noteColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_editor);

        titleLayout = findViewById(R.id.title_layout);
        titleInput = findViewById(R.id.title_input);
        bodyInput = findViewById(R.id.body_input);
        container = findViewById(R.id.editor_container);

        noteColor = getIntent().getIntExtra(EXTRA_COLOR, 0xFFFFFFFF);
        position = getIntent().getIntExtra(EXTRA_POSITION, -1);
        noteId = getIntent().getLongExtra(EXTRA_ID, -1);

        if (getIntent().hasExtra(EXTRA_TITLE)) {
            ((TextView) findViewById(R.id.editor_title)).setText(R.string.edit_note);
            titleInput.setText(getIntent().getStringExtra(EXTRA_TITLE));
            bodyInput.setText(getIntent().getStringExtra(EXTRA_BODY));
        } else {
            ((TextView) findViewById(R.id.editor_title)).setText(R.string.new_note);
        }

        applyCardBackground();

        findViewById(R.id.cancel_button).setOnClickListener(v -> {
            setResult(Activity.RESULT_CANCELED);
            finish();
        });

        findViewById(R.id.save_button).setOnClickListener(v -> save());
    }

    private void applyCardBackground() {
        if (noteColor != 0) {
            container.setBackgroundColor(noteColor);
        }
    }

    private void save() {
        String title = titleInput.getText() == null ? "" : titleInput.getText().toString().trim();
        String body = bodyInput.getText() == null ? "" : bodyInput.getText().toString().trim();

        if (title.isEmpty()) {
            titleLayout.setError(getString(R.string.error_title_required));
            titleInput.requestFocus();
            return;
        }
        titleLayout.setError(null);

        android.content.Intent result = new android.content.Intent();
        result.putExtra(EXTRA_TITLE, title);
        result.putExtra(EXTRA_BODY, body);
        result.putExtra(EXTRA_POSITION, position);
        result.putExtra(EXTRA_ID, noteId);
        result.putExtra(EXTRA_COLOR, noteColor);
        setResult(Activity.RESULT_OK, result);
        finish();
    }
}

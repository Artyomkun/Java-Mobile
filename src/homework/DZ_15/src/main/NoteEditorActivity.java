package homework.DZ_15.src.main;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class NoteEditorActivity extends Activity {

    private EditText titleInput;
    private EditText bodyInput;
    private int position = -1;
    private long noteId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_editor);

        titleInput = findViewById(R.id.title_input);
        bodyInput = findViewById(R.id.body_input);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(MainActivity.EXTRA_NOTE_TITLE)) {
            ((TextView) findViewById(R.id.editor_title)).setText(getString(R.string.edit_note));
            titleInput.setText(intent.getStringExtra(MainActivity.EXTRA_NOTE_TITLE));
            bodyInput.setText(intent.getStringExtra(MainActivity.EXTRA_NOTE_BODY));
            position = intent.getIntExtra(MainActivity.EXTRA_NOTE_POSITION, -1);
            noteId = intent.getLongExtra(MainActivity.EXTRA_NOTE_ID, -1);
        } else {
            ((TextView) findViewById(R.id.editor_title)).setText(getString(R.string.new_note));
        }

        findViewById(R.id.cancel_button).setOnClickListener(v -> {
            setResult(Activity.RESULT_CANCELED);
            finish();
        });

        findViewById(R.id.save_button).setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            String body = bodyInput.getText().toString().trim();

            Intent result = new Intent();
            result.putExtra(MainActivity.EXTRA_NOTE_TITLE, title);
            result.putExtra(MainActivity.EXTRA_NOTE_BODY, body);
            result.putExtra(MainActivity.EXTRA_NOTE_POSITION, position);
            result.putExtra(MainActivity.EXTRA_NOTE_ID, noteId);
            setResult(Activity.RESULT_OK, result);
            finish();
        });
    }
}
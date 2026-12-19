package homework.DZ_17.src.main.presenter;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import homework.DZ_17.src.main.MainActivity;
import homework.DZ_17.src.main.R;
import homework.DZ_17.src.main.model.Note;
import java.util.ArrayList;
import java.util.List;

/** Хранилище и канал уведомлений. Для учебного проекта данные живут в памяти. */
public class NotesRepository {

    private static final String TAG = "NotesRepository";

    public static final String CHANNEL_ID = "notes_channel";
    public static final int NOTIFICATION_ID = 1001;

    private final List<Note> notes = new ArrayList<>();
    private final Context context;

    public NotesRepository(Context context) {
        this.context = context.getApplicationContext();
        createChannel();
    }

    public List<Note> getAll() {
        return new ArrayList<>(notes);
    }

    public Note findById(long id) {
        for (Note note : notes) {
            if (note.getId() == id) {
                return note;
            }
        }
        return null;
    }

    public void add(Note note) {
        if (note.getId() == 0L) {
            note.setId(System.currentTimeMillis());
        }
        notes.add(note);
    }

    public void update(Note note) {
        Note existing = findById(note.getId());
        if (existing != null) {
            existing.setTitle(note.getTitle());
            existing.setBody(note.getBody());
            existing.setColor(note.getColor());
        }
    }

    public boolean deleteById(long id) {
        return notes.removeIf(note -> note.getId() == id);
    }

    public List<Note> filter(String query) {
        List<Note> result = new ArrayList<>();
        String lower = query == null ? "" : query.toLowerCase();
        for (Note note : notes) {
            if (lower.isEmpty()
                    || note.getTitle().toLowerCase().contains(lower)
                    || note.getBody().toLowerCase().contains(lower)) {
                result.add(note);
            }
        }
        return result;
    }

    public int count() {
        return notes.size();
    }

    public void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription(context.getString(R.string.notification_channel_desc));
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public boolean hasPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    public void notifySaved(int total) {
        if (!hasPermission()) {
            Log.w(TAG, "Notification id=" + NOTIFICATION_ID
                    + " skipped: POST_NOTIFICATIONS permission not granted");
            return;
        }
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                0,
                open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String text = context.getString(R.string.notification_text, total);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_note)
                .setContentTitle(context.getString(R.string.notification_title))
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build());
        Log.d(TAG, "Notification shown: id=" + NOTIFICATION_ID + ", total notes=" + total);
    }
}

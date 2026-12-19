package homework.DZ_17.src.main.presenter;

import homework.DZ_17.src.main.model.Note;
import java.util.List;

public interface NotesView {
    void showNotes(List<Note> notes);
    void showEmpty(boolean show, int matchedCount, boolean hasQuery);
    void showNotification(String text);
    void showError(String message);
}

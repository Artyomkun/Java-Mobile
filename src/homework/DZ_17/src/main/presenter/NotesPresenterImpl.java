package homework.DZ_17.src.main.presenter;

import android.content.Context;
import homework.DZ_17.src.main.model.Note;
import java.util.List;

/** MVP-презентер: связывает View и Repository, держит текущий запрос. */
public class NotesPresenterImpl implements NotesPresenter {

    private final NotesView view;
    private final NotesRepository repository;
    private String currentQuery = "";

    public NotesPresenterImpl(NotesView view, NotesRepository repository) {
        this.view = view;
        this.repository = repository;
    }

    @Override
    public void load(String query) {
        currentQuery = query == null ? "" : query;
        List<Note> filtered = repository.filter(currentQuery);
        view.showNotes(filtered);
        view.showEmpty(filtered.isEmpty(), filtered.size(), !currentQuery.isEmpty());
    }

    @Override
    public void addNote(String title, String body, int color) {
        Note note = new Note(
                title.isEmpty() ? "Без названия" : title,
                body,
                "ЛИЧНОЕ",
                "",
                color);
        repository.add(note);
        load(currentQuery);
    }

    @Override
    public void updateNote(long id, String title, String body, int color) {
        Note note = repository.findById(id);
        if (note == null) {
            view.showError("Заметка не найдена");
            return;
        }
        note.setTitle(title.isEmpty() ? "Без названия" : title);
        note.setBody(body);
        note.setColor(color);
        repository.update(note);
        load(currentQuery);
    }

    @Override
    public void deleteNote(long id) {
        repository.deleteById(id);
        load(currentQuery);
    }

    @Override
    public void notifySaved() {
        repository.notifySaved(repository.count());
    }

    @Override
    public void detach() {
        // В учебной версии нет состояния, которое нужно сбрасывать.
    }
}

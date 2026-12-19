package homework.DZ_17.src.main.presenter;

import homework.DZ_17.src.main.model.Note;

/** Контракт презентера: логика приложения и запросы к данным. */
public interface NotesPresenter {
    void load(String query);

    void addNote(String title, String body, int color);

    void updateNote(long id, String title, String body, int color);

    void deleteNote(long id);

    void notifySaved();

    void detach();
}

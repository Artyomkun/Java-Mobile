package homework.DZ_17.src.main.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

import homework.DZ_17.src.main.R;
import homework.DZ_17.src.main.model.Note;

/**
 * Адаптер списка: только отображение, никакой логики.
 * Долгое нажатие (контекстное меню) отдаётся наружу через интерфейс.
 */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    public interface OnNoteLongClickListener {
        void onNoteLongClick(int position);
    }

    private final List<Note> notes = new ArrayList<>();
    private final OnNoteLongClickListener listener;

    public NoteAdapter(OnNoteLongClickListener listener) {
        this.listener = listener;
    }

    private final java.util.List<Note> current = new ArrayList<>();

    public java.util.List<Note> getCurrentList() {
        return notes;
    }

    public void submit(List<Note> newNotes) {
        notes.clear();
        if (newNotes != null) {
            notes.addAll(newNotes);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);
        holder.title.setText(note.getTitle());
        holder.body.setText(note.getBody());
        holder.category.setText(note.getCategory());
        holder.date.setText(note.getDate());
        holder.card.setCardBackgroundColor(note.getColor());

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onNoteLongClick(holder.getBindingAdapterPosition());
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final TextView title;
        final TextView body;
        final TextView category;
        final TextView date;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.note_card);
            title = itemView.findViewById(R.id.note_title);
            body = itemView.findViewById(R.id.note_body);
            category = itemView.findViewById(R.id.note_category);
            date = itemView.findViewById(R.id.note_date);
        }
    }
}

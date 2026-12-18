package homework.DZ_17.src.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;


public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {
    private final List<Note> notes = new ArrayList<>();
    private MainActivity mainActivity;

    public void setMainActivity(MainActivity activity) {
        this.mainActivity = activity;
    }

    public void setNotes(List<Note> newNotes) {
        notes.clear();
        notes.addAll(newNotes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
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
            if (mainActivity != null) {
                mainActivity.setContextMenuPosition(holder.getBindingAdapterPosition());
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        final com.google.android.material.card.MaterialCardView card;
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

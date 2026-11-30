package ru.mirea.pavlovve.fragmentapp.ui;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.pavlovve.fragmentapp.R;

/** Адаптер списка дел: показывает статус и позволяет переключать выполнение. */
public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoHolder> {

    public interface Listener {
        void onTaskChecked(int position);
    }

    private final List<TodoTask> tasks = new ArrayList<>();
    private final Listener listener;

    public TodoAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<TodoTask> newTasks) {
        tasks.clear();
        tasks.addAll(newTasks);
        notifyDataSetChanged();
    }

    public void toggle(int position) {
        if (position < 0 || position >= tasks.size()) {
            return;
        }
        tasks.get(position).toggle();
        notifyItemChanged(position);
    }

    public int getDoneCount() {
        int done = 0;
        for (TodoTask task : tasks) {
            if (task.isDone()) {
                done++;
            }
        }
        return done;
    }

    @NonNull
    @Override
    public TodoHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new TodoHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoHolder holder, int position) {
        TodoTask task = tasks.get(position);
        holder.checkBox.setChecked(task.isDone());
        holder.title.setText(task.getTitle());
        holder.status.setText(task.isDone() ? R.string.status_done : R.string.status_pending);
        holder.status.setTextColor(holder.itemView.getContext().getColor(
                task.isDone() ? R.color.success : R.color.text_secondary));

        int flags = holder.title.getPaintFlags();
        if (task.isDone()) {
            holder.title.setPaintFlags(flags | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.title.setAlpha(0.6f);
        } else {
            holder.title.setPaintFlags(flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.title.setAlpha(1f);
        }

        holder.itemView.setOnClickListener(v -> {
            int adapterPosition = holder.getBindingAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION) {
                listener.onTaskChecked(adapterPosition);
            }
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TodoHolder extends RecyclerView.ViewHolder {
        final MaterialCheckBox checkBox;
        final TextView title;
        final TextView status;

        TodoHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkTask);
            title = itemView.findViewById(R.id.textTask);
            status = itemView.findViewById(R.id.textStatus);
        }
    }
}

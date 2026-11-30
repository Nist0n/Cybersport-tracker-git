package ru.mirea.pavlovve.fragmentapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.pavlovve.fragmentapp.R;

/**
 * Фрагмент со списком дел и отметкой выполнения.
 *
 * <p>Номер студента приходит через {@link Bundle} и читается строго через
 * {@link #requireArguments()}, чтобы фрагмент нельзя было создать без аргументов.</p>
 */
public class TodoListFragment extends Fragment {

    private static final String ARG_STUDENT_NUMBER = "my_number_student";

    private TodoAdapter adapter;
    private TextView studentNumberView;
    private TextView progressView;
    private LinearProgressIndicator progressBar;

    public static TodoListFragment newInstance(int studentNumber) {
        Bundle arguments = new Bundle();
        arguments.putInt(ARG_STUDENT_NUMBER, studentNumber);
        TodoListFragment fragment = new TodoListFragment();
        fragment.setArguments(arguments);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_todo_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int studentNumber = requireArguments().getInt(ARG_STUDENT_NUMBER, 0);

        studentNumberView = view.findViewById(R.id.textStudentNumber);
        progressView = view.findViewById(R.id.textProgress);
        progressBar = view.findViewById(R.id.progressBar);
        studentNumberView.setText(getString(R.string.student_number, studentNumber));

        RecyclerView recyclerView = view.findViewById(R.id.recyclerTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TodoAdapter(this::onTaskChecked);
        recyclerView.setAdapter(adapter);

        adapter.submitList(buildTasks());
        updateProgress();
    }

    private List<TodoTask> buildTasks() {
        List<TodoTask> tasks = new ArrayList<>();
        tasks.add(new TodoTask("Изучить жизненный цикл фрагмента", true));
        tasks.add(new TodoTask("Передать номер студента через Bundle", true));
        tasks.add(new TodoTask("Добавить фрагмент программно через FragmentManager", false));
        tasks.add(new TodoTask("Реализовать список дел с отметкой выполнения", false));
        tasks.add(new TodoTask("Сделать скриншот результата для отчёта", false));
        return tasks;
    }

    private void onTaskChecked(int position) {
        adapter.toggle(position);
        updateProgress();
    }

    private void updateProgress() {
        int total = adapter.getItemCount();
        int done = adapter.getDoneCount();
        progressView.setText(getString(R.string.progress, done, total));
        progressBar.setProgress(total == 0 ? 0 : done * 100 / total);
    }
}

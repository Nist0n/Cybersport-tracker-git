package ru.mirea.pavlovve.fragmentapp;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import ru.mirea.pavlovve.fragmentapp.ui.TodoListFragment;

/**
 * Хост-активность практики №6.
 *
 * <p>Фрагмент не прописан в XML через {@code android:name} — он добавляется
 * программно через FragmentManager, а номер студента передаётся в Bundle.</p>
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG_LIST = "todo_list";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.mainRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        if (savedInstanceState == null) {
            TodoListFragment fragment =
                    TodoListFragment.newInstance(getResources().getInteger(R.integer.my_number_student));
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, fragment, TAG_LIST)
                    .commit();
        }
    }
}

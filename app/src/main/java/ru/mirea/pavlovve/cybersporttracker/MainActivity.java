package ru.mirea.pavlovve.cybersporttracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import ru.mirea.pavlovve.cybersporttracker.presentation.LoginActivity;
import ru.mirea.pavlovve.cybersporttracker.presentation.favorites.FavoritesFragment;
import ru.mirea.pavlovve.cybersporttracker.presentation.profile.ProfileFragment;
import ru.mirea.pavlovve.cybersporttracker.presentation.teamdetails.TeamDetailsFragment;
import ru.mirea.pavlovve.cybersporttracker.presentation.teams.TeamsFragment;

/**
 * Activity-хост для фрагментов приложения.
 *
 * <p>Экраны «Команды», «Избранное» и «Профиль» — отдельные фрагменты,
 * переключаемые через BottomNavigationView. Карточка команды открывается
 * транзакцией с {@code addToBackStack()}, поэтому системная кнопка «Назад»
 * возвращает к предыдущему экрану.</p>
 */
public class MainActivity extends AppCompatActivity {

    private static final String DETAILS_TAG = "team_details";

    private BottomNavigationView bottomNavigation;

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

        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setOnItemSelectedListener(item -> {
            openTab(item.getItemId());
            return true;
        });

        if (savedInstanceState == null) {
            openTab(R.id.nav_teams);
        } else {
            syncBottomNavWithRestoredFragment();
        }
    }

    /** После поворота экрана восстанавливает подсветку вкладки без новой транзакции. */
    private void syncBottomNavWithRestoredFragment() {
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        int itemId = R.id.nav_teams;
        if (current instanceof FavoritesFragment) {
            itemId = R.id.nav_favorites;
        } else if (current instanceof ProfileFragment) {
            itemId = R.id.nav_profile;
        }
        bottomNavigation.getMenu().findItem(itemId).setChecked(true);
    }

    private void openTab(int itemId) {
        Class<? extends Fragment> target = tabFragment(itemId);
        FragmentManager fragmentManager = getSupportFragmentManager();
        Fragment current = fragmentManager.findFragmentById(R.id.fragmentContainer);
        if (current != null && target.isInstance(current)) {
            setBottomNavVisible(true);
            return;
        }
        fragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        fragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, target, null)
                .commit();
        setBottomNavVisible(true);
    }

    private Class<? extends Fragment> tabFragment(int itemId) {
        if (itemId == R.id.nav_favorites) {
            return FavoritesFragment.class;
        }
        if (itemId == R.id.nav_profile) {
            return ProfileFragment.class;
        }
        return TeamsFragment.class;
    }

    /** Открывает карточку команды и добавляет транзакцию в бэк-стек. */
    public void openTeamDetails(int teamId) {
        setBottomNavVisible(false);
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, TeamDetailsFragment.newInstance(teamId),
                        DETAILS_TAG)
                .addToBackStack(DETAILS_TAG)
                .commit();
    }

    /** Нижняя навигация скрывается на экране карточки, чтобы не мешать контенту. */
    public void setBottomNavVisible(boolean visible) {
        int visibility = visible ? View.VISIBLE : View.GONE;
        bottomNavigation.setVisibility(visibility);
        findViewById(R.id.navigationDivider).setVisibility(visibility);
    }

    public void openLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}

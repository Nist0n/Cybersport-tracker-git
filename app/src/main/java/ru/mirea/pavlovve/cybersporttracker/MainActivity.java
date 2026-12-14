package ru.mirea.pavlovve.cybersporttracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import ru.mirea.pavlovve.cybersporttracker.presentation.LoginActivity;

/**
 * Главная Activity приложения Cybersport Tracker.
 *
 * <p>Навигация реализована через Android Navigation Component: NavHostFragment
 * с графом {@code nav_main} и BottomNavigationView, связанный с NavController
 * через {@link NavigationUI}. Экран деталей команды является вложенным пунктом
 * назначения, поэтому нижняя панель на нём скрывается.</p>
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;
    private NavController navController;
    private AppBarConfiguration appBarConfiguration;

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

        NavHostFragment navHostFragment = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.navHostFragment);
        if (navHostFragment == null) {
            throw new IllegalStateException("NavHostFragment не найден");
        }
        navController = navHostFragment.getNavController();
        bottomNavigation = findViewById(R.id.bottomNavigation);

        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.teamsFragment,
                R.id.favoritesFragment,
                R.id.logosFragment,
                R.id.profileFragment)
                .build();

        NavigationUI.setupWithNavController(bottomNavigation, navController);
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            boolean topLevel = appBarConfiguration.getTopLevelDestinations()
                    .contains(destination.getId());
            setBottomNavVisible(topLevel);
        });
    }

    /** Открывает экран детальной информации о команде через NavController. */
    public void openTeamDetails(int teamId) {
        Bundle arguments = new Bundle();
        arguments.putInt("teamId", teamId);
        navController.navigate(R.id.teamDetailsFragment, arguments);
    }

    /** Показывает или скрывает нижнюю навигацию для вложенных экранов. */
    public void setBottomNavVisible(boolean visible) {
        int visibility = visible ? View.VISIBLE : View.GONE;
        if (bottomNavigation != null) {
            bottomNavigation.setVisibility(visibility);
        }
        View divider = findViewById(R.id.navigationDivider);
        if (divider != null) {
            divider.setVisibility(visibility);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }

    public void openLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}

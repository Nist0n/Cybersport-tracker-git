package ru.mirea.pavlovve.navigationdrawerapp;

import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.navigation.NavigationView;

/**
 * Главный экран приложения с боковым меню (Navigation Drawer).
 *
 * <p>NavController связывается одновременно с Toolbar (кнопка-гамбургер и
 * заголовок) и с NavigationView. При открытом меню системная кнопка «Назад»
 * закрывает его, а не выходит из приложения.</p>
 */
public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private OnBackPressedCallback drawerBackCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        NavHostFragment host = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.navHostFragment);
        if (host == null) {
            throw new IllegalStateException("NavHostFragment не найден");
        }
        NavController navController = host.getNavController();
        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);

        AppBarConfiguration configuration = new AppBarConfiguration.Builder(
                R.id.homeFragment,
                R.id.tournamentsFragment,
                R.id.teamsFragment,
                R.id.aboutFragment)
                .setOpenableLayout(drawerLayout)
                .build();

        NavigationUI.setupActionBarWithNavController(this, navController, configuration);
        NavigationUI.setupWithNavController(navigationView, navController);

        View contentRoot = findViewById(R.id.contentRoot);
        ViewCompat.setOnApplyWindowInsetsListener(contentRoot, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        ViewCompat.setOnApplyWindowInsetsListener(navigationView, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        drawerBackCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                drawerLayout.closeDrawers();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, drawerBackCallback);
        drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(android.view.View drawerView) {
                drawerBackCallback.setEnabled(true);
            }

            @Override
            public void onDrawerClosed(android.view.View drawerView) {
                drawerBackCallback.setEnabled(false);
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavHostFragment host = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.navHostFragment);
        if (host == null) {
            return super.onSupportNavigateUp();
        }
        return NavigationUI.navigateUp(host.getNavController(), drawerLayout)
                || super.onSupportNavigateUp();
    }
}

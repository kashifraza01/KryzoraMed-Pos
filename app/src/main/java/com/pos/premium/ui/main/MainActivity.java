package com.pos.premium.ui.main;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.pos.premium.R;
import com.pos.premium.utils.SessionManager;

public class MainActivity extends AppCompatActivity {
    private NavController navController;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        sessionManager = new SessionManager(this);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_placeholder) return false;
                navigateTopLevel(id);
                return true;
            });

            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                int destId = destination.getId();
                if (bottomNav.getMenu().findItem(destId) != null) {
                    bottomNav.getMenu().findItem(destId).setChecked(true);
                }
            });

            FloatingActionButton centerFab = findViewById(R.id.fabCenterProduct);
            if (centerFab != null) {
                centerFab.setOnClickListener(v -> navigateTopLevel(R.id.productsFragment));
            }
        }
    }

    public void navigateTopLevel(int destinationId) {
        if (navController == null) return;
        if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == destinationId) return;
        NavOptions options = new NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setRestoreState(true)
                .setPopUpTo(R.id.dashboardFragment, false, true)
                .build();
        try {
            navController.navigate(destinationId, null, options);
        } catch (Exception ignored) {
            navController.navigate(destinationId);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        return (navController != null && navController.navigateUp()) || super.onSupportNavigateUp();
    }
}
package com.pos.premium.ui.main;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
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
            NavigationUI.setupWithNavController(bottomNav, navController);

            FloatingActionButton centerFab = findViewById(R.id.fabCenterProduct);
            if (centerFab != null) {
                centerFab.setOnClickListener(v -> {
                    int target = sessionManager.isCashier() ? R.id.posFragment : R.id.productsFragment;
                    navController.navigate(target);
                });
            }

            if (sessionManager.isCashier() && bottomNav.getMenu().findItem(R.id.productsFragment) != null) {
                bottomNav.getMenu().findItem(R.id.productsFragment).setEnabled(false);
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        return (navController != null && navController.navigateUp()) || super.onSupportNavigateUp();
    }
}
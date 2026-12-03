package com.example.lasatlahi; // Make sure this is your correct package

import android.os.Bundle;
import android.view.View; // Import View

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.splashscreen.SplashScreen; // <-- **** ADD THIS IMPORT ****
import androidx.core.view.WindowCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import androidx.navigation.NavOptions;

import com.example.lasatlahi.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // --- **** STEP 1: Install SplashScreen *FIRST* **** ---
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        // --- **** END OF STEP 1 **** ---

        // --- STEP 2: Call super.onCreate() ---
        super.onCreate(savedInstanceState);

        // Force light mode across the app
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        // Initialize session manager
        sessionManager = new SessionManager(this);

        // Avoid drawing under the status bar so titles are fully visible
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        // --- STEP 3: Set content view ---
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Your NavHostFragment ID needs to match what's in your activity_main.xml
        // Common IDs are nav_host_fragment, nav_host_fragment_activity_main, etc.
        // Let's assume it's R.id.nav_host_fragment_container based on your original code
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_container);

        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();

            // Ensure bottom nav visibility is controlled by destination
            binding.bottomNavView.setVisibility(View.GONE);

            // Check if user is already logged in
            if (sessionManager.hasValidSession()) {
                int userId = sessionManager.getUserId();
                boolean hasPreferences = sessionManager.arePreferencesSetForUser(userId);

                // Clear any Start/Login destinations from back stack so back won't return there
                NavOptions rootAsHome = new NavOptions.Builder()
                        .setLaunchSingleTop(true)
                        .setRestoreState(true)
                        .setPopUpTo(navController.getGraph().getStartDestinationId(), true)
                        .build();

                if (hasPreferences) {
                    navController.navigate(R.id.navigation_home, null, rootAsHome);
                } else {
                    navController.navigate(R.id.previewFragment, null, rootAsHome);
                }
            }

            // Setup BottomNavigationView with NavController (base wiring)
            NavigationUI.setupWithNavController(binding.bottomNavView, navController);

            // Ensure multiple back stacks with saved state to avoid recreating Home on tab switches
            binding.bottomNavView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                // If already on the destination, ignore
                if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == itemId) {
                    return true;
                }

                NavOptions.Builder builder = new NavOptions.Builder()
                        .setLaunchSingleTop(true)
                        .setRestoreState(true)
                        .setEnterAnim(0)
                        .setExitAnim(0)
                        .setPopEnterAnim(0)
                        .setPopExitAnim(0);

                // Pop up to the start destination, saving state of intermediate destinations
                builder.setPopUpTo(navController.getGraph().getStartDestinationId(), false, true);

                try {
                    navController.navigate(itemId, null, builder.build());
                    return true;
                } catch (Exception e) {
                    return false;
                }
            });

            // When reselecting the current tab, pop to its start destination without recreation
            binding.bottomNavView.setOnItemReselectedListener(item -> {
                navController.popBackStack(item.getItemId(), false);
            });

            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                int destinationId = destination.getId();
                if (destinationId == R.id.navigation_home ||
                        destinationId == R.id.navigation_favorites ||
                        destinationId == R.id.navigation_settings) {
                    binding.bottomNavView.setVisibility(View.VISIBLE);
                } else {
                    binding.bottomNavView.setVisibility(View.GONE);
                }
            });
        }

        // Optional: Keep splash screen on for a condition (usually for data loading)
        // splashScreen.setKeepOnScreenCondition(() -> {
        //     // Return true to keep the splash screen on, false to dismiss it
        //     // Example: return !viewModel.isDataReady(); // assuming viewModel has some data loading flag
        //     return false; // For now, dismiss it immediately after setup
        // });
    }
}


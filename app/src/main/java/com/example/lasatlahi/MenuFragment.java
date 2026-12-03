package com.example.lasatlahi;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.example.lasatlahi.databinding.FragmentMenuBinding;
import com.example.lasatlahi.models.User;

public class MenuFragment extends Fragment {

    private FragmentMenuBinding binding;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    public MenuFragment() {

    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        databaseHelper = new DatabaseHelper(requireContext());
        sessionManager = new SessionManager(requireContext());
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment using View Binding
        binding = FragmentMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Load user data from session
        if (sessionManager.isLoggedIn()) {
            // Display user information
            binding.textViewUserFullName.setText(sessionManager.getFullName());
            binding.textViewUsername.setText("@" + sessionManager.getUsername());
            binding.textViewUserEmail.setText(sessionManager.getEmail());
            
            // Load saved rating if available
            float savedRating = sessionManager.getUserRating();
            if (savedRating > 0) {
                binding.ratingBarApp.setRating(savedRating);
            }
        } else {
            // Default values when not logged in
            binding.textViewUserFullName.setText("Guest User");
            binding.textViewUsername.setText("@guest");
            binding.textViewUserEmail.setText("Sign in to view account details");
        }

        binding.ratingBarApp.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                if (fromUser) {
                    Toast.makeText(getContext(), "You rated: " + rating + " stars", Toast.LENGTH_SHORT).show();
                    // Save rating to session
                    sessionManager.saveUserRating(rating);
                }
            }
        });

        // Setup logout button
        binding.buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show confirmation dialog
                showLogoutConfirmationDialog();
            }
        });

        // Setup delete account text view
        binding.textViewDeleteAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDeleteAccountConfirmationDialog();
            }
        });

        // Handle back button press
        setupBackButtonHandler(view);
    }

    private void setupBackButtonHandler(View view) {
        // Set up back button handling
        view.setFocusableInTouchMode(true);
        view.requestFocus();
        view.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == android.view.KeyEvent.KEYCODE_BACK && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                showLogoutConfirmationDialog();
                return true;
            }
            return false;
        });
    }

    private void showLogoutConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes, Logout", (dialog, which) -> {
                    // Clear session data
                    sessionManager.logoutUser();
                    // Navigate to login screen and clear the entire back stack
                    Navigation.findNavController(requireView()).navigate(R.id.action_menuFragment_to_loginFragment);
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    // Do nothing, just dismiss the dialog
                    dialog.dismiss();
                })
                .setCancelable(true);
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void showDeleteAccountConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? This action cannot be undone and all your data will be permanently lost.")
                .setPositiveButton("Yes, Delete", (dialog, which) -> {
                    deleteUserAccount();
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    // Do nothing, just dismiss the dialog
                    dialog.dismiss();
                })
                .setCancelable(true);
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void deleteUserAccount() {
        // Delete user from database
        int userId = sessionManager.getUserId();
        boolean success = databaseHelper.deleteUser(userId);
        
        if (success) {
            // Clear session data
            sessionManager.deleteUserSession();
            Toast.makeText(requireContext(), "Account deleted successfully", Toast.LENGTH_SHORT).show();
            // Navigate to login screen and clear the entire back stack
            Navigation.findNavController(requireView()).navigate(R.id.action_menuFragment_to_loginFragment);
        } else {
            Toast.makeText(requireContext(), "Failed to delete account. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}

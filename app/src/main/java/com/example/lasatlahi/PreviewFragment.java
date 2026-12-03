package com.example.lasatlahi;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
// Import other views if you need to interact with them
// import android.widget.ImageView;
// import android.widget.TextView;
import android.widget.Toast; // For error feedback

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

public class PreviewFragment extends Fragment {

    private Button buttonAction;

    public PreviewFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_preview, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        buttonAction = view.findViewById(R.id.buttonAction);

        buttonAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NavController navController = null;
                try {
                    navController = Navigation.findNavController(view);
                    navController.navigate(R.id.action_preview_to_preferencesFragment);
                } catch (IllegalStateException e) {
                    Toast.makeText(getContext(), "Error finding navigation controller", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                } catch (IllegalArgumentException e) {
                    Toast.makeText(getContext(), "Navigation action/destination not found", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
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
                    // Navigate to login screen and clear the entire back stack
                    Navigation.findNavController(requireView()).navigate(R.id.action_previewFragment_to_loginFragment);
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    // Do nothing, just dismiss the dialog
                    dialog.dismiss();
                })
                .setCancelable(true);
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }
}

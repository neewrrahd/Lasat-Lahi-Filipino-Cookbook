package com.example.lasatlahi;

import android.os.Bundle;
import android.content.Context;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.lasatlahi.databinding.FragmentRegisterBinding;
import com.example.lasatlahi.models.User;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;

    public RegisterFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupClickListeners();
    }

    private void setupClickListeners() {
        // Register button click listener
        binding.buttonRegister.setOnClickListener(v -> attemptRegister());

        // Login link click listener
        binding.textViewLoginLink.setOnClickListener(v -> {
            // Navigate back to login fragment
            Navigation.findNavController(v).navigateUp();
        });
    }

    private void attemptRegister() {
        // Clear previous error message
        hideErrorMessage();

        // Get input values
        String fullName = binding.editTextFullName.getText().toString().trim();
        String username = binding.editTextUsername.getText().toString().trim();
        String email = binding.editTextEmail.getText().toString().trim();
        String password = binding.editTextPassword.getText().toString();
        String confirmPassword = binding.editTextConfirmPassword.getText().toString();

        // Validate inputs
        if (!validateInputs(fullName, username, email, password, confirmPassword)) {
            return;
        }

        // Hashing and SQLite operations run off the UI thread to keep the form responsive.
        User newUser = new User(username, email, password, fullName);
        Context appContext = requireContext().getApplicationContext();
        androidx.fragment.app.FragmentActivity activity = requireActivity();
        setRegistrationInProgress(true);

        new Thread(() -> {
            boolean userExists = false;
            boolean success = false;
            DatabaseHelper workerDatabase = new DatabaseHelper(appContext);
            try {
                userExists = workerDatabase.checkUserExists(username, email);
                if (!userExists) {
                    success = workerDatabase.addUser(newUser);
                }
            } catch (RuntimeException exception) {
                success = false;
            } finally {
                workerDatabase.close();
            }

            boolean registrationExists = userExists;
            boolean registrationSuccess = success;
            activity.runOnUiThread(() -> {
                if (!isAdded() || binding == null) return;
                setRegistrationInProgress(false);

                if (registrationExists) {
                    showErrorMessage("Username or email already exists");
                } else if (registrationSuccess) {
                    Toast.makeText(requireContext(),
                            "Account created successfully! Please sign in.",
                            Toast.LENGTH_LONG).show();
                    Navigation.findNavController(requireView()).navigateUp();
                } else {
                    showErrorMessage("Registration failed. Please try again.");
                }
            });
        }).start();
    }

    private boolean validateInputs(String fullName, String username, String email, String password, String confirmPassword) {
        boolean isValid = true;

        // Validate full name
        if (TextUtils.isEmpty(fullName)) {
            binding.textInputLayoutFullName.setError("Full name is required");
            isValid = false;
        } else {
            binding.textInputLayoutFullName.setError(null);
        }

        // Validate username
        if (TextUtils.isEmpty(username)) {
            binding.textInputLayoutUsername.setError("Username is required");
            isValid = false;
        } else if (username.length() < 3) {
            binding.textInputLayoutUsername.setError("Username must be at least 3 characters");
            isValid = false;
        } else {
            binding.textInputLayoutUsername.setError(null);
        }

        // Validate email
        if (TextUtils.isEmpty(email)) {
            binding.textInputLayoutEmail.setError("Email is required");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.textInputLayoutEmail.setError("Please enter a valid email address");
            isValid = false;
        } else {
            binding.textInputLayoutEmail.setError(null);
        }

        // Validate password
        if (TextUtils.isEmpty(password)) {
            binding.textInputLayoutPassword.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            binding.textInputLayoutPassword.setError("Password must be at least 6 characters");
            isValid = false;
        } else {
            binding.textInputLayoutPassword.setError(null);
        }

        // Validate confirm password
        if (TextUtils.isEmpty(confirmPassword)) {
            binding.textInputLayoutConfirmPassword.setError("Please confirm your password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            binding.textInputLayoutConfirmPassword.setError("Passwords do not match");
            isValid = false;
        } else {
            binding.textInputLayoutConfirmPassword.setError(null);
        }

        return isValid;
    }

    private void setRegistrationInProgress(boolean inProgress) {
        if (binding == null) return;
        binding.buttonRegister.setEnabled(!inProgress);
        binding.editTextFullName.setEnabled(!inProgress);
        binding.editTextUsername.setEnabled(!inProgress);
        binding.editTextEmail.setEnabled(!inProgress);
        binding.editTextPassword.setEnabled(!inProgress);
        binding.editTextConfirmPassword.setEnabled(!inProgress);
    }

    private void showErrorMessage(String message) {
        binding.textViewErrorMessage.setText(message);
        binding.textViewErrorMessage.setVisibility(View.VISIBLE);
    }

    private void hideErrorMessage() {
        binding.textViewErrorMessage.setVisibility(View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}









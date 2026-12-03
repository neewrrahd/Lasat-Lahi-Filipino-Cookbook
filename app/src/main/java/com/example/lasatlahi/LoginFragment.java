package com.example.lasatlahi;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.activity.OnBackPressedCallback;
import androidx.navigation.Navigation;

import com.example.lasatlahi.databinding.FragmentLoginBinding;
import com.example.lasatlahi.models.User;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    public LoginFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        databaseHelper = new DatabaseHelper(requireContext());
        sessionManager = new SessionManager(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupClickListeners();

        // Prevent navigating back into authenticated screens after logout
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Move app to background instead of navigating back to previous fragments
                requireActivity().moveTaskToBack(true);
            }
        });
    }

    private void setupClickListeners() {
        // Login button click listener
        binding.buttonLogin.setOnClickListener(v -> attemptLogin());

        // Register link click listener
        binding.textViewRegisterLink.setOnClickListener(v -> {
            // Navigate to register fragment
            Navigation.findNavController(v).navigate(R.id.action_loginFragment_to_registerFragment);
        });
    }

    private void attemptLogin() {
        // Clear previous error message
        hideErrorMessage();

        // Show loading state
        setLoading(true);

        // Get input values
        String usernameOrEmail = binding.editTextUsername.getText().toString().trim();
        String password = binding.editTextPassword.getText().toString();

        // Validate inputs
        if (TextUtils.isEmpty(usernameOrEmail)) {
            showErrorMessage("Please enter username or email");
            binding.textInputLayoutUsername.setError("Username or email is required");
            setLoading(false);
            return;
        }

        if (TextUtils.isEmpty(password)) {
            showErrorMessage("Please enter password");
            binding.textInputLayoutPassword.setError("Password is required");
            setLoading(false);
            return;
        }

        // Clear any previous errors
        binding.textInputLayoutUsername.setError(null);
        binding.textInputLayoutPassword.setError(null);

        // Attempt to authenticate user off the main thread
        new Thread(() -> {
            User user = databaseHelper.authenticateUser(usernameOrEmail, password);

            requireActivity().runOnUiThread(() -> {
                setLoading(false);

                if (user != null) {
                    Toast.makeText(requireContext(), "Welcome back, " + user.getFullName() + "!", Toast.LENGTH_SHORT).show();

                    sessionManager.createLoginSession(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getFullName()
                    );

                    boolean hasPreferences = sessionManager.arePreferencesSetForUser(user.getId());

                    if (hasPreferences) {
                        Navigation.findNavController(requireView()).navigate(R.id.action_loginFragment_to_homeScreenFragment);
                    } else {
                        Navigation.findNavController(requireView()).navigate(R.id.action_loginFragment_to_previewFragment);
                    }
                } else {
                    showErrorMessage("Invalid username/email or password");
                }
            });
        }).start();
    }

    private void setLoading(boolean isLoading) {
        if (binding == null) return;
        binding.progressBarLogin.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.buttonLogin.setEnabled(!isLoading);
        binding.editTextUsername.setEnabled(!isLoading);
        binding.editTextPassword.setEnabled(!isLoading);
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

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}

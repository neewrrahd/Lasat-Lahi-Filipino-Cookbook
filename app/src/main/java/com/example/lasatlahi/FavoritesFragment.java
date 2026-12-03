package com.example.lasatlahi;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lasatlahi.adapters.OnRecipeClickListener; // Import the interface
import com.example.lasatlahi.adapters.RecipeAdapter;
import com.example.lasatlahi.databinding.FragmentFavoritesBinding; // Assuming you use ViewBinding
import com.example.lasatlahi.models.Recipe;

import java.util.ArrayList;
import java.util.List;

public class FavoritesFragment extends Fragment implements OnRecipeClickListener {

    private static final String TAG = "FavoritesFragment";

    private FragmentFavoritesBinding binding; // For ViewBinding
    private RecipeAdapter favoritesAdapter;
    private List<Recipe> displayedFavoriteRecipesList; // List for the adapter

    public FavoritesFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupRecyclerView();
        // loadFavoriteRecipes(); // Moved to onResume
        
        // Handle back button press
        setupBackButtonHandler(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume CALLED. Calling loadFavoriteRecipes().");
        loadFavoriteRecipes(); // Refresh the list every time the fragment is resumed
    }

    private void setupRecyclerView() {
        displayedFavoriteRecipesList = new ArrayList<>();
        // Make sure your RecipeAdapter constructor is RecipeAdapter(List<Recipe> list, OnRecipeClickListener listener)
        favoritesAdapter = new RecipeAdapter(displayedFavoriteRecipesList, this);

        binding.recyclerViewFavorites.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewFavorites.setAdapter(favoritesAdapter);
        binding.recyclerViewFavorites.setHasFixedSize(true);
    }

    private void loadFavoriteRecipes() {
        if (getContext() == null || binding == null) {
            Log.e(TAG, "Cannot load favorites, context or binding is null.");
            return;
        }

        int userId = new SessionManager(requireContext()).getUserId();
        RecipeDataProvider.refreshFavoriteStates(requireContext(), userId);
        List<Recipe> allRecipes = RecipeDataProvider.getAllRecipes(requireContext());

        displayedFavoriteRecipesList.clear();
        if (userId > 0 && allRecipes != null) {
            for (Recipe recipe : allRecipes) {
                if (recipe.isFavorite()) {
                    displayedFavoriteRecipesList.add(recipe);
                }
            }
        }

        if (favoritesAdapter != null) {
            favoritesAdapter.setRecipes(new ArrayList<>(displayedFavoriteRecipesList));
        }

        boolean hasFavorites = !displayedFavoriteRecipesList.isEmpty();
        binding.textViewNoFavorites.setVisibility(hasFavorites ? View.GONE : View.VISIBLE);
        binding.recyclerViewFavorites.setVisibility(hasFavorites ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onRecipeClick(Recipe recipe) {
        Log.d(TAG, "Clicked on favorite recipe: " + recipe.getName());

        Bundle args = new Bundle();
        args.putString("recipeName", recipe.getName());

        try {
            // Ensure R.id.action_favoritesFragment_to_recipeDetailFragment exists in your nav_graph
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_favoritesFragment_to_recipeDetailFragment, args);
        } catch (IllegalArgumentException e) {
            Log.e(TAG, "Navigation failed. Action ID might be incorrect or destination not found: " + e.getMessage());
            Toast.makeText(getContext(), "Could not open recipe details. Nav error.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e(TAG, "Navigation failed with an unexpected error: " + e.getMessage(), e);
            Toast.makeText(getContext(), "Could not open recipe details.", Toast.LENGTH_SHORT).show();
        }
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
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Clear the persisted session before returning to the login screen.
                    new SessionManager(requireContext()).logoutUser();
                    // Navigate to login screen and clear the entire back stack
                    Navigation.findNavController(requireView()).navigate(R.id.action_favoritesFragment_to_loginFragment);
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    // Do nothing, just dismiss the dialog
                    dialog.dismiss();
                })
                .setCancelable(true);
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // Important for ViewBinding to avoid memory leaks
        Log.d(TAG, "onDestroyView called, binding is now null.");
    }
}

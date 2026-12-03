package com.example.lasatlahi;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.lasatlahi.models.Recipe; // Ensure this path is correct
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

// No need for import java.util.ArrayList; for allRecipesList here anymore
// No need for import java.util.Arrays; for allRecipesList here anymore
// No need for import java.util.List; for allRecipesList here anymore

public class RecipeDetailFragment extends Fragment {

    private static final String TAG = "RecipeDetailFragment";

    private String recipeNameFromArgs;
    private Recipe currentRecipeDetails; // This will now be the object from RecipeDataProvider

    // UI Elements
    private CollapsingToolbarLayout collapsingToolbarDetail;
    private TextView textViewRecipeNameInsideScroll;
    private ImageView imageViewRecipeDetail;
    private TextView textViewRecipeDescriptionDetail;
    private TextView textViewOriginDetail;
    private TextView textViewPreparationTimeDetail;
    private FloatingActionButton fabFavoriteDetail;
    private Button buttonStartCooking;

    // The local 'allRecipesList' is removed. We use RecipeDataProvider now.

    public RecipeDetailFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate called.");
        if (getArguments() != null) {
            recipeNameFromArgs = getArguments().getString("recipeName");
            Log.d(TAG, "onCreate - recipeNameFromArgs from getArguments: " + recipeNameFromArgs);
        } else {
            Log.w(TAG, "onCreate - getArguments() is null.");
        }
        // No need to initialize or load 'allRecipesList' here anymore.
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called.");
        View view = inflater.inflate(R.layout.fragment_recipe_detail, container, false);
        initializeViews(view);
        return view;
    }

    private void initializeViews(View view) {
        Log.d(TAG, "initializeViews called.");
        collapsingToolbarDetail = view.findViewById(R.id.collapsing_toolbar_detail);
        textViewRecipeNameInsideScroll = view.findViewById(R.id.textViewRecipeNameDetail);
        imageViewRecipeDetail = view.findViewById(R.id.imageViewRecipeDetail);
        textViewRecipeDescriptionDetail = view.findViewById(R.id.textViewRecipeDescriptionDetail);
        textViewOriginDetail = view.findViewById(R.id.textViewOriginDetail);
        textViewPreparationTimeDetail = view.findViewById(R.id.textViewPreparationTimeDetail);
        fabFavoriteDetail = view.findViewById(R.id.fabFavoriteDetail);
        buttonStartCooking = view.findViewById(R.id.buttonStartCooking);
        View backButton = view.findViewById(R.id.buttonBackInPageDetail);
        if (backButton != null) {
            backButton.setOnClickListener(v -> {
                androidx.navigation.fragment.NavHostFragment.findNavController(RecipeDetailFragment.this).popBackStack();
            });
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated called.");

        Log.d(TAG, "onViewCreated - recipeNameFromArgs: " + recipeNameFromArgs);

        if (recipeNameFromArgs != null && getContext() != null) {
            // Load this account's saved favorites before displaying the recipe state.
            int userId = new SessionManager(requireContext()).getUserId();
            RecipeDataProvider.refreshFavoriteStates(requireContext(), userId);

            // Get the recipe from the shared RecipeDataProvider
            currentRecipeDetails = RecipeDataProvider.findRecipeByName(recipeNameFromArgs, getContext());
            Log.d(TAG, "onViewCreated - currentRecipeDetails from RecipeDataProvider: " +
                    (currentRecipeDetails == null ? "null" : currentRecipeDetails.getName() + ", isFav: " + currentRecipeDetails.isFavorite()));

            if (currentRecipeDetails != null) {
                populateUiWithRecipeDetails();
            } else {
                Log.e(TAG, "onViewCreated - Recipe NOT FOUND with name: " + recipeNameFromArgs + " using RecipeDataProvider.");
                handleRecipeNotFound();
            }
        } else {
            if (recipeNameFromArgs == null) Log.e(TAG, "onViewCreated - recipeNameFromArgs is NULL.");
            if (getContext() == null) Log.e(TAG, "onViewCreated - getContext() is NULL, cannot fetch from DataProvider.");
            handleNoRecipeName();
        }

        if (fabFavoriteDetail != null) {
            fabFavoriteDetail.setOnClickListener(v -> handleFavoriteClick());
        }
        if (buttonStartCooking != null) {
            buttonStartCooking.setOnClickListener(v -> handleStartCookingClick());
        }
    }

    // Removed: findRecipeByNameFromAll(String name)
    // Removed: loadAllRecipesForLookup()

    private void populateUiWithRecipeDetails() {
        Log.d(TAG, "populateUiWithRecipeDetails - Attempting to populate.");
        if (currentRecipeDetails == null || getContext() == null) {
            Log.e(TAG, "populateUiWithRecipeDetails - FAILED: currentRecipeDetails or context is null.");
            return;
        }

        Log.i(TAG, "--- Populating UI for: " + currentRecipeDetails.getName() + " ---");
        // ... (rest of your UI population logic - this should largely remain the same) ...
        // Example:
        if (textViewRecipeNameInsideScroll != null) {
            textViewRecipeNameInsideScroll.setText(currentRecipeDetails.getName());
        }
        if (imageViewRecipeDetail != null && currentRecipeDetails.getImageResourceId() != 0) {
            Glide.with(getContext())
                    .load(currentRecipeDetails.getImageResourceId())
                    .placeholder(R.drawable.placeholder_recipe_card)
                    .error(R.drawable.img_placeholder_error)
                    .into(imageViewRecipeDetail);
        } else if (imageViewRecipeDetail != null) {
            imageViewRecipeDetail.setImageResource(R.drawable.placeholder_recipe_card);
        }
        if (textViewRecipeDescriptionDetail != null) {
            textViewRecipeDescriptionDetail.setText(currentRecipeDetails.getDescription());
        }
        if (textViewOriginDetail != null) {
            textViewOriginDetail.setText(currentRecipeDetails.getOrigin());
        }
        if (textViewPreparationTimeDetail != null) {
            if (currentRecipeDetails.getPreparationTime() != null && !currentRecipeDetails.getPreparationTime().isEmpty()) {
                textViewPreparationTimeDetail.setText(currentRecipeDetails.getPreparationTime());
                textViewPreparationTimeDetail.setVisibility(View.VISIBLE);
            } else {
                textViewPreparationTimeDetail.setVisibility(View.GONE);
            }
        }
        // ... end of example UI population

        updateFavoriteButtonState(); // Crucial to set the initial state
        Log.d(TAG, "populateUiWithRecipeDetails - Finished populating for " + currentRecipeDetails.getName() + ". Favorite state: " + currentRecipeDetails.isFavorite());
    }

    private void handleRecipeNotFound() {
        Log.e(TAG, "handleRecipeNotFound - Recipe not found: " + recipeNameFromArgs);
        if (textViewRecipeNameInsideScroll != null && getContext() != null)
            textViewRecipeNameInsideScroll.setText(getString(R.string.recipe_details_not_found_message));
        else if (textViewRecipeNameInsideScroll != null)
            textViewRecipeNameInsideScroll.setText("Recipe details not found.");

        if (getContext() != null)
            Toast.makeText(getContext(), "Details for " + recipeNameFromArgs + " not found.", Toast.LENGTH_LONG).show();
    }

    private void handleNoRecipeName() {
        Log.e(TAG, "handleNoRecipeName - recipeNameFromArgs is null.");
        if (textViewRecipeNameInsideScroll != null && getContext() != null)
            textViewRecipeNameInsideScroll.setText(getString(R.string.error_recipe_not_specified_message));
        else if (textViewRecipeNameInsideScroll != null)
            textViewRecipeNameInsideScroll.setText("Error: Recipe not specified.");
    }

    private void handleFavoriteClick() {
        if (currentRecipeDetails == null || getContext() == null) {
            Log.w(TAG, "handleFavoriteClick - currentRecipeDetails or context is null.");
            return;
        }

        int userId = new SessionManager(requireContext()).getUserId();
        if (userId <= 0) {
            Toast.makeText(requireContext(), "Please sign in to save favorites.", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseHelper databaseHelper = new DatabaseHelper(requireContext());
        boolean wasFavorite;
        boolean updated;
        try {
            wasFavorite = databaseHelper.isFavorite(userId, currentRecipeDetails.getName());
            updated = wasFavorite
                    ? databaseHelper.removeFavorite(userId, currentRecipeDetails.getName())
                    : databaseHelper.addFavorite(userId, currentRecipeDetails.getName());
        } finally {
            databaseHelper.close();
        }

        if (!updated) {
            Toast.makeText(requireContext(), "Could not update favorites. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        currentRecipeDetails.setFavorite(!wasFavorite);
        RecipeDataProvider.refreshFavoriteStates(requireContext(), userId);
        updateFavoriteButtonState();

        String statusMessage = currentRecipeDetails.isFavorite()
                ? getString(R.string.added_to_favorites_status)
                : getString(R.string.removed_from_favorites_status);
        Toast.makeText(requireContext(), currentRecipeDetails.getName() + " " + statusMessage,
                Toast.LENGTH_SHORT).show();
    }

    private void updateFavoriteButtonState() {
        if (fabFavoriteDetail == null || currentRecipeDetails == null || getContext() == null) { // Added getContext check
            Log.w(TAG, "updateFavoriteButtonState - Cannot update: FAB, currentRecipe, or context is null.");
            return;
        }
        Log.d(TAG, "Updating FAB for " + currentRecipeDetails.getName() + ", isFavorite: " + currentRecipeDetails.isFavorite());
        fabFavoriteDetail.setImageResource(
                currentRecipeDetails.isFavorite() ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border
        );
    }

    private void handleStartCookingClick() {
        if (currentRecipeDetails == null || getContext() == null) return;
        Bundle args = new Bundle();
        args.putString("recipe_name_arg", currentRecipeDetails.getName());
        androidx.navigation.fragment.NavHostFragment
                .findNavController(RecipeDetailFragment.this)
                .navigate(R.id.action_recipeDetailFragment_to_cookingStepsFragment, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView called.");
        // No specific cleanup needed here for this setup
    }
}

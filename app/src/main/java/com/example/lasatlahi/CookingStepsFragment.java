package com.example.lasatlahi; // Or your preferred package

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.activity.OnBackPressedCallback;

import com.example.lasatlahi.R; // For R.id.action_...
import com.example.lasatlahi.RecipeDataProvider;
import com.example.lasatlahi.databinding.FragmentCookingStepsBinding;
import com.example.lasatlahi.models.Recipe;
import com.bumptech.glide.Glide;

public class CookingStepsFragment extends Fragment {

    private static final String ARG_RECIPE_NAME = "recipe_name_arg";
    private FragmentCookingStepsBinding binding;
    private Recipe currentRecipe;

    public static CookingStepsFragment newInstance(String recipeName) {
        CookingStepsFragment fragment = new CookingStepsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_RECIPE_NAME, recipeName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentCookingStepsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Handle device back button to mirror toolbar back behavior
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                NavHostFragment.findNavController(CookingStepsFragment.this).popBackStack();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);

        String recipeName = null;
        if (getArguments() != null) {
            recipeName = getArguments().getString(ARG_RECIPE_NAME);
        }

        if (recipeName != null && getContext() != null) {
            currentRecipe = RecipeDataProvider.findRecipeByName(recipeName, getContext());
            if (currentRecipe != null) {
                setupToolbar(currentRecipe.getName());
                displayCookingSteps();
            } else {                    Toast.makeText(getContext(), "Recipe details not found.", Toast.LENGTH_LONG).show();
                // Optionally navigate back if recipe is null
                NavHostFragment.findNavController(this).popBackStack();
            }
        } else {
            Toast.makeText(getContext(), "No recipe specified.", Toast.LENGTH_LONG).show();
            NavHostFragment.findNavController(this).popBackStack();
        }

        binding.buttonDoneCooking.setOnClickListener(v -> {
            // Navigate back to the recipe detail or home screen
            // Example: Pop back stack to the previous screen
            NavHostFragment.findNavController(CookingStepsFragment.this).popBackStack();
            // Or navigate to a specific destination:
            // NavHostFragment.findNavController(CookingStepsFragment.this)
            //        .navigate(R.id.action_cookingStepsFragment_to_homeFragment);
            Toast.makeText(getContext(), "Enjoy your meal!", Toast.LENGTH_SHORT).show();
        });

        // In-page back button for easier tapping
        if (binding.buttonBackInPage != null) {
            binding.buttonBackInPage.setOnClickListener(v -> {
                NavHostFragment.findNavController(CookingStepsFragment.this).popBackStack();
            });
        }
    }

    private void setupToolbar(String recipeTitle) {
        binding.toolbarCookingSteps.setTitle("");
        binding.toolbarCookingSteps.setSubtitle(null);
        // Remove any nav icon from toolbar; we'll use in-page back button instead
        binding.toolbarCookingSteps.setNavigationIcon(null);
        // If you want to use it as the main ActionBar for this fragment's scope:
        // if (getActivity() instanceof AppCompatActivity) {
        // ((AppCompatActivity) getActivity()).setSupportActionBar(binding.toolbarCookingSteps);
        // if (((AppCompatActivity) getActivity()).getSupportActionBar() != null) {
        // ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        // ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayShowHomeEnabled(true);
        // }
        // }
    }


    private void displayCookingSteps() {
        if (currentRecipe == null) return;

        binding.textViewRecipeNameCooking.setText(currentRecipe.getName());

        // Load header image similar to RecipeDetailFragment
        if (currentRecipe.getImageResourceId() != 0) {
            Glide.with(requireContext())
                    .load(currentRecipe.getImageResourceId())
                    .placeholder(R.drawable.placeholder_recipe_card)
                    .error(R.drawable.img_placeholder_error)
                    .into(binding.imageViewCookingHeader);
        } else {
            binding.imageViewCookingHeader.setImageResource(R.drawable.placeholder_recipe_card);
        }

        // Display Ingredients
        if (currentRecipe.getIngredients() != null && !currentRecipe.getIngredients().isEmpty()) {
            StringBuilder ingredientsSb = new StringBuilder();
            for (String ingredient : currentRecipe.getIngredients()) {
                ingredientsSb.append("• ").append(ingredient).append("\n");
            }
            binding.textViewIngredientsList.setText(ingredientsSb.toString().trim());
        } else {
            binding.textViewIngredientsList.setText("No ingredients available.");
        }

        // Display Procedure
        if (currentRecipe.getInstructions() != null && !currentRecipe.getInstructions().isEmpty()) {
            StringBuilder procedureSb = new StringBuilder();
            for (int i = 0; i < currentRecipe.getInstructions().size(); i++) {
                procedureSb.append(i + 1).append(". ").append(currentRecipe.getInstructions().get(i)).append("\n\n"); // Added extra newline for spacing
            }
            binding.textViewProcedureSteps.setText(procedureSb.toString().trim());
        } else {
            binding.textViewProcedureSteps.setText("No procedure available.");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

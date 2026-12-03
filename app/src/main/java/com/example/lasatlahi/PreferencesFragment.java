package com.example.lasatlahi;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions; // <<< --- IMPORT THIS
import androidx.navigation.Navigation;

import java.util.ArrayList;
import java.util.Arrays; // For Arrays.asList
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;  // For List
import java.util.Map;
import java.util.Set;

public class PreferencesFragment extends Fragment {

    private static final String PREF_NONE = "None";
    private static final String PREF_VEGETARIAN = "Vegetarian";
    private static final String PREF_MEAT = "Meat";
    private static final String PREF_SEAFOOD = "Seafood";
    private static final List<String> ALL_DIETARY_PREFERENCES = Arrays.asList(PREF_VEGETARIAN, PREF_MEAT, PREF_SEAFOOD); // Helper list
    private static final String KEY_SELECTED_PREFERENCES_TO_EXCLUDE = "selectedPreferencesToExclude";

    private Set<String> selectedPreferencesToExcludeSet;
    private Map<CardView, View> cardToOverlayMap;
    private boolean isNoneSelectedAsActiveOption;
    private SessionManager sessionManager;

    private CardView cardNone, cardVegetarian, cardMeat, cardSeafood;
    private View overlayNone, overlayVegetarian, overlayMeat, overlaySeafood;
    private Button buttonPrevious, buttonGetStartedPreferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_preferences, container, false);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(requireContext());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        selectedPreferencesToExcludeSet = new HashSet<>(
                sessionManager.getDietaryExclusionsForUser(sessionManager.getUserId()));
        cardToOverlayMap = new HashMap<>();
        isNoneSelectedAsActiveOption = selectedPreferencesToExcludeSet.isEmpty();

        initializeViews(view);
        setupPreferenceCards();
        setupButtonListeners(view); // Pass the root view

        if (savedInstanceState != null) {
            if (savedInstanceState.containsKey(KEY_SELECTED_PREFERENCES_TO_EXCLUDE)) {
                ArrayList<String> restoredPreferences = savedInstanceState.getStringArrayList(KEY_SELECTED_PREFERENCES_TO_EXCLUDE);
                if (restoredPreferences != null) {
                    selectedPreferencesToExcludeSet.clear();
                    selectedPreferencesToExcludeSet.addAll(restoredPreferences);
                }
            }
            isNoneSelectedAsActiveOption = savedInstanceState.getBoolean("isNoneSelectedAsActiveOption", true);
        }
        updateAllCardVisuals();
    }

    private void initializeViews(@NonNull View view) {
        cardNone = view.findViewById(R.id.card_none);
        cardVegetarian = view.findViewById(R.id.card_vegetarian);
        cardMeat = view.findViewById(R.id.card_meat);
        cardSeafood = view.findViewById(R.id.card_seafood);

        overlayNone = view.findViewById(R.id.overlay_none);
        overlayVegetarian = view.findViewById(R.id.overlay_vegetarian);
        overlayMeat = view.findViewById(R.id.overlay_meat);
        overlaySeafood = view.findViewById(R.id.overlay_seafood);

        buttonPrevious = view.findViewById(R.id.buttonPrevious); // Ensure this ID is in fragment_preferences.xml
        buttonGetStartedPreferences = view.findViewById(R.id.buttonGetStartedPreferences); // Ensure this ID is in fragment_preferences.xml
    }

    private void setupPreferenceCards() {
        if (cardNone != null && overlayNone != null) {
            cardToOverlayMap.put(cardNone, overlayNone);
            setupCardClickListener(cardNone, PREF_NONE);
        }
        if (cardVegetarian != null && overlayVegetarian != null) {
            cardToOverlayMap.put(cardVegetarian, overlayVegetarian);
            setupCardClickListener(cardVegetarian, PREF_VEGETARIAN);
        }
        if (cardMeat != null && overlayMeat != null) {
            cardToOverlayMap.put(cardMeat, overlayMeat);
            setupCardClickListener(cardMeat, PREF_MEAT);
        }
        if (cardSeafood != null && overlaySeafood != null) {
            cardToOverlayMap.put(cardSeafood, overlaySeafood);
            setupCardClickListener(cardSeafood, PREF_SEAFOOD);
        }
    }

    // --- MODIFIED FUNCTION ---
    private void setupButtonListeners(@NonNull View view) {
        final NavController navController = Navigation.findNavController(view);

        if (buttonPrevious != null) {
            buttonPrevious.setOnClickListener(v -> {
                // This navigates to the previous screen on the back stack.
                // If PreviewFragment was the screen before PreferencesFragment, this will go there.
                navController.popBackStack();
            });
        }

        if (buttonGetStartedPreferences != null) {
            buttonGetStartedPreferences.setOnClickListener(v -> {
                // Define navigation options to clear the back stack up to startScreenFragment
                NavOptions navOptions = new NavOptions.Builder()
                        .setPopUpTo(R.id.startScreenFragment, true) // Pop up to and include startScreenFragment
                        .build();

                try {
                    // Persist the selected exclusions for this account before continuing.
                    sessionManager.saveDietaryExclusionsForUser(
                            sessionManager.getUserId(), selectedPreferencesToExcludeSet);
                    sessionManager.setPreferencesCompleted();
                    
                    // Navigate using the action ID defined in nav_graph.xml
                    // Navigate to home screen
                    navController.navigate(R.id.action_preferencesFragment_to_homeScreenFragment, null, navOptions);
                } catch (IllegalArgumentException e) {
                    // Optional: keep silent to avoid toasts after preference selection
                }
            });
        }
    }
    // --- END OF MODIFIED FUNCTION ---

    private void setupCardClickListener(final CardView cardView, final String preferenceValue) {
        cardView.setOnClickListener(v -> {
            if (preferenceValue.equals(PREF_NONE)) {
                isNoneSelectedAsActiveOption = true;
                selectedPreferencesToExcludeSet.clear();
            } else {
                // User is toggling an exclusion preference (Meat, Vegetarian, Seafood)
                isNoneSelectedAsActiveOption = false;
                if (selectedPreferencesToExcludeSet.contains(preferenceValue)) {
                    selectedPreferencesToExcludeSet.remove(preferenceValue); // User is un-marking this for exclusion
                } else {
                    selectedPreferencesToExcludeSet.add(preferenceValue); // User is marking this for exclusion

                    // Check if all specific dietary preferences are now excluded
                    if (selectedPreferencesToExcludeSet.containsAll(ALL_DIETARY_PREFERENCES)) {
                        // If all are excluded, silently revert to "None"
                        isNoneSelectedAsActiveOption = true;
                        selectedPreferencesToExcludeSet.clear();
                    }
                }
            }
            // If user deselects everything specific, default back to "None"
            if (!isNoneSelectedAsActiveOption && selectedPreferencesToExcludeSet.isEmpty()) {
                isNoneSelectedAsActiveOption = true;
            }
            updateAllCardVisuals();
        });
    }

    private void updateAllCardVisuals() {
        // Update "None" card
        View noneOverlay = cardToOverlayMap.get(cardNone);
        if (noneOverlay != null && getContext() != null) { // Add getContext() null check
            if (isNoneSelectedAsActiveOption) {
                noneOverlay.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.overlay_default));
            } else {
                noneOverlay.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.overlay_highlight));
            }
        }

        // Update other preference cards
        for (String pref : ALL_DIETARY_PREFERENCES) {
            CardView card = null;
            switch (pref) {
                case PREF_VEGETARIAN:
                    card = cardVegetarian;
                    break;
                case PREF_MEAT:
                    card = cardMeat;
                    break;
                case PREF_SEAFOOD:
                    card = cardSeafood;
                    break;
            }

            if (card != null) {
                View overlay = cardToOverlayMap.get(card);
                if (overlay != null && getContext() != null) { // Add getContext() null check
                    if (isNoneSelectedAsActiveOption) {
                        // If "None" is active, all specific dietary cards are "unselected" (not excluded)
                        overlay.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.overlay_highlight));
                    } else {
                        // If "None" is not active, then check if this specific preference is in the exclusion set
                        if (selectedPreferencesToExcludeSet.contains(pref)) {
                            // This item IS selected for exclusion, so it should look "selected" (e.g., default overlay)
                            overlay.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.overlay_default));
                        } else {
                            // This item is NOT selected for exclusion, so it should look "unselected" (e.g., highlight overlay)
                            overlay.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.overlay_highlight));
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(KEY_SELECTED_PREFERENCES_TO_EXCLUDE, new ArrayList<>(selectedPreferencesToExcludeSet));
        outState.putBoolean("isNoneSelectedAsActiveOption", isNoneSelectedAsActiveOption);
    }
}

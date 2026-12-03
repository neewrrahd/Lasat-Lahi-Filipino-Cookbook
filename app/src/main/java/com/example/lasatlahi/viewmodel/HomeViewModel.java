package com.example.lasatlahi.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.lasatlahi.models.Recipe;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Caches recipe lists by region so the Home screen does not rebuild large lists
 * whenever fragments are recreated or navigated back to.
 */
public class HomeViewModel extends AndroidViewModel {

    private final Map<String, List<Recipe>> regionToRecipes = new HashMap<>();
    private int selectedRegionIndex = 0; // 0=Luzon, 1=Visayas, 2=Mindanao

    public HomeViewModel(@NonNull Application application) {
        super(application);
    }

    public List<Recipe> getRecipesForRegion(@NonNull String regionName) {
        return regionToRecipes.get(regionName);
    }

    public void setRecipesForRegion(@NonNull String regionName, @NonNull List<Recipe> recipes) {
        regionToRecipes.put(regionName, recipes);
    }

    public int getSelectedRegionIndex() {
        return selectedRegionIndex;
    }

    public void setSelectedRegionIndex(int index) {
        if (index < 0) index = 0;
        if (index > 2) index = 2;
        this.selectedRegionIndex = index;
    }
}



package com.example.lasatlahi.models;

import java.util.ArrayList; // Import for ArrayList
import java.util.List;     // Import for List

public class Recipe {    // Existing fields
    private String name;
    private String preparationTime;
    private String origin;
    private int imageResourceId; // Primary image for list view

    // --- NEW FIELDS for Detail View ---
    private List<Integer> imageResourceIdsList; // For multiple images (e.g., [R.drawable.curacha1, R.drawable.curacha2])
    private String description;
    private List<String> ingredients;
    private List<String> instructions; // Renamed from 'steps' to 'instructions' to match your comment
    private boolean isFavorite; // To track favorite state

    // --- CONSTRUCTORS ---

    /**
     * Constructor primarily for the list view or when minimal data is available.
     */
    public Recipe(String name, String preparationTime, String origin, int imageResourceId) {
        this.name = name;
        this.preparationTime = preparationTime;
        this.origin = origin;
        this.imageResourceId = imageResourceId; // Set the primary image

        // Initialize new fields with defaults
        this.imageResourceIdsList = new ArrayList<>();
        if (imageResourceId != 0) { // Assuming 0 means no image
            this.imageResourceIdsList.add(imageResourceId); // Add primary image to the list
        }
        this.description = "No description available."; // Default description
        this.ingredients = new ArrayList<>();
        this.instructions = new ArrayList<>();
        this.isFavorite = false; // Default favorite state
    }

    /**
     * Full constructor for creating detailed Recipe objects.
     */
    public Recipe(String name, String preparationTime, String origin, int primaryImageResourceId,
                  List<Integer> allImageResourceIds, String description,
                  List<String> ingredients, List<String> instructions, boolean isFavorite) {
        this.name = name;
        this.preparationTime = preparationTime;
        this.origin = origin;
        this.imageResourceId = primaryImageResourceId; // Primary image
        this.imageResourceIdsList = (allImageResourceIds != null) ? new ArrayList<>(allImageResourceIds) : new ArrayList<>();
        // Ensure primary image is in the list if not already
        if (primaryImageResourceId != 0 && !this.imageResourceIdsList.contains(primaryImageResourceId)) {
            this.imageResourceIdsList.add(0, primaryImageResourceId);
        }
        this.description = description;
        this.ingredients = (ingredients != null) ? new ArrayList<>(ingredients) : new ArrayList<>();
        this.instructions = (instructions != null) ? new ArrayList<>(instructions) : new ArrayList<>();
        this.isFavorite = isFavorite;
    }

    // --- GETTERS ---
    public String getName() { return name; }
    public String getPreparationTime() { return preparationTime; }
    public String getOrigin() { return origin; }
    public int getImageResourceId() { return imageResourceId; } // Primary image for lists/cards

    public List<Integer> getImageResourceIdsList() { return imageResourceIdsList; } // List of all images for detail view
    public String getDescription() { return description; }
    public List<String> getIngredients() { return ingredients; }
    public List<String> getInstructions() { return instructions; }
    public boolean isFavorite() { return isFavorite; }

    // --- SETTERS ---
    // (Add setters as needed, especially if you plan to modify recipes after creation,
    // for example, when toggling 'isFavorite')

    public void setName(String name) { this.name = name; }
    public void setPreparationTime(String preparationTime) { this.preparationTime = preparationTime; }
    public void setOrigin(String origin) { this.origin = origin; }
    public void setImageResourceId(int imageResourceId) {
        this.imageResourceId = imageResourceId;
        // Optionally, also update the list if this is considered the primary one
        if (this.imageResourceIdsList == null) {
            this.imageResourceIdsList = new ArrayList<>();
        }
        if (imageResourceId != 0 && !this.imageResourceIdsList.contains(imageResourceId)) {
            this.imageResourceIdsList.add(0, imageResourceId); // Add to start of list
        }
    }

    public void setImageResourceIdsList(List<Integer> imageResourceIdsList) { this.imageResourceIdsList = imageResourceIdsList; }
    public void setDescription(String description) { this.description = description; }
    public void setIngredients(List<String> ingredients) { this.ingredients = ingredients; }
    public void setInstructions(List<String> instructions) { this.instructions = instructions; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }


    // Consider adding a unique ID field if recipe names might not be unique
    // private String uniqueId;
    // public String getUniqueId() { return uniqueId; }
    // public Recipe(..., String uniqueId) { ... this.uniqueId = uniqueId; }
}

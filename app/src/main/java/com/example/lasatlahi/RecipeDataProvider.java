package com.example.lasatlahi; // Or your specific data package

import android.content.Context;
import android.util.Log;

import com.example.lasatlahi.models.Recipe; // Make sure this import is correct

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class RecipeDataProvider {

    private static final String TAG = "RecipeDataProvider";
    private static List<Recipe> allRecipesList; // Static list to hold all recipes

    // Private constructor to prevent instantiation
    private RecipeDataProvider() {}

    // Method to get the list of all recipes.
    // It initializes the list only if it hasn't been created yet.
    public static synchronized List<Recipe> getAllRecipes(Context context) {
        if (allRecipesList == null) {
            Log.d(TAG, "Initializing allRecipesList for the first time.");
            allRecipesList = new ArrayList<>();
            // Use application context to avoid issues if the passed context is short-lived
            loadRecipesIntoList(context.getApplicationContext());
        } else {
            Log.d(TAG, "Returning existing allRecipesList with " + allRecipesList.size() + " items.");
        }
        return allRecipesList;
    }

    /** Refresh favorite flags from SQLite for the currently authenticated user. */
    public static synchronized void refreshFavoriteStates(Context context, int userId) {
        List<Recipe> recipes = getAllRecipes(context);
        Set<String> favoriteNames;
        DatabaseHelper databaseHelper = new DatabaseHelper(context);
        try {
            favoriteNames = databaseHelper.getFavoriteRecipeNames(userId);
        } finally {
            databaseHelper.close();
        }

        for (Recipe recipe : recipes) {
            recipe.setFavorite(favoriteNames.contains(recipe.getName()));
        }
    }

    // Method to find a specific recipe by name from the shared list.
    public static Recipe findRecipeByName(String name, Context context) {
        List<Recipe> currentList = getAllRecipes(context); // Ensures list is initialized
        if (name == null || currentList == null || currentList.isEmpty()) {
            Log.w(TAG, "findRecipeByName: Name is null or currentList is null/empty. Name: " + name);
            return null;
        }
        for (Recipe recipe : currentList) {
            if (name.equals(recipe.getName())) {
                Log.d(TAG, "findRecipeByName: Found '" + name + "'.");
                return recipe; // Return the actual object from the shared list
            }
        }
        Log.w(TAG, "Recipe '" + name + "' not found in shared list.");
        return null;
    }

    // Central place to load recipe data
    private static void loadRecipesIntoList(Context context) {
        if (allRecipesList == null) { // Should have been initialized by getAllRecipes
            allRecipesList = new ArrayList<>();
        } else {
            allRecipesList.clear(); // Clear before loading to prevent duplicates if this method were ever called again
        }

        try {
            // LUZON RECIPES
            String descSinanglaw = context != null ? context.getString(R.string.desc_sinanglaw) : "N/A";
            List<String> sinanglawIngredients = Arrays.asList(
                    "1 kg beef brisket or tripe, cleaned",
                    "1 large onion, quartered",
                    "4 cloves garlic, crushed",
                    "2 thumbs ginger, sliced",
                    "2 pcs bay leaves",
                    "1 cup beef blood (optional)",
                    "6 cups water",
                    "1/3 cup bile or ampalaya juice (to taste)",
                    "1 bunch spring onions, cut into 2-inch pieces",
                    "Salt and black pepper to taste"
            );
            List<String> sinanglawInstructions = Arrays.asList(
                    "Boil beef with onion, garlic, ginger, bay leaves, and water. Simmer until tender.",
                    "Skim scum as needed to keep broth clear.",
                    "If using, whisk beef blood with a little hot broth, then stir into the pot.",
                    "Season with salt and black pepper. Add bile or ampalaya juice gradually to reach desired bitterness.",
                    "Add spring onions. Simmer 2–3 minutes, adjust seasoning, and serve hot."
            );
            allRecipesList.add(new Recipe(
                    "Sinanglaw",
                    "2 hrs",
                    "Luzon",
                    R.drawable.sinanglaw,
                    Arrays.asList(R.drawable.sinanglaw),
                    descSinanglaw,
                    sinanglawIngredients,
                    sinanglawInstructions,
                    false
            ));

            String descDinengdeng = context != null ? context.getString(R.string.desc_dinengdeng) : "N/A";
            List<String> dinengdengIngredients = Arrays.asList(
                    "1 bunch kangkong (water spinach)",
                    "1 bunch saluyot (jute leaves)",
                    "1 bunch malunggay leaves",
                    "1 medium onion, sliced",
                    "3 cloves garlic, minced",
                    "2 tomatoes, sliced",
                    "1 thumb ginger, sliced",
                    "2 tbsp fish sauce",
                    "1 cup water",
                    "Salt and pepper to taste"
            );
            List<String> dinengdengInstructions = Arrays.asList(
                    "Wash and prepare all vegetables. Set aside.",
                    "In a pot, sauté garlic, onion, and ginger until fragrant.",
                    "Add tomatoes and cook until soft.",
                    "Pour in water and bring to a boil.",
                    "Add fish sauce and season with salt and pepper.",
                    "Add vegetables starting with the stems, then leaves.",
                    "Simmer for 5-7 minutes until vegetables are tender.",
                    "Serve hot with rice."
            );
            allRecipesList.add(new Recipe(
                    "Dinengdeng",
                    "45 mins",
                    "Luzon",
                    R.drawable.dinengdeng,
                    Arrays.asList(R.drawable.dinengdeng),
                    descDinengdeng,
                    dinengdengIngredients,
                    dinengdengInstructions,
                    false
            ));

            String descPinikpikan = context != null ? context.getString(R.string.desc_pinikpikan) : "N/A";
            List<String> pinikpikanIngredients = Arrays.asList(
                    "1 whole chicken, cleaned",
                    "1 thumb ginger, sliced",
                    "3 cloves garlic, minced",
                    "1 medium onion, sliced",
                    "2 tbsp fish sauce",
                    "1 cup water",
                    "Salt and pepper to taste",
                    "Cooking oil"
            );
            List<String> pinikpikanInstructions = Arrays.asList(
                    "Heat oil in a pan and sauté garlic, onion, and ginger until fragrant.",
                    "Add chicken and cook until lightly browned.",
                    "Pour in water and bring to a boil.",
                    "Add fish sauce and season with salt and pepper.",
                    "Simmer for 30-40 minutes until chicken is tender.",
                    "Adjust seasoning to taste.",
                    "Serve hot with rice."
            );
            allRecipesList.add(new Recipe(
                    "Pinikpikan",
                    "45 mins",
                    "Luzon",
                    R.drawable.pinikpikan,
                    Arrays.asList(R.drawable.pinikpikan),
                    descPinikpikan,
                    pinikpikanIngredients,
                    pinikpikanInstructions,
                    false
            ));

            String descPinaisNaDulong = context != null ? context.getString(R.string.desc_pinais_na_dulong) : "N/A";
            List<String> pinaisNaDulongIngredients = Arrays.asList(
                    "1 cup dulong (silver fish)",
                    "1 cup coconut milk",
                    "1 medium onion, sliced",
                    "3 cloves garlic, minced",
                    "1 thumb ginger, sliced",
                    "2 tbsp fish sauce",
                    "1 cup water",
                    "Salt and pepper to taste",
                    "Cooking oil"
            );
            List<String> pinaisNaDulongInstructions = Arrays.asList(
                    "Clean and wash dulong thoroughly. Set aside.",
                    "Heat oil in a pan and sauté garlic, onion, and ginger until fragrant.",
                    "Add dulong and cook for 2-3 minutes.",
                    "Pour in water and bring to a boil.",
                    "Add coconut milk and fish sauce.",
                    "Season with salt and pepper.",
                    "Simmer for 10-15 minutes until flavors meld.",
                    "Serve hot with rice."
            );
            allRecipesList.add(new Recipe(
                    "Pinais na Dulong",
                    "30 mins",
                    "Luzon",
                    R.drawable.pinais_na_dulong,
                    Arrays.asList(R.drawable.pinais_na_dulong),
                    descPinaisNaDulong,
                    pinaisNaDulongIngredients,
                    pinaisNaDulongInstructions,
                    false
            ));

            String descPutoLanson = context != null ? context.getString(R.string.desc_puto_lanson) : "N/A";
            List<String> putoLansonIngredients = Arrays.asList(
                    "2 cups rice flour",
                    "1 cup sugar",
                    "1 cup coconut milk",
                    "1 tsp baking powder",
                    "1/2 tsp salt",
                    "Banana leaves for wrapping",
                    "String for tying"
            );
            List<String> putoLansonInstructions = Arrays.asList(
                    "Mix rice flour, sugar, baking powder, and salt in a bowl.",
                    "Gradually add coconut milk while mixing until smooth batter forms.",
                    "Cut banana leaves into squares and briefly pass over flame to soften.",
                    "Place 2-3 tbsp batter in center of each leaf square.",
                    "Fold leaves to wrap batter securely and tie with string.",
                    "Steam for 30-40 minutes until firm and cooked through.",
                    "Let cool before serving."
            );
            allRecipesList.add(new Recipe(
                    "Puto Lanson",
                    "45 mins",
                    "Luzon",
                    R.drawable.puto_lanson,
                    Arrays.asList(R.drawable.puto_lanson),
                    descPutoLanson,
                    putoLansonIngredients,
                    putoLansonInstructions,
                    false
            ));

            String descPancitSinanta = context != null ? context.getString(R.string.desc_pancit_sinanta) : "N/A";
            List<String> pancitSinantaIngredients = Arrays.asList(
                    "500g pancit noodles",
                    "200g pork, sliced",
                    "200g shrimp, peeled",
                    "1 cup cabbage, shredded",
                    "1 cup carrots, julienned",
                    "1 cup green beans, cut into 2-inch pieces",
                    "1 medium onion, sliced",
                    "4 cloves garlic, minced",
                    "2 tbsp soy sauce",
                    "2 tbsp fish sauce",
                    "1 cup chicken broth",
                    "Cooking oil",
                    "Salt and pepper to taste"
            );
            List<String> pancitSinantaInstructions = Arrays.asList(
                    "Soak pancit noodles in warm water for 10 minutes. Drain and set aside.",
                    "Heat oil in a large wok or pan. Sauté garlic and onion until fragrant.",
                    "Add pork and cook until lightly browned.",
                    "Add shrimp and cook until pink.",
                    "Add vegetables and stir-fry for 3-5 minutes.",
                    "Add soy sauce, fish sauce, and chicken broth. Bring to a boil.",
                    "Add noodles and toss until well combined.",
                    "Season with salt and pepper. Cook for 5-7 minutes until noodles are tender.",
                    "Serve hot."
            );
            allRecipesList.add(new Recipe(
                    "Pancit Sinanta",
                    "1 hr",
                    "Luzon",
                    R.drawable.pancit_sinanta,
                    Arrays.asList(R.drawable.pancit_sinanta),
                    descPancitSinanta,
                    pancitSinantaIngredients,
                    pancitSinantaInstructions,
                    false
            ));

            // VISAYAS RECIPES
            String descTinuom = context != null ? context.getString(R.string.desc_tinuom) : "N/A";
            List<String> tinuomIngredients = Arrays.asList(
                    "1 whole chicken, cut into serving pieces",
                    "1 large onion, sliced",
                    "4 cloves garlic, minced",
                    "2 thumbs ginger, sliced",
                    "2 tomatoes, sliced",
                    "1 cup water",
                    "2 tbsp fish sauce",
                    "Salt and pepper to taste",
                    "Cooking oil"
            );
            List<String> tinuomInstructions = Arrays.asList(
                    "Heat oil in a pot and sauté garlic, onion, and ginger until fragrant.",
                    "Add chicken pieces and cook until lightly browned.",
                    "Add tomatoes and cook until soft.",
                    "Pour in water and bring to a boil.",
                    "Add fish sauce and season with salt and pepper.",
                    "Simmer for 45-60 minutes until chicken is tender.",
                    "Adjust seasoning to taste.",
                    "Serve hot with rice."
            );
            allRecipesList.add(new Recipe(
                    "Tinu-om",
                    "1 hr 30 mins",
                    "Visayas",
                    R.drawable.tinuom,
                    Arrays.asList(R.drawable.tinuom),
                    descTinuom,
                    tinuomIngredients,
                    tinuomInstructions,
                    false
            ));

            String descLinagpang = context != null ? context.getString(R.string.desc_linagpang) : "N/A";
            List<String> linagpangIngredients = Arrays.asList(
                    "1 whole fish (tilapia or bangus), cleaned",
                    "1 large onion, sliced",
                    "4 cloves garlic, minced",
                    "2 thumbs ginger, sliced",
                    "2 tomatoes, sliced",
                    "1 cup water",
                    "2 tbsp fish sauce",
                    "Salt and pepper to taste",
                    "Cooking oil"
            );
            List<String> linagpangInstructions = Arrays.asList(
                    "Score the fish on both sides and season with salt and pepper.",
                    "Heat oil in a pan and sauté garlic, onion, and ginger until fragrant.",
                    "Add tomatoes and cook until soft.",
                    "Place fish in the pan and cook for 2-3 minutes on each side.",
                    "Add water and fish sauce. Bring to a boil.",
                    "Simmer for 15-20 minutes until fish is cooked through.",
                    "Adjust seasoning to taste.",
                    "Serve hot with rice."
            );
            allRecipesList.add(new Recipe(
                    "Linagpang",
                    "45 mins",
                    "Visayas",
                    R.drawable.linagpang,
                    Arrays.asList(R.drawable.linagpang),
                    descLinagpang,
                    linagpangIngredients,
                    linagpangInstructions,
                    false
            ));

            String descBinakol = context != null ? context.getString(R.string.desc_binakol) : "N/A";
            List<String> binakolIngredients = Arrays.asList(
                    "1 1/2 lbs. chicken sliced into serving pieces", "4 cups young coconut water", "1 cup young coconut meat",
                    "1 cup hot pepper leaves", "1 bunch lemongrass", "1 large plum tomato cubed",
                    "1 bunch scallions cut into 3 inch length pieces", "1 medium potato cubed", "1 medium yellow onion chopped",
                    "3 thumbs ginger crushed", "1 Knorr chicken cube", "1 1/2 teaspoons salt", "3/4 teaspoon ground black pepper"
            );
            List<String> binakolInstructions = Arrays.asList(
                    "Rub salt and pepper all over the chicken. Let it stay for 15 minutes.",
                    "Arrange the chicken, onion, tomato, ginger, and young coconut water in a pot. Turn on the heat. Let boil.",
                    "Put the lemongrass in the pot. Cover. Cook in low heat for 40 minutes.",
                    "Add the potato. Cover and then cook for 10 minutes.",
                    "Put the scallions, hot pepper leaves, and young coconut meat. Stir. Cook for 5 minutes.",
                    "Transfer to a serving bowl. Serve.", "Share and enjoy!"
            );
            allRecipesList.add(new Recipe(
                    "Binakol",
                    "1 hr 20 mins",
                    "Visayas",
                    R.drawable.binakol,
                    Arrays.asList(R.drawable.binakol),
                    descBinakol,
                    binakolIngredients,
                    binakolInstructions,
                    false
            ));

            String descKBL = context != null ? context.getString(R.string.desc_kbl) : "N/A";
            List<String> kblIngredients = Arrays.asList(
                    "1 1/2 lbs Pork Hocks sliced", "1 unripe jack fruit chopped", "1 cup pigeon pea (kadyos)",
                    "2 cups sweet potato leaves", "1 1/2 tablespoons sinigang mix or 5 pieces batuan", "3 to 5 stalks lemongrass",
                    "1 piece beef cube or pork cube", "6 cups water per batch", "salt and pepper to taste"
            );
            List<String> kblInstructions = Arrays.asList(
                    "Pour water in a cooking pot (first batch) and add a little salt. Add pork hocks. Let boil and simmer for 5 minutes.",
                    "Throw away the liquid. Pour-in second batch of water and let boil.",
                    "Put-in lemon grass and beef cube. Simmer for 40 to 45 minutes or until pork is tender.",
                    "Add the pigeon peas. Cook for 20 to 25 minutes. Note: For dried pigeon peas, you need to soak it in water overnight.",
                    "Put-in the sinigang mix, salt, pepper, and jack fruit. Cook for 10 minutes.",
                    "Add the sweet potato leaves. Cover the cooking pot and turn the heat off.",
                    "Transfer to a serving bowl. Serve.", "Share and enjoy!"
            );
            allRecipesList.add(new Recipe(
                    "Kadyos, Baboy, Langka",
                    "1 hr 45 mins",
                    "Visayas",
                    R.drawable.kbl,
                    Arrays.asList(R.drawable.kbl),
                    descKBL,
                    kblIngredients,
                    kblInstructions,
                    false
            ));

            String descUtanBisaya = context != null ? context.getString(R.string.desc_utan_bisaya) : "N/A";
            List<String> utanBisayaIngredients = Arrays.asList(
                    "1 piece eggplant sliced", "10 pieces okra", "2 thumbs ginger sliced", "1 piece tomato wedged",
                    "5 stalks green onions sliced", "1 1/2 cups spinach or alugbati", "1 1/2 cup squash cubed",
                    "1 cup malunggay leaves", "2 pieces long green pepper", "2 slices fish fillet baked or fried",
                    "1 to 2 cups string beans cut into 2 inch length", "1 cup loofah patola, sliced", "salt to taste", "2 cups water"
            );
            List<String> utanBisayaInstructions = Arrays.asList(
                    "Bring the water to a boil.", "Add the ginger and squash. Continue to boil for 8 minutes (covered).",
                    "Stir-in the string beans, scallions, okra, and tomato. Let the liquid re-boil and then add the long green pepper and eggplant.",
                    "Stir and add the fish. Cover and cook for 10 minutes.",
                    "Add the patola and malunggay leaves. Cover and cook for 3 to 5 minutes. Add some salt to taste and spinach.",
                    "Transfer to a serving bowl. Serve."
            );
            allRecipesList.add(new Recipe(
                    "Utan Bisaya",
                    "40 mins",
                    "Visayas",
                    R.drawable.utan_bisaya,
                    Arrays.asList(R.drawable.utan_bisaya),
                    descUtanBisaya,
                    utanBisayaIngredients,
                    utanBisayaInstructions,
                    false
            ));

            String descInubarangManok = context != null ? context.getString(R.string.desc_inubarang_manok) : "N/A";
            List<String> inubarangManokIngredients = Arrays.asList(
                    "1 whole chicken, chopped", "1 whole onion, chopped", "4 cloves of garlic, chopped", "5 bay leaves",
                    "salt to taste", "whole peppercorn to taste", "5 cups heart of palm", "3 stalks lemongrass"
            );
            List<String> inubarangManokInstructions = Arrays.asList(
                    "Boil the chicken in one pot of water together with the onions, garlic, the peppercorn, salt, and bay leaves.",
                    "When the chicken is nearly finished cooking, add the heart of palm and lemon grass. Let all the ingredients simmer for 30 more minutes or until the chicken and the heart of palm are completely cooked.",
                    "Serve with steamed rice."
            );
            allRecipesList.add(new Recipe(
                    "Inubarang Manok",
                    "1 hr 15 mins",
                    "Visayas",
                    R.drawable.inubarang_manok,
                    Arrays.asList(R.drawable.inubarang_manok),
                    descInubarangManok,
                    inubarangManokIngredients,
                    inubarangManokInstructions,
                    false
            ));

            // MINDANAO RECIPES
            String descPalapa = context != null ? context.getString(R.string.desc_palapa) : "N/A";
            List<String> palapaIngredients = Arrays.asList(
                    "1 cup white scallions, finely chopped", "1/2 cup ginger, pounded", "1/4 cup turmeric, grated",
                    "8 birds eye chillies, finely chopped", "1 cup fresh coconut, grated and toasted", "1/2 tsp salt"
            );
            List<String> palapaInstructions = Arrays.asList(
                    "Finely chop scallions, ginger, turmeric, and chillies.",
                    "Toast grated coconut in dry pan until golden, stirring constantly, about 5 mins.",
                    "Mix all ingredients except salt in large bowl.",
                    "Heat mixture in dry pan over medium-low. Stir constantly for 10-12 mins until dry and fragrant.",
                    "Add salt if desired. Cool completely.",
                    "Transfer to sterilized glass jar. Refrigerate for up to 1 month."
            );
            allRecipesList.add(new Recipe(
                    "Palapa",
                    "30 mins",
                    "Mindanao",
                    R.drawable.palapa,
                    Arrays.asList(R.drawable.palapa),
                    descPalapa,
                    palapaIngredients,
                    palapaInstructions,
                    false
            ));

            String descBalbacua = context != null ? context.getString(R.string.desc_balbacua) : "N/A";
            List<String> balbacuaIngredients = Arrays.asList(
                    "5 lbs. cow trotters", "1 Knorr Beef Cube", "1 bunch lemongrass (white part) cut in 4-inch pieces",
                    "1 bell pepper sliced", "3 tablespoons salted black beans", "1 bunch green onions cut in 2-inch pieces",
                    "3 Jalapeno pepper", "1 teaspoon ground black pepper", "8 ounces tomato sauce", "10 cups water",
                    "2 teaspoons annatto powder", "5 cloves garlic crushed", "1 onion chopped", "2 knobs ginger crushed",
                    "Fish sauce to taste", "3 tablespoons cooking oil"
            );
            List<String> balbacuaInstructions = Arrays.asList(
                    "Heat oil in a pan. Sauté garlic, onion, and ginger until the onion softens. Set aside.",
                    "Combine trotters, 10 cups water, ground black pepper, and lemongrass in a cooking pot. Let it boil. Adjust the stove to the lowest heat setting and then simmer for 3 hours or until the meat and fibers on the trotters soften.",
                    "Remove the lemongrass. Add the annatto powder, sauteed aromatics (onion, garlic, and ginger), salted black beans, and Knorr Beef Cube. Continue cooking for 30 minutes.",
                    "Add jalapeno, bell pepper, and green onions. Cook for 10 minutes.",
                    "Season with fish sauce to taste. Serve hot." // Added seasoning step
            );
            allRecipesList.add(new Recipe(
                    "Balbacua",
                    "4 hrs",
                    "Mindanao",
                    R.drawable.balbacua,
                    Arrays.asList(R.drawable.balbacua),
                    descBalbacua,
                    balbacuaIngredients,
                    balbacuaInstructions,
                    false
            ));

            String descPanara = context != null ? context.getString(R.string.desc_panara) : "N/A";
            List<String> panaraIngredients = Arrays.asList(
                    "2 cups chopped bottle gourd (upo)", "10 pieces medium shrimp (shells and head removed, chopped)",
                    "1 medium yellow onion minced", "1 teaspoon garlic powder", "2 cups cooking oil (for frying)",
                    "15 pieces square wonton wrapper", "1 egg beaten", "Salt and pepper to taste"
            );
            List<String> panaraInstructions = Arrays.asList(
                    "Prepare the filling by heating 2 tablespoons of cooking oil in a pan.",
                    "Saute the onion. Add the shrimp and cook for 1 minute.",
                    "Put-in the chopped upo. Put-in the garlic powder. Stir and cook for 3 to 4 minutes.",
                    "Add salt and pepper to taste. Stir.", "Transfer to a plate. Let the temperature cool down.",
                    "Wrap the mixture in the wonton wrapper. Do this by first lining the sides of the wrapper with beaten egg. Dip your finger into the beaten egg and run it through the side of the wrapper. Scoop about a tablespoon of mixture and place it in the middle of the wrapper. Fold the wrapper such that a triangular shape is formed. Press the sides to seal. Do this procedure until the entire mixture is consumed.",
                    "Heat the remaining oil in a cooking pot.",
                    "Deep fry the wontons with fillings until the color turns medium to golden brown.", // Corrected "filings" to "fillings"
                    "Transfer to a serving plate. Serve!"
            );
            allRecipesList.add(new Recipe(
                    "Panara",
                    "Approx 45 mins - 1 hr",
                    "Mindanao",
                    R.drawable.panara,
                    Arrays.asList(R.drawable.panara),
                    descPanara,
                    panaraIngredients,
                    panaraInstructions,
                    false
            ));

            String descTiulaItum = context != null ? context.getString(R.string.desc_tiula_itum) : "N/A";
            List<String> tiulaItumIngredients = Arrays.asList(
                    "1 kg beef brisket, cubed", "1/2 cup grated coconut meat (for burning/charring)",
                    "4 stalks lemongrass, white section only pounded", "3 birds eye chillies, finely chopped", "4 cups beef stock",
                    "1 thumb sized ginger, thinly sliced", "1/2 thumb sized turmeric, thinly sliced", "6 cloves garlic, minced",
                    "3 pcs shallots, thinly sliced", "salt", "freshly ground black pepper", "oil"
            );
            List<String> tiulaItumInstructions = Arrays.asList(
                    "Place coconut meat on an aluminium lined baking tray. Place in the oven on the highest grill setting, cook until burnt. It should be black burnt, let it cool then place in a food processor to make into powder.",
                    "Season beef with salt and freshly ground black pepper.",
                    "In a pot heat oil then brown beef pieces on all sides, in batches. Remove beef pieces then set it aside.",
                    "In the same pot add oil if needed, then sauté garlic, shallots, ginger, turmeric, chillies and burnt coconut powder.",
                    "Add the beef back together with the lemongrass then pour the beef stock. Bring to a boil then simmer for 1 1/2 hours in low heat.",
                    "Season with salt and freshly ground black pepper then serve."
            );
            allRecipesList.add(new Recipe(
                    "Tiula Itum",
                    "2 hrs 15 mins",
                    "Mindanao",
                    R.drawable.tiula_itum,
                    Arrays.asList(R.drawable.tiula_itum),
                    descTiulaItum,
                    tiulaItumIngredients,
                    tiulaItumInstructions,
                    false
            ));

            String descPyanggangManok = context != null ? context.getString(R.string.desc_pyanggang_manok) : "N/A";
            List<String> pyanggangManokIngredients = Arrays.asList(
                    "500g chicken drumsticks", "1/2 cup pamapa itum (burnt coconut paste)", "1 tbsp oil",
                    "1 small onion, finely diced", "2 cloves garlic, minced", "1 cup coconut cream",
                    "1/2 cup coconut milk", "lemongrass (optional, e.g., 1 stalk, bruised)", "1 tbsp chopped red chilies"
            );
            List<String> pyanggangManokInstructions = Arrays.asList(
                    "Marinate chicken: Combine chicken drumsticks and pamapa itum in a mixing bowl. Stir to evenly coat the chicken pieces. Cover and let sit in the fridge for 1 hour.",
                    "Braise chicken: Heat oil in a wide skillet or pot over medium heat. Add onion and garlic, then cook until onion is soft and translucent, about 3 minutes. Stir in coconut cream, coconut milk, lemongrass (if using), and chilies. Add chicken pieces to the pot. Once liquid is boiling, reduce heat slightly. Cover pot and simmer until chicken is cooked through and gravy has thickened, about 20 minutes. You can stop here, or move on to grilling the chicken.",
                    "Prepare for grilling: Heat a grill pan over high heat and brush the pan with oil. Place chicken pieces on the grill and cook for 1 minute. Flip to cook the other side, another 1 minute. Transfer chicken pieces to a serving plate. Spoon or brush gravy from the pan over the chicken pieces. Serve hot with steamed rice."
            );
            allRecipesList.add(new Recipe(
                    "Pyanggang Manok",
                    "1 hr 40 mins",
                    "Mindanao",
                    R.drawable.pyanggang_manok,
                    Arrays.asList(R.drawable.pyanggang_manok),
                    descPyanggangManok,
                    pyanggangManokIngredients,
                    pyanggangManokInstructions,
                    false
            ));

            String descSinina = context != null ? context.getString(R.string.desc_sinina) : "N/A";
            List<String> sininaIngredients = Arrays.asList(
                    "1 kg beef brisket or goat meat, cut into chunks", "2 tbsp palapa (a paste of scallions, ginger, garlic, and chili)",
                    "2 tbsp turmeric powder (or fresh turmeric, grated)", "2 tbsp cooking oil", "1 medium onion, finely chopped",
                    "4 cloves garlic, minced", "1 thumb-sized piece of ginger, sliced thinly", "2 cups coconut milk",
                    "1 cup coconut cream", "2 pcs lemongrass stalks, lightly pounded", "2 pcs bay leaves",
                    "1 tbsp ground coriander", "1 tsp ground cumin", "2–3 pcs green chilies (optional, for extra heat)",
                    "Salt and black pepper to taste"
            );
            List<String> sininaInstructions = Arrays.asList(
                    "Heat oil in a large pot over medium heat. Add the onion, garlic, and ginger. Sauté until onion turns translucent, about 3 minutes. Stir in the palapa and turmeric, cooking until fragrant.",
                    "Add beef or goat chunks to the pot. Cook, stirring occasionally, until the meat is lightly browned and coated with spices, about 8–10 minutes.",
                    "Pour in coconut milk, then add lemongrass, bay leaves, coriander, and cumin. Stir well and bring the mixture to a gentle boil.",
                    "Reduce heat to low, cover the pot, and let simmer until meat is tender, about 1.5 to 2 hours (adding water as needed to prevent drying out). Stir occasionally to avoid sticking.",
                    "Once meat is tender and curry has thickened, stir in the coconut cream. Add green chilies (if using) and season with salt and black pepper. Simmer uncovered for another 10 minutes until flavors meld and sauce becomes rich."
            );
            allRecipesList.add(new Recipe(
                    "Sinina",
                    "2 hrs 15 mins",
                    "Mindanao",
                    R.drawable.sinina,
                    Arrays.asList(R.drawable.sinina),
                    descSinina,
                    sininaIngredients,
                    sininaInstructions,
                    false
            ));

            String descPiyarenUdang = context != null ? context.getString(R.string.desc_piyaren_udang) : "N/A";
            List<String> piyarenUdangIngredients = Arrays.asList(
                    "500g fresh prawns, cleaned and deveined (leave shells on for richer flavor, optional)",
                    "2 tbsp palapa (scallion-ginger-chili paste)", "1 tsp turmeric powder (or 1-inch fresh turmeric, grated)",
                    "2 tbsp cooking oil", "1 medium onion, finely chopped", "3 cloves garlic, minced",
                    "1 thumb-sized piece of ginger, thinly sliced", "1 cup coconut milk", "1/2 cup coconut cream",
                    "1 stalk lemongrass, lightly pounded (optional)", "2 pcs green chilies (optional, for mild heat)",
                    "Salt and black pepper to taste"
            );
            List<String> piyarenUdangInstructions = Arrays.asList(
                    "Heat oil in a wide pan over medium heat. Add onion, garlic, and ginger. Sauté until softened and fragrant. Stir in palapa and turmeric, cooking for 2–3 minutes to release their aroma.",
                    "Add prawns to the pan, tossing until they turn bright orange and are well coated in the spices, about 3–4 minutes.",
                    "Pour in coconut milk and lemongrass. Stir gently and bring to a simmer. Let cook for 5 minutes, allowing prawns to absorb the flavors.",
                    "Stir in coconut cream and green chilies (if using). Simmer uncovered for another 2–3 minutes until the sauce thickens slightly. Season with salt and black pepper.",
                    "Transfer to a serving bowl and enjoy hot with steamed rice. Perfect for festive gatherings where seafood is a centerpiece of abundance."
            );
            allRecipesList.add(new Recipe(
                    "Piyaren Udang",
                    "40 mins",
                    "Mindanao",
                    R.drawable.piyaren_udang,
                    Arrays.asList(R.drawable.piyaren_udang),
                    descPiyarenUdang,
                    piyarenUdangIngredients,
                    piyarenUdangInstructions,
                    false
            ));

            String descKinilawNaBariles = context != null ? context.getString(R.string.desc_kinilaw_na_bariles) : "N/A";
            List<String> kinilawNaBarilesIngredients = Arrays.asList(
                    "500g fresh tuna (bariles), cut into small cubes", "1 cup cane vinegar or coconut vinegar",
                    "1 medium red onion, finely chopped", "1 thumb-sized piece of ginger, finely julienned",
                    "2–3 pcs red or green chilies, sliced", "1 cucumber, thinly sliced (optional)",
                    "1/2 cup coconut milk (optional, for richer flavor – “kinilaw sa gata”)", "Salt and black pepper to taste",
                    "Calamansi juice, for finishing (optional)"
            );
            List<String> kinilawNaBarilesInstructions = Arrays.asList(
                    "Rinse tuna cubes briefly in cold water, then pat dry. Place in a mixing bowl.",
                    "Pour vinegar over the tuna and let it stand for 2–3 minutes to lightly cure the fish. Drain excess vinegar, leaving just enough to coat.",
                    "Mix in onion, ginger, and chilies. Toss gently to combine. Add cucumber slices if desired.",
                    "Stir in coconut milk for “kinilaw sa gata,” giving the dish a richer, smoother taste.",
                    "Sprinkle with salt and black pepper to taste. For added brightness, squeeze calamansi juice over the mixture.",
                    "Transfer to a chilled bowl or plate. Best enjoyed immediately as an appetizer or with steamed rice."
            );
            allRecipesList.add(new Recipe(
                    "Kinilaw na Bariles",
                    "20 mins",
                    "Mindanao (widely popular)",
                    R.drawable.kinilaw_na_bariles,
                    Arrays.asList(R.drawable.kinilaw_na_bariles),
                    descKinilawNaBariles,
                    kinilawNaBarilesIngredients,
                    kinilawNaBarilesInstructions,
                    false
            ));

            String descPiaparan = context != null ? context.getString(R.string.desc_piaparan) : "N/A";
            List<String> piaparanIngredients = Arrays.asList(
                    "1 kg chicken, cut into serving pieces (or substitute with seafood like prawns or fish)",
                    "2 tbsp palapa (scallion-ginger-chili paste)",
                    "1 cup freshly grated coconut (or desiccated coconut, lightly toasted)",
                    "1 tsp turmeric powder (or 1-inch fresh turmeric, grated)", "2 tbsp cooking oil",
                    "1 medium onion, finely chopped", "4 cloves garlic, minced", "1 thumb-sized piece of ginger, thinly sliced",
                    "2 cups coconut milk", "1 cup coconut cream", "2 stalks lemongrass, lightly pounded (optional)",
                    "2 pcs green chilies (optional, for heat)", "Salt and black pepper to taste"
            );
            List<String> piaparanInstructions = Arrays.asList(
                    "Heat oil in a large pan over medium heat. Add onion, garlic, and ginger. Cook until softened and fragrant. Stir in palapa and turmeric, cooking for 2–3 minutes to release flavors.",
                    "Add chicken pieces to the pan. Cook until lightly browned and well coated with the spice mixture.",
                    "Stir in grated coconut, mixing well with the chicken and spices. Toast lightly for a richer flavor.",
                    "Pour in coconut milk and add lemongrass. Bring to a gentle boil, then reduce heat and simmer for 30–40 minutes, or until chicken is tender.",
                    "Stir in coconut cream and green chilies (if using). Season with salt and black pepper. Simmer uncovered for another 5–10 minutes until the sauce thickens and flavors meld.",
                    "Transfer to a serving bowl. Enjoy hot with steamed rice, traditionally shared during festive Maranao gatherings."
            );
            allRecipesList.add(new Recipe(
                    "Piaparan",
                    "Approx 1 hr - 1 hr 15 mins",
                    "Mindanao",
                    R.drawable.piaparan,
                    Arrays.asList(R.drawable.piaparan),
                    descPiaparan,
                    piaparanIngredients,
                    piaparanInstructions,
                    false
            ));

            String descGinataangKuhol = context != null ? context.getString(R.string.desc_ginataang_kuhol) : "N/A";
            List<String> ginataangKuholIngredients = Arrays.asList(
                    "1 kg freshwater snails (kuhol), thoroughly cleaned*", "2 cups coconut milk", "1 cup coconut cream",
                    "1 medium onion, chopped", "4 cloves garlic, minced", "1 thumb-sized piece of ginger, sliced into thin strips",
                    "2–3 pcs red or green chilies, sliced (adjust to preferred heat)", "2 tbsp cooking oil",
                    "2 stalks lemongrass, lightly pounded (optional)", "Salt and black pepper to taste"
            );
            List<String> ginataangKuholInstructions = Arrays.asList(
                    "After soaking and cleaning, drain the snails well. Set aside.",
                    "Heat oil in a large pot over medium heat. Sauté onion, garlic, and ginger until fragrant and lightly golden.",
                    "Add the snails and pour in the coconut milk. Add lemongrass (if using) and chilies. Bring to a gentle simmer and cook for 10–15 minutes, stirring occasionally.",
                    "Stir in coconut cream and season with salt and black pepper. Simmer for another 5 minutes until the sauce thickens and flavors deepen.",
                    "Transfer to a serving bowl and enjoy hot with steamed rice, using toothpicks to pick the snails from their shells."
            );
            allRecipesList.add(new Recipe(
                    "Ginataang Kuhol",
                    "40 mins",
                    "Mindanao (also popular nationwide)",
                    R.drawable.ginataang_kuhol,
                    Arrays.asList(R.drawable.ginataang_kuhol),
                    descGinataangKuhol,
                    ginataangKuholIngredients,
                    ginataangKuholInstructions,
                    false
            ));

            String descBiyaring = context != null ? context.getString(R.string.desc_biyaring) : "N/A";
            List<String> biyaringIngredients = Arrays.asList(
                    "500g ground beef (or finely minced beef)", "2 tbsp palapa (scallion-ginger-chili paste)",
                    "3 cloves garlic, minced", "1 thumb-sized piece of ginger, grated", "1 medium onion, finely chopped",
                    "1 egg (for binding)", "1/2 cup breadcrumbs (optional, for firmer patties)",
                    "2 tbsp cooking oil (plus more for frying)", "Salt and black pepper to taste"
            );
            List<String> biyaringInstructions = Arrays.asList(
                    "In a large mixing bowl, combine ground beef, palapa, garlic, ginger, onion, egg, and breadcrumbs (if using). Season with salt and black pepper. Mix thoroughly until well combined.",
                    "Take small portions of the mixture and shape into round or oval patties, about 2–3 inches wide.",
                    "Heat oil in a pan over medium heat. Fry the patties in batches until golden brown and cooked through, about 3–4 minutes per side. Drain on paper towels to remove excess oil.",
                    "Arrange on a platter and serve warm as finger food or appetizers, often paired with rice or dipping sauces during festive occasions."
            );
            allRecipesList.add(new Recipe(
                    "Biyaring",
                    "Approx 30-45 mins",
                    "Mindanao",
                    R.drawable.biyaring,
                    Arrays.asList(R.drawable.biyaring),
                    descBiyaring,
                    biyaringIngredients,
                    biyaringInstructions,
                    false
            ));

            String descTinagtag = context != null ? context.getString(R.string.desc_tinagtag) : "N/A";
            List<String> tinagtagIngredients = Arrays.asList(
                    "2 cups rice flour", "1/2 cup sugar (adjust to taste)",
                    "1 1/2 cups water (adjust for pourable batter consistency)", "A pinch of salt",
                    "Cooking oil, for deep frying"
            );
            List<String> tinagtagInstructions = Arrays.asList(
                    "In a mixing bowl, whisk together rice flour, sugar, salt, and water until smooth and pourable. Batter should be slightly thin, like pancake batter.",
                    "Pour enough oil into a deep frying pan or wok. Heat over medium until hot but not smoking.",
                    "Using a perforated tinagtag mold (or a coconut shell or cup with small holes), drizzle the batter into the hot oil in thin, continuous strands, creating a lace-like pattern. Fry until crisp and light golden.",
                    "Remove the tinagtag from the oil and drain on paper towels to remove excess oil. Let cool slightly to crisp up further.",
                    "Arrange on a platter and serve as a festive snack during special gatherings. Best enjoyed freshly fried."
            );
            allRecipesList.add(new Recipe(
                    "Tinagtag",
                    "45 mins",
                    "Mindanao",
                    R.drawable.tinagtag,
                    Arrays.asList(R.drawable.tinagtag),
                    descTinagtag,
                    tinagtagIngredients,
                    tinagtagInstructions,
                    false
            ));

        } catch (Exception e) {
            Log.e(TAG, "Error loading string resources or creating recipes in loadRecipesIntoList: " + e.getMessage(), e);
        }
        Log.d(TAG, "loadRecipesIntoList - Finished. Total recipes loaded into static list: " + (allRecipesList != null ? allRecipesList.size() : 0));
    }
}

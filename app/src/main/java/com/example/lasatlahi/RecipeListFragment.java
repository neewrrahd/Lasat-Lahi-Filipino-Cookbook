package com.example.lasatlahi;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast; // For testing clicks

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
// Import NavController and Navigation
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
// NavHostFragment is generally not needed here if you use Navigation.findNavController

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// IMPORT YOUR ADAPTER AND THE PUBLIC CLICK LISTENER INTERFACE
import com.example.lasatlahi.adapters.OnRecipeClickListener;
import com.example.lasatlahi.adapters.RecipeAdapter;

import com.example.lasatlahi.databinding.FragmentRecipeListBinding;
import com.example.lasatlahi.models.Recipe;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import androidx.lifecycle.ViewModelProvider;
import com.example.lasatlahi.viewmodel.HomeViewModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// 1. IMPLEMENT THE OnRecipeClickListener INTERFACE
public class RecipeListFragment extends Fragment implements OnRecipeClickListener {

    private static final androidx.recyclerview.widget.RecyclerView.RecycledViewPool SHARED_POOL = new androidx.recyclerview.widget.RecyclerView.RecycledViewPool();

    private static final String ARG_REGION = "region";
    private String region;
    private FragmentRecipeListBinding binding;
    private RecipeAdapter recipeAdapter;
    private ArrayList<Recipe> recipeList;

    public RecipeListFragment() {
        // Required empty public constructor
    }

    public static RecipeListFragment newInstance(String regionName) {
        RecipeListFragment fragment = new RecipeListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_REGION, regionName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            region = getArguments().getString(ARG_REGION);
        }
        // recipeList is initialized in onViewCreated before adapter is set
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentRecipeListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setItemPrefetchEnabled(true);
        layoutManager.setInitialPrefetchItemCount(6);
        binding.recyclerViewRecipes.setLayoutManager(layoutManager);
        recipeList = new ArrayList<>(); // Initialize here

        // 2. PASS 'this' AS THE OnRecipeClickListener
        recipeAdapter = new RecipeAdapter(recipeList, this); // <<-- CORRECTED HERE

        binding.recyclerViewRecipes.setAdapter(recipeAdapter);
        binding.recyclerViewRecipes.setHasFixedSize(true);
        binding.recyclerViewRecipes.setItemViewCacheSize(12);
        binding.recyclerViewRecipes.setRecycledViewPool(SHARED_POOL);
        binding.recyclerViewRecipes.setItemAnimator(null);
        binding.recyclerViewRecipes.setNestedScrollingEnabled(false);

        // --- Your BottomNavigationView padding logic (keep as is) ---
        final BottomNavigationView finalBottomNavView;
        if (getActivity() != null) {
            finalBottomNavView = getActivity().findViewById(R.id.bottomNavView);
        } else {
            finalBottomNavView = null;
        }
        if (finalBottomNavView != null && finalBottomNavView.getVisibility() == View.VISIBLE) {
            finalBottomNavView.post(() -> {
                if (isAdded() && binding != null && binding.recyclerViewRecipes != null) {
                    int bottomNavHeight = finalBottomNavView.getHeight();
                    binding.recyclerViewRecipes.setPadding(
                            binding.recyclerViewRecipes.getPaddingLeft(),
                            binding.recyclerViewRecipes.getPaddingTop(),
                            binding.recyclerViewRecipes.getPaddingRight(),
                            bottomNavHeight
                    );
                    binding.recyclerViewRecipes.setClipToPadding(false);
                }
            });
        }
        // --- End of padding logic ---

        HomeViewModel vm = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);
        List<Recipe> cached = vm.getRecipesForRegion(region);
        if (cached == null || cached.isEmpty()) {
            // Build using your existing full method to preserve all recipes
            loadRecipesForRegion(region);
            vm.setRecipesForRegion(region, new ArrayList<>(recipeList));
            recipeAdapter.setRecipes(recipeList);
        } else {
            recipeAdapter.setRecipes(cached);
        }

        // Update selected tab index in VM so back navigation goes to the correct region
        int idx = 0;
        if ("Visayas".equals(region)) idx = 1;
        else if ("Mindanao".equals(region)) idx = 2;
        vm.setSelectedRegionIndex(idx);

        // Assuming textViewRegionNamePlaceholder is part of FragmentRecipeListBinding
        if (binding.textViewRegionNamePlaceholder != null) {
            binding.textViewRegionNamePlaceholder.setVisibility(View.GONE);
        }
        binding.recyclerViewRecipes.setVisibility(View.VISIBLE);
    }

    // --- YOUR FULL loadRecipesForRegion METHOD RESTORED ---
    private void loadRecipesForRegion(String regionName) {
        recipeList.clear();
        // Ensure context is available for getString(). Called from onViewCreated, so getContext() is fine.

        if ("Luzon".equals(regionName)) {
            recipeList.add(new Recipe("Sinanglaw", "2 hrs", "Luzon", R.drawable.sinanglaw,
                    Arrays.asList(R.drawable.sinanglaw),
                    getString(R.string.desc_sinanglaw),
                    Arrays.asList("1 kg beef innards (tripe, intestines, liver)", "1/2 cup beef bile (apdo)", "5-6 pcs kamias (bilimbi), sliced", "1 large onion, chopped", "4 cloves garlic, minced", "1 thumb-sized ginger, sliced", "Salt and pepper to taste", "Water"),
                    Arrays.asList("Clean beef innards thoroughly. Boil until tender, then slice into bite-sized pieces.", "In a pot, sauté garlic, onion, and ginger.", "Add the sliced innards and cook for a few minutes.", "Pour in water and bring to a boil. Simmer until flavors meld.", "Add kamias and beef bile. Season with salt and pepper.", "Cook for another 10-15 minutes. Serve hot."),
                    false));
            recipeList.add(new Recipe("Dinengdeng", "45 mins", "Luzon", R.drawable.dinengdeng,
                    Arrays.asList(R.drawable.dinengdeng),
                    getString(R.string.desc_dinengdeng),
                    Arrays.asList("Assorted vegetables (squash, string beans, okra, eggplant, bitter melon)", "1 pc grilled or fried fish (e.g., tilapia, bangus)", "2 tbsp bagoong isda (fermented fish paste)", "1 onion, sliced", "2 tomatoes, sliced", "Water"),
                    Arrays.asList("In a pot, boil water with onion and tomatoes.", "Add bagoong isda and let it simmer for a few minutes.", "Add the harder vegetables first (like squash), then the leafy ones and fish.", "Cook until vegetables are tender-crisp. Do not overcook.", "Serve hot."),
                    false));
            // ... (rest of your Luzon recipes) ...
            recipeList.add(new Recipe("Pinikpikan", "45 mins", "Luzon", R.drawable.pinikpikan,
                    Arrays.asList(R.drawable.pinikpikan),
                    getString(R.string.desc_pinikpikan),
                    Arrays.asList("1 whole native chicken, prepared ('pinikpikan' style if traditional)", "Etag (smoked/sun-dried salted pork)", "Ginger, crushed", "Onion, chopped", "Sayote (chayote), sliced (optional)", "Water", "Salt"),
                    Arrays.asList("If using traditionally prepared chicken, singe off any remaining feathers.", "Cut chicken into serving pieces.", "In a pot, boil water. Add chicken, etag, ginger, and onion.", "Simmer until chicken is tender.", "Add sayote if using, during the last few minutes of cooking.", "Season with salt to taste. Serve hot."),
                    false));
            recipeList.add(new Recipe("Pinais na Dulong", "30 mins", "Luzon", R.drawable.pinais_na_dulong,
                    Arrays.asList(R.drawable.pinais_na_dulong),
                    getString(R.string.desc_pinais_na_dulong),
                    Arrays.asList("250g dulong (tiny freshwater fish), cleaned", "1/2 cup coconut milk (kakang gata - first press)", "1 small onion, minced", "2 cloves garlic, minced", "1 thumb-sized ginger, minced", "Salt and pepper to taste", "Banana leaves, wilted, for wrapping"),
                    Arrays.asList("In a bowl, gently mix dulong, coconut milk, onion, garlic, and ginger.", "Season with salt and pepper.", "Prepare wilted banana leaves. Scoop a portion of the dulong mixture onto a piece of banana leaf.", "Wrap tightly and secure with a string or toothpick if necessary.", "Steam for 15-20 minutes or pan-fry until cooked through."),
                    false));
            recipeList.add(new Recipe("Puto Lanson", "45 mins", "Luzon", R.drawable.puto_lanson,
                    Arrays.asList(R.drawable.puto_lanson),
                    getString(R.string.desc_puto_lanson),
                    Arrays.asList("2 cups grated cassava (balinghoy)", "1 cup sugar (adjust to taste)", "1/2 cup grated coconut (niyog), for topping (optional)", "Banana leaves for lining steamer (optional)"),
                    Arrays.asList("Squeeze out excess liquid from the grated cassava using a cheesecloth or by hand.", "In a bowl, combine grated cassava and sugar. Mix well.", "If using, line a steamer with banana leaves.", "Spoon the cassava mixture into molds or directly onto the steamer lining.", "Steam for 20-30 minutes, or until cooked through (becomes translucent).", "Serve warm, optionally topped with grated coconut."),
                    false));
            recipeList.add(new Recipe("Pancit Sinanta", "1 hr", "Luzon", R.drawable.pancit_sinanta,
                    Arrays.asList(R.drawable.pancit_sinanta),
                    getString(R.string.desc_pancit_sinanta),
                    Arrays.asList("200g miki noodles (egg noodles)", "100g sotanghon (glass noodles), soaked", "Chicken broth", "Chicken breast, boiled and shredded", "Pork, sliced thinly", "Shrimp, shelled", "Clams (halaan)", "Onion, chopped", "Garlic, minced", "Carrots, julienned", "Cabbage, shredded", "Fish sauce (patis)", "Soy sauce", "Annatto powder (atsuete) for color (optional)", "Hard-boiled eggs and chicharon (pork rinds) for topping"),
                    Arrays.asList("In a wok or large pan, sauté garlic and onion.", "Add pork and cook until browned. Add chicken and shrimp, cook until pink.", "Pour in chicken broth. Add fish sauce, soy sauce, and annatto powder if using. Bring to a boil.", "Add clams and cook until shells open (discard any that don't open).", "Add miki noodles and cook until tender.", "Add soaked sotanghon, carrots, and cabbage. Cook until vegetables are tender-crisp and noodles have absorbed the sauce.", "Serve hot, topped with hard-boiled eggs and chicharon."),
                    false));
        } else if ("Visayas".equals(regionName)) {
            recipeList.add(new Recipe("Tinu-om", "1 hr 30 mins", "Visayas", R.drawable.tinuom,
                    Arrays.asList(R.drawable.tinuom),
                    getString(R.string.desc_tinuom),
                    Arrays.asList("1 whole native chicken, cut into pieces", "4 medium tomatoes, quartered", "2 large onions, quartered", "1 head garlic, crushed", "2 stalks lemongrass (tanglad), pounded", "Salt and pepper to taste", "Banana leaves for wrapping"),
                    Arrays.asList("Wash chicken pieces thoroughly.", "In a bowl, combine chicken, tomatoes, onions, garlic, and lemongrass.", "Season with salt and pepper. Mix well.", "Wilt banana leaves over an open flame or in hot water to make them pliable.", "Wrap portions of the chicken mixture in banana leaves, securing them tightly.", "Steam or simmer in a pot with a little water for about 1 to 1.5 hours, or until chicken is tender."),
                    false));
            recipeList.add(new Recipe("Linagpang", "45 mins", "Visayas", R.drawable.linagpang,
                    Arrays.asList(R.drawable.linagpang),
                    getString(R.string.desc_linagpang),
                    Arrays.asList("500g leftover grilled fish or chicken, flaked or cut", "1 large onion, sliced", "2 tomatoes, sliced", "3 cloves garlic, minced", "1 thumb-sized ginger, sliced", "Spring onions, chopped", "Water or broth", "Salt and pepper to taste", "Siling haba (long green chili), optional"),
                    Arrays.asList("In a pot, sauté garlic, onion, and ginger.", "Add tomatoes and cook until softened.", "Add the leftover grilled fish/meat.", "Pour in water or broth. Bring to a boil.", "Season with salt and pepper. Add siling haba if using.", "Simmer for 10-15 minutes to allow flavors to meld.", "Garnish with spring onions before serving."),
                    false));
            recipeList.add(new Recipe("Binakol", "45 mins", "Visayas", R.drawable.binakol,
                    Arrays.asList(R.drawable.binakol),
                    getString(R.string.desc_binakol),
                    Arrays.asList("1 whole native chicken, cut into pieces", "2 cups coconut water (from young coconuts)", "1 cup young coconut meat (buko), shredded", "1 onion, quartered", "1 thumb-sized ginger, sliced", "Lemongrass (tanglad), pounded (optional)", "Green papaya or sayote (chayote), sliced (optional)", "Salt and pepper to taste"),
                    Arrays.asList("In a pot, combine chicken pieces, coconut water, onion, ginger, and lemongrass (if using).", "Bring to a boil, then lower heat and simmer until chicken is tender (about 30-40 minutes).", "Add young coconut meat and green papaya or sayote (if using). Cook until vegetables are tender.", "Season with salt and pepper to taste. Serve hot."),
                    false));
            recipeList.add(new Recipe("Kadyos, Baboy, Langka", "1 hr 30 mins", "Visayas", R.drawable.kbl,
                    Arrays.asList(R.drawable.kbl),
                    getString(R.string.desc_kbl),
                    Arrays.asList("1/2 kg pork hock or belly, cut into cubes", "1 cup kadyos (pigeon peas), soaked", "2 cups unripe langka (jackfruit), sliced", "Batuan fruit (or tamarind, or other souring agent like sinigang mix)", "1 onion, quartered", "2 tomatoes, quartered", "Salt or fish sauce (patis) to taste", "Water"),
                    Arrays.asList("In a pot, boil pork with enough water until tender.", "Add soaked kadyos and cook until softened.", "Add unripe langka, onion, tomatoes, and batuan fruit (or other souring agent).", "Simmer until langka is tender and the soup has a sour taste.", "Season with salt or fish sauce. Serve hot."),
                    false));
            recipeList.add(new Recipe("Utan Bisaya", "30 mins", "Visayas", R.drawable.utan_bisaya,
                    Arrays.asList(R.drawable.utan_bisaya),
                    getString(R.string.desc_utan_bisaya),
                    Arrays.asList("Assorted vegetables (e.g., malunggay leaves, squash, okra, eggplant, string beans, alugbati, taro root)", "1 pc grilled or fried fish (optional, for flavor)", "1 onion, sliced", "2 tomatoes, sliced", "1 thumb-sized ginger, sliced", "Water", "Salt to taste"),
                    Arrays.asList("In a pot, bring water to a boil with ginger, onion, and tomatoes.", "Add harder vegetables first (like squash, taro root). Cook until slightly tender.", "Add the rest of the vegetables and fish (if using).", "Season with salt. Cook until all vegetables are tender-crisp. Do not overcook.", "Serve immediately."),
                    false));
            recipeList.add(new Recipe("Inubarang Manok", "1 hr 30 mins", "Visayas", R.drawable.inubarang_manok,
                    Arrays.asList(R.drawable.inubarang_manok),
                    getString(R.string.desc_inubarang_manok),
                    Arrays.asList("1 whole native chicken, cut into pieces", "2 cups ubad (banana pith), sliced thinly", "1 cup coconut milk (gata)", "1 onion, chopped", "4 cloves garlic, minced", "1 thumb-sized ginger, sliced", "Lemongrass (tanglad), pounded (optional)", "Siling labuyo (chili peppers), optional", "Salt and pepper to taste"),
                    Arrays.asList("Sauté garlic, onion, and ginger in a pot.", "Add chicken pieces and cook until lightly browned.", "Add ubad (banana pith) and lemongrass (if using). Cook for a few minutes.", "Pour in coconut milk and enough water to cover. Bring to a simmer.", "Season with salt, pepper, and siling labuyo (if using).", "Cook until chicken and ubad are tender, and the sauce has thickened slightly. Serve hot."),
                    false));


        } else if ("Mindanao".equals(regionName)) {
            // ... (your Mindanao recipes, ensure getString is called when context is available) ...
            recipeList.add(new Recipe("Palapa", "30 mins", "Mindanao", R.drawable.palapa, Arrays.asList(R.drawable.palapa), getString(R.string.desc_palapa),
                    Arrays.asList("2 cups sakurab (white scallions), finely chopped", "1/2 cup ginger, minced", "1/4 cup siling labuyo (bird's eye chili), minced (adjust to taste)", "1/4 cup oil", "Salt to taste"),
                    Arrays.asList("Wash and prepare all ingredients.", "In a pan, heat oil over medium heat.", "Sauté ginger until aromatic.", "Add sakurab and cook until softened.", "Stir in chili peppers.", "Season with salt. Cook for a few more minutes until flavors combine and most of the moisture has evaporated.", "Let cool and store in an airtight container."),
                    false));
            // ... (add all other Mindanao recipes)
            recipeList.add(new Recipe("Balbacua", "4 hrs", "Mindanao", R.drawable.balbacua, Arrays.asList(R.drawable.balbacua), getString(R.string.desc_balbacua),
                    Arrays.asList("1 kg oxtail, cut into 2-inch pieces", "1/4 cup peanuts, toasted and ground (or peanut butter)", "2 tbsp annatto seeds (atsuete), soaked in hot water and strained (for color)", "1 large onion, chopped", "4 cloves garlic, minced", "1 thumb-sized ginger, sliced", "2 pcs star anise", "1/4 cup soy sauce", "2 tbsp black beans (tausi), rinsed", "Salt and pepper to taste", "Saba bananas, sliced (optional)", "Beef broth or water"),
                    Arrays.asList("In a large pot, boil oxtail in water until tender (may take 2-3 hours, or use pressure cooker). Skim off impurities.", "In a separate pan, sauté garlic, onion, and ginger.", "Add the tender oxtail and brown slightly.", "Pour in soy sauce, annatto water, and beef broth. Add star anise and black beans.", "Simmer for about 30 minutes.", "Stir in ground peanuts (or peanut butter). Add saba bananas if using.", "Season with salt and pepper. Continue to simmer until sauce thickens to desired consistency. Serve hot."),
                    false));
            recipeList.add(new Recipe("Panara", "45 mins", "Mindanao", R.drawable.panara, Arrays.asList(R.drawable.panara), getString(R.string.desc_panara),
                    Arrays.asList("For the filling: 2 cups bean sprouts (togue), 1/2 cup ground pork or shrimp (optional), 1 onion (minced), 2 cloves garlic (minced), Soy sauce, Pepper", "For the wrapper: 2 cups all-purpose flour, 1/2 tsp salt, 1/2 cup water (approx.), Annatto powder for color (optional)", "Oil for frying"),
                    Arrays.asList("Prepare filling: Sauté garlic and onion. Add pork/shrimp and cook. Add bean sprouts, soy sauce, and pepper. Cook until sprouts are tender-crisp. Set aside to cool.", "Prepare wrapper: Combine flour, salt, and annatto (if using). Gradually add water to form a firm dough. Knead until smooth. Rest for 15 mins.", "Roll out dough thinly and cut into circles (3-4 inch diameter).", "Place a spoonful of filling on one half of each circle. Fold over to form a half-moon and crimp edges with a fork.", "Deep fry panara until golden brown and crispy. Drain excess oil."),
                    false));
            recipeList.add(new Recipe("Tiula Itum", "2 hrs", "Mindanao", R.drawable.tiula_itum, Arrays.asList(R.drawable.tiula_itum), getString(R.string.desc_tiula_itum),
                    Arrays.asList("1 kg beef, cut into cubes", "1 piece charred coconut meat (sunog na niyog), pounded or blended", "1 large onion, chopped", "4 cloves garlic, minced", "2 thumbs-sized ginger, sliced", "Lemongrass (tanglad), pounded", "Turmeric (luyang dilaw), sliced", "Siling labuyo (bird's eye chili), adjust to taste", "Beef broth or water", "Salt and pepper to taste"),
                    Arrays.asList("In a pot, combine beef, charred coconut, onion, garlic, ginger, lemongrass, and turmeric.", "Add enough beef broth or water to cover the meat. Bring to a boil.", "Lower heat and simmer for 1.5 to 2 hours, or until beef is very tender. Add more water if necessary.", "Add siling labuyo during the last 30 minutes of cooking.", "Season with salt and pepper to taste. Serve hot."),
                    false));
            recipeList.add(new Recipe("Pyanggang Manok", "1 hr", "Mindanao", R.drawable.pyanggang_manok, Arrays.asList(R.drawable.pyanggang_manok), getString(R.string.desc_pyanggang_manok),
                    Arrays.asList("1 whole chicken, cut into serving pieces", "For marinade/sauce: 1/2 cup charred coconut meat (sunog na niyog), pounded/blended", "1 onion, chopped", "4 cloves garlic, minced", "1 thumb-sized ginger, minced", "Lemongrass, minced", "Turmeric powder or fresh turmeric, minced", "Siling labuyo, minced", "Coconut milk (optional, for simmering)", "Salt and pepper"),
                    Arrays.asList("Combine all marinade/sauce ingredients. Rub onto chicken pieces and marinate for at least 30 minutes (preferably longer).", "Grill the marinated chicken pieces until cooked through and slightly charred.", "Optional: After grilling, you can simmer the chicken in a bit of coconut milk mixed with any remaining marinade for a saucier dish.", "Serve hot, often with a dipping sauce (palapa or soy sauce with calamansi)."),
                    false));
            recipeList.add(new Recipe("Sinina", "1 hr", "Mindanao", R.drawable.sinina, Arrays.asList(R.drawable.sinina), getString(R.string.desc_sinina),
                    Arrays.asList("1 kg beef or goat meat, cut into cubes", "1 cup coconut milk (kakang gata)", "1/4 cup palapa (or mix of minced onion, garlic, ginger, chili)", "2 tbsp turmeric powder (or fresh turmeric, grated)", "Lemongrass (tanglad), pounded", "Salt to taste", "Water or beef broth"),
                    Arrays.asList("In a pot, combine beef/goat meat, palapa, turmeric, and lemongrass.", "Add enough water or broth to cover the meat. Bring to a boil.", "Lower heat and simmer until meat is tender (about 1-1.5 hours).", "Pour in coconut milk and continue to simmer until the sauce thickens.", "Season with salt to taste. Serve hot with rice."),
                    false));
            recipeList.add(new Recipe("Piyaren Udang", "45 mins", "Mindanao", R.drawable.piyaren_udang, Arrays.asList(R.drawable.piyaren_udang), getString(R.string.desc_piyaren_udang),
                    Arrays.asList("500g large prawns, shelled and deveined (leave tails on if desired)", "1 cup palapa", "1/2 cup coconut milk (kakang gata)", "1 tbsp turmeric powder", "1 onion, chopped", "3 cloves garlic, minced", "Salt and pepper to taste", "Cooking oil"),
                    Arrays.asList("In a pan, heat oil and sauté garlic and onion until fragrant.", "Add palapa and turmeric powder. Cook for a few minutes, stirring constantly.", "Add prawns and cook until they turn pink.", "Pour in coconut milk. Simmer until the sauce thickens slightly.", "Season with salt and pepper to taste. Serve immediately."),
                    false));
            recipeList.add(new Recipe("Kinilaw na Bariles", "30 mins", "Mindanao", R.drawable.kinilaw_na_bariles, Arrays.asList(R.drawable.kinilaw_na_bariles), getString(R.string.desc_kinilaw_na_bariles),
                    Arrays.asList("500g fresh tuna loin (bariles), sushi-grade, cut into 1-inch cubes", "1 cup white vinegar (sukang tuba or cane vinegar)", "1 large red onion, thinly sliced", "2 thumbs-sized ginger, julienned", "3-5 siling labuyo (bird's eye chili), chopped (adjust to taste)", "1/2 cup coconut cream (kakang gata - optional, for a creamier version)", "Salt and black pepper to taste", "Cucumber and bell peppers, diced (optional garnish)"),
                    Arrays.asList("Wash tuna cubes quickly in a bit of vinegar or salted water, then drain well.", "In a non-metallic bowl, combine tuna, sliced red onion, ginger, and siling labuyo.", "Pour in white vinegar. Gently mix to ensure all tuna pieces are coated.", "Season with salt and black pepper. Mix again.", "Cover and refrigerate for at least 15-30 minutes to allow the vinegar to 'cook' the fish. For a more cooked texture, let it sit longer (up to an hour).", "If using coconut cream, stir it in just before serving.", "Garnish with diced cucumber and bell peppers if desired. Serve chilled."),
                    false));
            recipeList.add(new Recipe("Piaparan", "1 hr", "Mindanao", R.drawable.piaparan, Arrays.asList(R.drawable.piaparan), getString(R.string.desc_piaparan),
                    Arrays.asList("1 whole chicken, cut into serving pieces (or 500g seafood like fish or shrimp)", "2 cups grated coconut, lightly toasted (not burnt)", "1 cup coconut milk", "1/4 cup palapa (or mix of minced onion, garlic, ginger, chili)", "2 tbsp turmeric powder (or fresh turmeric, grated)", "Lemongrass (tanglad), pounded", "Salt and pepper to taste", "Water or chicken broth"),
                    Arrays.asList("In a pot, combine chicken/seafood, palapa, turmeric, and lemongrass.", "Add enough water or broth to cover. Bring to a boil.", "Lower heat and simmer until chicken/seafood is almost cooked.", "Add toasted grated coconut and coconut milk. Stir well.", "Continue to simmer until the sauce thickens and the chicken/seafood is fully cooked.", "Season with salt and pepper to taste. Serve hot."),
                    false));
            recipeList.add(new Recipe("Ginataang Kuhol", "1 hr", "Mindanao", R.drawable.ginataang_kuhol,
                    Arrays.asList(R.drawable.ginataang_kuhol),
                    getString(R.string.desc_ginataang_kuhol),
                    Arrays.asList("1 kg kuhol (freshwater snails), cleaned well", "2 cups coconut milk (gata)", "1 onion, chopped", "3 cloves garlic, minced", "1 thumb-sized ginger, sliced", "2-3 siling labuyo (chili peppers), optional", "1 stalk lemongrass (tanglad), pounded (optional)", "Salt and pepper to taste", "Vegetables like kangkong (water spinach) or sitaw (string beans), optional"),
                    Arrays.asList("Ensure kuhol are thoroughly cleaned (often soaked in water for hours or overnight, changing water frequently, and brushed). Trim off the pointed end of the shell.", "In a pot, sauté garlic, onion, and ginger.", "Add kuhol and cook for a few minutes.", "Pour in coconut milk. Add lemongrass and siling labuyo if using.", "Bring to a simmer and cook until kuhol are cooked through and the sauce has thickened (about 15-20 minutes).", "If adding vegetables, put them in during the last 5-7 minutes of cooking.", "Season with salt and pepper to taste. Serve hot."),
                    false));
            recipeList.add(new Recipe("Biyaring", "45 mins", "Mindanao", R.drawable.biyaring,
                    Arrays.asList(R.drawable.biyaring),
                    getString(R.string.desc_biyaring),
                    Arrays.asList("500g ground beef", "1/2 cup grated coconut, toasted", "1/4 cup palapa (or minced onion, garlic, ginger, chili)", "1 egg, beaten", "2 tbsp flour or breadcrumbs (optional, for binding)", "Salt and pepper to taste", "Oil for frying"),
                    Arrays.asList("In a bowl, combine ground beef, toasted grated coconut, palapa, beaten egg, and flour/breadcrumbs (if using).", "Season with salt and pepper. Mix thoroughly.", "Shape the mixture into small patties or logs.", "Heat oil in a frying pan.", "Fry the biyaring patties/logs until golden brown and cooked through.", "Drain excess oil on paper towels. Serve warm."),
                    false));
            recipeList.add(new Recipe("Tinagtag", "45 mins", "Mindanao", R.drawable.tinagtag,
                    Arrays.asList(R.drawable.tinagtag),
                    getString(R.string.desc_tinagtag),
                    Arrays.asList("2 cups rice flour", "1 cup sugar (adjust to taste)", "1/2 cup water (approx., to form a thin batter)", "Pinch of salt", "Cooking oil for deep frying", "Special ladle (pangariyas) with small holes, or a perforated coconut shell"),
                    Arrays.asList("In a bowl, combine rice flour, sugar, and salt.", "Gradually add water, mixing well to form a smooth, thin batter (consistency of thin pancake batter).", "Heat oil in a deep frying pan or wok.", "Once the oil is hot, dip the special ladle (pangariyas) into the batter.", "Quickly move the ladle over the hot oil in a circular or crisscross pattern, allowing the batter to drip through the holes and form a lace-like net.", "Fry until golden brown and crispy (this happens quickly).", "Carefully lift the tinagtag from the oil using a slotted spoon or tongs. Drain on paper towels.", "While still warm, you can fold or roll it if desired. Let cool completely to become very crisp."),
                    false));
        }


        if (recipeAdapter != null) {
            recipeAdapter.setRecipes(recipeList); // Update the adapter
        } else {
            // This case should ideally not happen if adapter is initialized in onViewCreated
            Log.e("RecipeListFragment", "RecipeAdapter is null when trying to set recipes for " + regionName);
        }
    }
    // --- END OF YOUR FULL loadRecipesForRegion METHOD ---

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Crucial to prevent memory leaks with ViewBinding
        if (binding != null && binding.recyclerViewRecipes != null) {
            binding.recyclerViewRecipes.setAdapter(null); // Clear adapter from RecyclerView
        }
        binding = null;
    }

    // 3. IMPLEMENT THE onRecipeClick METHOD FROM THE INTERFACE
    @Override
    public void onRecipeClick(Recipe recipe) {
        Log.d("RecipeListFragment", "Clicked on: " + recipe.getName() + " in region: " + region);
        // Toast.makeText(getContext(), "List Clicked: " + recipe.getName(), Toast.LENGTH_SHORT).show(); // You can keep this for testing if you want

        String recipeName = recipe.getName();
        Bundle bundle = new Bundle();
        bundle.putString("recipeName", recipeName); // Key "recipeName" must match arg in nav_graph

        NavController navController = null;
        try {
            // **IMPORTANT**: Replace R.id.nav_host_fragment_activity_main
            // with the actual ID of the NavHostFragment in your MainActivity's layout.
            navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_container);
        } catch (IllegalStateException e) {
            Log.e("RecipeListFragment", "Could not find NavController from Activity (likely NavHost ID issue or Activity not ready): " + e.getMessage());
            // Fallback strategy: Try finding from the current Fragment's view.
            // This works if this Fragment is itself a NavHost or directly managed by one.
            try {
                if (getParentFragment() != null && getParentFragment().getView() != null) {
                    // Try parent fragment's view (useful if this is a child in a ViewPager within a larger NavHost-managed fragment)
                    navController = Navigation.findNavController(getParentFragment().requireView());
                } else {
                    // Last attempt from current view
                    navController = Navigation.findNavController(requireView());
                }
            } catch (IllegalStateException e2) {
                Log.e("RecipeListFragment", "Fallback to find NavController from current/parent view also failed: " + e2.getMessage());
                Toast.makeText(getContext(), "Navigation system not found. Cannot navigate.", Toast.LENGTH_LONG).show();
                return; // Can't navigate
            }
        }


        if (navController != null) {
            try {
                // **IMPORTANT**: Ensure R.id.action_homeScreenFragment_to_recipeDetailFragment
                // is the correct action ID defined in your nav_graph.xml.
                // This action should be FROM the fragment that hosts your ViewPager2 (HomeScreenFragment, e.g., @id/navigation_home)
                // TO your RecipeDetailFragment.
                navController.navigate(R.id.action_homeScreenFragment_to_recipeDetailFragment, bundle);
            } catch (IllegalArgumentException e) {
                // This often happens if the action ID is incorrect for the current destination,
                // or the NavController is on a different graph.
                Log.e("RecipeListFragment", "Navigation failed (IllegalArgumentException): " + e.getMessage() +
                        ". Current NavController destination: " + navController.getCurrentDestination().getLabel());
                Toast.makeText(getContext(), "Navigation Error: Action not valid from current location. Check Logcat.", Toast.LENGTH_LONG).show();
            } catch (Exception e) { // Catch any other unexpected navigation errors
                Log.e("RecipeListFragment", "Unexpected navigation error: " + e.getMessage(), e);
                Toast.makeText(getContext(), "Unexpected Navigation Error. Check Logcat.", Toast.LENGTH_LONG).show();
            }
        } else {
            // This should ideally be caught by the e2 log above if both attempts fail.
            Log.e("RecipeListFragment", "NavController was null after all attempts. Cannot navigate.");
        }
    }
}

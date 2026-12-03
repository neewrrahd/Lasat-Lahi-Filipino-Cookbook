package com.example.lasatlahi.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DecodeFormat;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.lasatlahi.R; // For your drawable resources
import com.example.lasatlahi.databinding.ItemRecipeCardBinding; // Your ViewBinding class for list items
import com.example.lasatlahi.models.Recipe;

import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<Recipe> recipeList;
    private OnRecipeClickListener listener; // Using the separate public interface

    public RecipeAdapter(List<Recipe> recipeList, OnRecipeClickListener listener) {
        this.recipeList = recipeList; // The initial list
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemRecipeCardBinding binding = ItemRecipeCardBinding.inflate(inflater, parent, false);
        return new RecipeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe currentRecipe = recipeList.get(position);
        holder.bind(currentRecipe);

        holder.itemView.setOnClickListener(new View.OnClickListener() { // Changed to new OnClickListener for clarity
            @Override
            public void onClick(View view) {
                if (listener != null) {
                    listener.onRecipeClick(currentRecipe);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return recipeList == null ? 0 : recipeList.size();
    }

    /**
     * Call this method to update the list of recipes in the adapter.
     * It replaces the current list with the new list and notifies the adapter.
     * @param newRecipeList The new list of recipes to display.
     */
    public void setRecipes(List<Recipe> newRecipeList) {
        // It's generally safer to assign a new list or a copy if the original list passed to the
        // constructor is also being modified elsewhere, to avoid unexpected behavior.
        // However, if the fragment always passes a newly filtered list instance, this is fine.
        // For clarity, one might do:
        // this.recipeList.clear();
        // if (newRecipeList != null) {
        //    this.recipeList.addAll(newRecipeList);
        // }
        // But your current approach of replacing the reference is also common.
        this.recipeList = newRecipeList;
        notifyDataSetChanged(); // For simplicity. Consider DiffUtil for better performance with large lists.
    }

    class RecipeViewHolder extends RecyclerView.ViewHolder {
        private ItemRecipeCardBinding binding; // From your ViewBinding

        public RecipeViewHolder(ItemRecipeCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Recipe recipe) {
            binding.textViewRecipeName.setText(recipe.getName());
            binding.textViewPreparationTime.setText(recipe.getPreparationTime());
            binding.textViewRecipeOrigin.setText(recipe.getOrigin());

            // Use the correct getter: getImageResourceId() from your Recipe.java
            int imageResId = recipe.getImageResourceId();

            if (imageResId != 0) {
                Glide.with(itemView.getContext())
                        .load(imageResId)
                        .centerCrop()
                        .thumbnail(0.2f)
                        .dontAnimate()
                        .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                        .format(DecodeFormat.PREFER_RGB_565)
                        .placeholder(R.drawable.placeholder_recipe_card)
                        .error(R.drawable.img_placeholder_error)
                        .into(binding.imageViewRecipePhoto);
            } else {
                Glide.with(itemView.getContext())
                        .load(R.drawable.placeholder_recipe_card)
                        .centerCrop()
                        .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                        .format(DecodeFormat.PREFER_RGB_565)
                        .into(binding.imageViewRecipePhoto);
            }
        }
    }
}

package com.example.lasatlahi; // Make sure this matches your package name

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import androidx.recyclerview.widget.RecyclerView;
import androidx.activity.OnBackPressedCallback;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.example.lasatlahi.databinding.FragmentHomeScreenBinding;
import androidx.lifecycle.ViewModelProvider;
import com.example.lasatlahi.viewmodel.HomeViewModel;

public class HomeScreenFragment extends Fragment {

    private FragmentHomeScreenBinding binding; // For View Binding
    private RegionsPagerAdapter regionsPagerAdapter;
    private TabLayoutMediator tabMediator;

    public HomeScreenFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment using View Binding
        binding = FragmentHomeScreenBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Create the pager adapter once and reuse it across view recreations
        if (regionsPagerAdapter == null) {
            regionsPagerAdapter = new RegionsPagerAdapter(this);
        }
        setHasOptionsMenu(false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Reattach the existing adapter to avoid fragment recreation cost
        binding.viewPagerRegions.setAdapter(regionsPagerAdapter);
        // Prevent ViewPager2 from trying to restore state when reusing the adapter
        regionsPagerAdapter.setStateRestorationPolicy(RecyclerView.Adapter.StateRestorationPolicy.PREVENT);
        // Preload adjacent tabs to avoid visible recreate stutter when switching
        binding.viewPagerRegions.setOffscreenPageLimit(2);
        // Do not let the ViewPager2 save/restore its own view state to avoid restoreState crashes
        binding.viewPagerRegions.setSaveEnabled(false);

        // Restore the last selected region index from ViewModel
        HomeViewModel vm = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);
        int index = vm.getSelectedRegionIndex();
        if (index >= 0 && index < regionsPagerAdapter.getItemCount()) {
            binding.viewPagerRegions.setCurrentItem(index, false);
        }

        // Link the TabLayout and the ViewPager2 for this view instance
        if (tabMediator != null) {
            tabMediator.detach();
        }
        tabMediator = new TabLayoutMediator(binding.tabLayoutRegions, binding.viewPagerRegions,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("Luzon");
                            break;
                        case 1:
                            tab.setText("Visayas");
                            break;
                        case 2:
                            tab.setText("Mindanao");
                            break;
                    }
                });
        tabMediator.attach();

        // Keep ViewModel in sync when user changes tabs
        binding.viewPagerRegions.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                vm.setSelectedRegionIndex(position);
            }
        });

        // Handle back button press with system dispatcher so the dialog always shows
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        showLogoutConfirmationDialog();
                    }
                });

        // No deferred signaling; MainActivity controls visibility by destination
    }

    private void setupBackButtonHandler(View view) { }

    private void showLogoutConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes, Logout", (dialog, which) -> {
                    // Clear the persisted session before returning to the login screen.
                    new SessionManager(requireContext()).logoutUser();
                    // Navigate to login screen and clear the entire back stack
                    Navigation.findNavController(requireView()).navigate(R.id.action_homeScreenFragment_to_loginFragment);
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
        if (tabMediator != null) {
            tabMediator.detach();
            tabMediator = null;
        }
        binding.viewPagerRegions.setAdapter(null); // Good practice to clear adapter
        binding = null; // Important to prevent memory leaks with View Binding in fragments
    }


    // --- THIS IS THE PART YOU REPLACE ---
    // Inner class for the ViewPager2 adapter (or you can make it a separate file later)
    class RegionsPagerAdapter extends FragmentStateAdapter {
        private final long[] stableIds = new long[]{
                "Luzon".hashCode(),
                "Visayas".hashCode(),
                "Mindanao".hashCode()
        };
        public RegionsPagerAdapter(@NonNull Fragment fragment) {
            super(fragment);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            // NOW we use RecipeListFragment.newInstance()
            switch (position) {
                case 0:
                    return RecipeListFragment.newInstance("Luzon"); // Use the newInstance method
                case 1:
                    return RecipeListFragment.newInstance("Visayas");
                case 2:
                    return RecipeListFragment.newInstance("Mindanao");
                default:
                    // This should ideally not happen
                    return new Fragment(); // Fallback, or throw an IllegalArgumentException
            }
        }

        @Override
        public int getItemCount() {
            return 3; // We have three tabs: Luzon, Visayas, Mindanao
        }

        @Override
        public long getItemId(int position) {
            return stableIds[position];
        }

        @Override
        public boolean containsItem(long itemId) {
            for (long id : stableIds) {
                if (id == itemId) return true;
            }
            return false;
        }
    }
    // --- END OF REPLACEMENT ---
}


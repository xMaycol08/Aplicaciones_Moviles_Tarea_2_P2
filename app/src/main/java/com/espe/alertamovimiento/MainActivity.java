package com.espe.alertamovimiento;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.espe.alertamovimiento.databinding.ActivityMainBinding;

/** Actividad única: aloja el NavHost y la barra de navegación inferior. */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        int navHostPaddingTop = binding.navHostFragment.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(binding.navHostFragment, (view, insets) -> {
            int statusBarInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            view.setPadding(view.getPaddingLeft(), navHostPaddingTop + statusBarInset,
                    view.getPaddingRight(), view.getPaddingBottom());
            return insets;
        });

        Fragment host = getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        NavController navController = ((NavHostFragment) host).getNavController();
        NavigationUI.setupWithNavController(binding.bottomNav, navController);
    }
}

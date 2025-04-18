package com.example.urbaneaze.models.Members;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;
import com.example.urbaneaze.models.Admin.AdminMembersFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MemberDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_dashboard);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Load the HomeFragment by default
        if (savedInstanceState == null) {
            loadFragment(new MemberHomeFragment());
        }

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;

                if (item.getItemId() == R.id.nav_home) {
                    selectedFragment = new MemberHomeFragment();
                } else if (item.getItemId() == R.id.nav_members) {
                    selectedFragment = new AdminMembersFragment(); // Use Fragment
                } else if (item.getItemId() == R.id.nav_announcements) {
                    selectedFragment = new MemberAnnouncementFragment(); // Use Fragment
                } else if (item.getItemId() == R.id.nav_profile) {
                    selectedFragment = new MemberProfileFragment(); // Use Fragment
                }

                if (selectedFragment != null) {
                    loadFragment(selectedFragment);
                    return true;
                }
                return false;
            }
        });
    }

    // Function to load fragments
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frame_container, fragment)
                .commit();
    }
}

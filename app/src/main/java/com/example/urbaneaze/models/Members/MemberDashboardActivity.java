package com.example.urbaneaze.models.Members;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.urbaneaze.R;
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

        // ✅ BUG-22 fix: use non-deprecated setOnItemSelectedListener
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            if (item.getItemId() == R.id.nav_home) {
                selectedFragment = new MemberHomeFragment();
            } else if (item.getItemId() == R.id.nav_members) {
                // ✅ BUG-04 fix: use read-only MemberListFragment instead of AdminMembersFragment
                selectedFragment = new MemberListFragment();
            } else if (item.getItemId() == R.id.nav_announcements) {
                selectedFragment = new MemberAnnouncementFragment();
            } else if (item.getItemId() == R.id.nav_profile) {
                selectedFragment = new MemberProfileFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frame_container, fragment)
                .commit();
    }
}

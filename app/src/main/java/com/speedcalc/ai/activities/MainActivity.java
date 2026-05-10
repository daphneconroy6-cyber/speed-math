package com.speedcalc.ai.activities;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.speedcalc.ai.R;
import com.speedcalc.ai.fragments.AccountFragment;
import com.speedcalc.ai.fragments.DashboardFragment;
import com.speedcalc.ai.fragments.PracticeFragment;
import com.speedcalc.ai.fragments.QuizFragment;
import com.speedcalc.ai.fragments.RevisionFragment;

/**
 * Main container for the 5 bottom-nav tabs.
 * Fragments are created lazily and cached to keep scroll/state between tab switches.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG_PRACTICE = "practice";
    private static final String TAG_REVISION = "revision";
    private static final String TAG_QUIZ = "quiz";
    private static final String TAG_DASHBOARD = "dashboard";
    private static final String TAG_ACCOUNT = "account";

    private String currentTag;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_practice)   return show(TAG_PRACTICE,  PracticeFragment::new);
            if (id == R.id.nav_revision)   return show(TAG_REVISION,  RevisionFragment::new);
            if (id == R.id.nav_quiz)       return show(TAG_QUIZ,      QuizFragment::new);
            if (id == R.id.nav_dashboard)  return show(TAG_DASHBOARD, DashboardFragment::new);
            if (id == R.id.nav_account)    return show(TAG_ACCOUNT,   AccountFragment::new);
            return false;
        });

        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_practice);
        }
    }

    private interface FragmentFactory { @NonNull Fragment create(); }

    /** Shows the tab identified by {@code tag}, adding it on first use and hiding the rest. */
    private boolean show(@NonNull String tag, @NonNull FragmentFactory factory) {
        FragmentManager fm = getSupportFragmentManager();

        Fragment target = fm.findFragmentByTag(tag);
        if (target == null) {
            target = factory.create();
            fm.beginTransaction()
                    .add(R.id.fragmentContainer, target, tag)
                    .commitNowAllowingStateLoss();
        }

        if (tag.equals(currentTag)) return true;

        androidx.fragment.app.FragmentTransaction tx = fm.beginTransaction();
        for (Fragment f : fm.getFragments()) {
            if (f != target && f.isAdded() && !f.isHidden()) tx.hide(f);
        }
        tx.show(target).commitNowAllowingStateLoss();
        currentTag = tag;
        return true;
    }
}

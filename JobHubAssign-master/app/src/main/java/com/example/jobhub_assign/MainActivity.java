package com.example.jobhub_assign;

//import static com.example.jobhub_assign.NotificationWorker.CHANNEL_ID;

import static com.example.jobhub_assign.NotificationWorker.CHANNEL_ID;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.WorkRequest;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {
    private static final int NOTIFICATION_PERMISSION_CODE = 100;
    // Check and request notification permission for Android 13 and above


    private BottomNavigationView bottomNav;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
            }
        }
        FirebaseApp.initializeApp(this);

        // Check if the user is already signed in
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        NavHostFragment host = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.NHFMain);
        NavController navController = host.getNavController();

        if (currentUser == null) {
            // User not logged in, navigate to first page
            navController.navigate(R.id.first_page);
        } else {
            // User logged in, navigate to the home fragment
            navController.navigate(R.id.DestHome);
            //scheduleNotificationEvery10Seconds();
            scheduleDailyNotification();
            createNotificationChannel();
        }


        // Initialize the Toolbar and set it as the ActionBar
        Toolbar toolbar = findViewById(R.id.TBMainAct);
        setSupportActionBar(toolbar);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationIcon(R.drawable.ic_up_icon);

        // Set up Bottom Navigation View
        bottomNav = findViewById(R.id.bottom_nav_view);
        setupBottomNavMenu(navController);

        // Listen for navigation destination changes
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            // Handle Toolbar visibility
            if (destination.getId() == R.id.first_page) {
                toolbar.setVisibility(View.GONE); // Hide Toolbar for login/signup
            } else {
                toolbar.setVisibility(View.VISIBLE); // Show Toolbar for other pages
            }
            if (destination.getLabel() != null) {
                setTitle(destination.getLabel());  // Set the Toolbar title to the fragment label
            }
            // Set Navigation Icon dynamically
            if (destination.getId() == R.id.DestHome) {
                toolbar.setNavigationIcon(R.drawable.ic_home);
                toolbar.setNavigationOnClickListener(null); // Disable click action
            } else if (destination.getId() == R.id.DestSearch) {
                toolbar.setNavigationIcon(R.drawable.ic_search);
                toolbar.setNavigationOnClickListener(null); // Disable click action
            } else if (destination.getId() == R.id.DestResources) {
                toolbar.setNavigationIcon(R.drawable.ic_resource);
                toolbar.setNavigationOnClickListener(null); // Disable click action
            } else if (destination.getId() == R.id.DestForum) {
                toolbar.setNavigationIcon(R.drawable.ic_forum);
                toolbar.setNavigationOnClickListener(null); // Disable click action
            } else if (destination.getId() == R.id.DestProfile) {
                toolbar.setNavigationIcon(R.drawable.ic_profile);
                toolbar.setNavigationOnClickListener(null); // Disable click action
            } else {
                toolbar.setNavigationIcon(R.drawable.ic_up_icon); // Default icon for other pages
                toolbar.setNavigationOnClickListener(v -> onSupportNavigateUp()); // Enable back navigation
            }

            // Show or hide Bottom Navigation View
            if (destination.getId() == R.id.first_page ||
                    destination.getId() == R.id.signUp ||
                    destination.getId() == R.id.login_page2 ||
                    destination.getId() == R.id.resetPassword) {
                bottomNav.setVisibility(View.GONE); // Hide Bottom Navigation
            } else {
                bottomNav.setVisibility(View.VISIBLE); // Show Bottom Navigation
            }

            // Manage settings menu visibility
            if (destination.getId() == R.id.DestProfile) {
                // Show the settings icon for the Profile page
                toolbar.getMenu().clear(); // Clear any existing items
                getMenuInflater().inflate(R.menu.menu_toolbar, toolbar.getMenu()); // Add the settings icon
            } else {
                // Hide the settings icon for other pages
                toolbar.getMenu().clear();
            }
        });


//        // Initialize the NavHostFragment and NavController
//        NavHostFragment host = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.NHFMain);
//        NavController navController = host.getNavController();

//        bottomNav=findViewById(R.id.bottom_nav_view);
//        setupBottomNavMenu(navController);
//
//        // Set up the NavController listener to change the Toolbar title
//        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
//            // Handle toolbar visibility
//            if (destination.getId() == R.id.first_page) {
//                toolbar.setVisibility(View.GONE); // Hide the Toolbar
//            } else {
//                toolbar.setVisibility(View.VISIBLE); // Show the Toolbar for other pages
//            }
//
//            if (destination.getLabel() != null) {
//                setTitle(destination.getLabel());  // Set the Toolbar title to the fragment label
//            }
//            if(destination.getId()==R.id.first_page){
//                toolbar.setNavigationIcon(null);
//            }
//            if(destination.getId()==R.id.DestHome){
//                toolbar.setNavigationIcon(R.drawable.ic_home);
//            }
//            if(destination.getId()==R.id.DestSearch){
//                toolbar.setNavigationIcon(R.drawable.ic_search);
//            }
//            if(destination.getId()==R.id.DestResources){
//                toolbar.setNavigationIcon(R.drawable.ic_resource);
//            }
//            if(destination.getId()==R.id.DestForum){
//                toolbar.setNavigationIcon(R.drawable.ic_forum);
//            }
//            if(destination.getId()==R.id.DestProfile){
//                toolbar.setNavigationIcon(R.drawable.ic_profile);
//            }
//            if(destination.getId()!=R.id.first_page&&destination.getId()!=R.id.DestHome&&destination.getId()!=R.id.DestSearch&&destination.getId()!=R.id.DestResources&&destination.getId()!=R.id.DestForum&&destination.getId()!=R.id.DestProfile){
//                toolbar.setNavigationIcon(R.drawable.ic_up_icon);
//            }
//            if (destination.getId() == R.id.first_page || destination.getId() == R.id.signUp|| destination.getId() == R.id.signUp|| destination.getId() == R.id.signUpEmail|| destination.getId() == R.id.login_page2|| destination.getId() == R.id.resetPassword|| destination.getId() == R.id.email_verification|| destination.getId() == R.id.forgot_password2) {
//                bottomNav.setVisibility(View.GONE); // Hide bottom navigation
//            } else {
//                bottomNav.setVisibility(View.VISIBLE); // Show bottom navigation
//            }
//            if (destination.getId() == R.id.DestProfile) {
//                // Show the settings icon for the Profile page
//                toolbar.getMenu().clear(); // Clear any existing items
//                getMenuInflater().inflate(R.menu.menu_toolbar, toolbar.getMenu()); // Add the settings icon
//            } else {
//                // Hide the settings icon for other pages
//                toolbar.getMenu().clear();
//            }
//        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        if(item.getItemId()==R.id.action_settings){
            NavController navController = NavHostFragment.findNavController(getSupportFragmentManager().findFragmentById(R.id.NHFMain));
            navController.navigate(R.id.action_DestProfile_to_setting); // Replace with the appropriate action ID
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = NavHostFragment.findNavController(
                getSupportFragmentManager().findFragmentById(R.id.NHFMain)
        );

        // Otherwise, let the NavController handle default behavior
        return navController.navigateUp() || super.onSupportNavigateUp();
    }

    private void setupBottomNavMenu(NavController navController) {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav_view);
        NavigationUI.setupWithNavController(bottomNav, navController);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Career Tips Notifications";
            String description = "Channel for daily career tips notifications";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void scheduleDailyNotification() {
        PeriodicWorkRequest notificationWork =
                new PeriodicWorkRequest.Builder(NotificationWorker.class, 1, TimeUnit.DAYS)
                        .build();
        WorkManager.getInstance(this).enqueue(notificationWork);
    }

    private void scheduleNotificationEvery10Seconds() {
        // Create a one-time work request
        WorkRequest notificationWork = new OneTimeWorkRequest.Builder(NotificationWorker.class)
                .setInitialDelay(10, TimeUnit.SECONDS) // Initial delay of 10 seconds
                .build();

        // Enqueue the work request
        WorkManager.getInstance(this).enqueue(notificationWork);

        // Observe the work status and reschedule when the work is finished
        WorkManager.getInstance(this).getWorkInfoByIdLiveData(notificationWork.getId())
                .observe(this, workInfo -> {
                    if (workInfo != null && workInfo.getState().isFinished()) {
                        // Reschedule the work after 10 seconds
                        scheduleNotificationEvery10Seconds();
                    }
                });
    }


    //
}
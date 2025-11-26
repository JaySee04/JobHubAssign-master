package com.example.jobhub_assign;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class Profile extends Fragment {

    // Firebase instance variables
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextView userNameTextView, userGenderTextView, userDOBTextView, userAddressTextView, userBioTextView, userJobPositionTextView;

    // TextView for displaying resume file name
    private TextView pdfTitleTextView;

    public Profile() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        userNameTextView = view.findViewById(R.id.name_profile);
        userGenderTextView = view.findViewById(R.id.profile_TVGender);
        userDOBTextView = view.findViewById(R.id.profile_TVDOB);
        userAddressTextView = view.findViewById(R.id.profile_TVAddress);
        userBioTextView = view.findViewById(R.id.profile_TVBio);
        userJobPositionTextView = view.findViewById(R.id.Job_position);
        ImageView btnEditProfile = view.findViewById(R.id.BtnEditProfile);
        ImageView profileImage = view.findViewById(R.id.profile_image);
        pdfTitleTextView = view.findViewById(R.id.pdf_title); // TextView to display resume filename

        // Edit profile button listener
        btnEditProfile.setOnClickListener(v -> Navigation.findNavController(view).navigate(R.id.action_DestProfile_to_edit_Profile));

        // Check if user is authenticated before displaying profile
        if (mAuth.getCurrentUser() != null) {
            displayUserProfile(view, profileImage);
        } else {
            // Handle the case where the user is not authenticated
            Toast.makeText(getContext(), "User not authenticated.", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayUserProfile(View view, ImageView profileImage) {
        String userId = mAuth.getCurrentUser().getUid();
        if (userId != null) {
            db.collection("users").document(userId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("userName");
                            String gender = documentSnapshot.getString("gender");
                            String dob = documentSnapshot.getString("dob");
                            String address = documentSnapshot.getString("address");
                            String bio = documentSnapshot.getString("bio");
                            String jobPosition = documentSnapshot.getString("jobPosition");
                            String profileImageUrl = documentSnapshot.getString("profileImageUrl");
                            String resumeLink = documentSnapshot.getString("resume");

                            // Set text fields for profile info
                            userNameTextView.setText(name != null ? name : "Not defined");
                            userGenderTextView.setText(gender != null ? gender : "Not defined");
                            userDOBTextView.setText(dob != null ? dob : "Not defined");
                            userAddressTextView.setText(address != null ? address : "Not defined");
                            userBioTextView.setText(bio != null ? bio : "Hi, I am " + (name != null ? name : "Not defined"));
                            userJobPositionTextView.setText(jobPosition != null ? jobPosition : "Not defined");

                            // Set the profile image
                            if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                                Glide.with(getContext())
                                        .load(profileImageUrl)
                                        .placeholder(R.drawable.ic_profile) // Placeholder image
                                        .into(profileImage);
                            }

                            // Handle the resume preview link
                            if (resumeLink != null && !resumeLink.isEmpty()) {
                                // Extract the filename from the URL (this assumes the resume link has a filename at the end of the URL)
                                String fileName = extractFileNameFromUrl(resumeLink);

                                // Set the pdf_title TextView to show the extracted filename
                                pdfTitleTextView.setVisibility(View.VISIBLE);
                                pdfTitleTextView.setText(name+" resume.pdf");

                                // Set the onClickListener to open the resume PDF in a browser
                                pdfTitleTextView.setOnClickListener(v -> openResumeInBrowser(resumeLink));
                            } else {
                                pdfTitleTextView.setVisibility(View.GONE); // Hide if no resume link
                            }
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Handle error
                        Toast.makeText(getContext(), "Error loading profile", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    // Helper function to extract filename from URL
    private String extractFileNameFromUrl(String url) {
        // This assumes the file name is the last part of the URL after the last "/"
        Uri uri = Uri.parse(url);
        String lastPathSegment = uri.getLastPathSegment(); // Get the last path segment, which is the filename
        return lastPathSegment != null ? lastPathSegment : "Resume not found";
    }

    // Open the resume in the browser
    private void openResumeInBrowser(String resumeLink) {
        Uri uri = Uri.parse(resumeLink);
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        startActivity(intent);
    }
}

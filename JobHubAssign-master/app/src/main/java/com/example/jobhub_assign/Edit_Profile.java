package com.example.jobhub_assign;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Edit_Profile extends Fragment {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private ImageView profileImage; // ImageView to display the profile image preview
    private EditText editName, editJobPosition, editImageUrl;
    private TextInputEditText editBio, editDob, editAddress, editResume;
    private RadioGroup genderRadioGroup;
    private RadioButton radioMale, radioFemale;
    private Button btnSave;

    public Edit_Profile() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit__profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        profileImage = view.findViewById(R.id.profileImage); // Correctly reference ImageView
        editName = view.findViewById(R.id.edit_name);
        editJobPosition = view.findViewById(R.id.edit_job_position);
        editImageUrl = view.findViewById(R.id.edit_image_url); // Input for Image URL
        editBio = view.findViewById(R.id.edit_bio);
        editDob = view.findViewById(R.id.edit_dob);
        editAddress = view.findViewById(R.id.edit_address);
        editResume = view.findViewById(R.id.edit_resume);
        genderRadioGroup = view.findViewById(R.id.genderRadioGroup);
        radioMale = view.findViewById(R.id.radioMale);
        radioFemale = view.findViewById(R.id.radioFemale);
        btnSave = view.findViewById(R.id.btn_save);

        // Load current user data
        loadUserData();

        // Image URL listener to update preview when user enters a URL
        editImageUrl.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) { // When focus is lost, update preview
                updateImagePreview();
            }
        });

        // Save button listener to save user data
        btnSave.setOnClickListener(v -> saveUserData());
    }

    private void loadUserData() {
        String userId = mAuth.getCurrentUser().getUid();

        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        editName.setText(documentSnapshot.getString("userName"));
                        editJobPosition.setText(documentSnapshot.getString("jobPosition"));
                        editBio.setText(documentSnapshot.getString("bio"));
                        editDob.setText(documentSnapshot.getString("dob"));
                        editAddress.setText(documentSnapshot.getString("address"));
                        editResume.setText(documentSnapshot.getString("resume"));

                        String gender = documentSnapshot.getString("gender");
                        if ("Male".equalsIgnoreCase(gender)) {
                            radioMale.setChecked(true);
                        } else if ("Female".equalsIgnoreCase(gender)) {
                            radioFemale.setChecked(true);
                        }

                        String profileImageUrl = documentSnapshot.getString("profileImageUrl");
                        editImageUrl.setText(profileImageUrl); // Populate the image URL input
                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                            Glide.with(this).load(profileImageUrl).into(profileImage); // Load image into ImageView
                        }
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to load user data: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void updateImagePreview() {
        String profileImageUrl = editImageUrl.getText().toString().trim();
        if (!profileImageUrl.isEmpty()) {
            Glide.with(this)
                    .load(profileImageUrl)
                    .placeholder(R.drawable.career_tips_image) // Optional: Placeholder image
                    .error(R.drawable.cs_image) // Optional: Error image if URL is invalid
                    .into(profileImage); // Load image into ImageView
        }
    }

    private void saveUserData() {
        String userId = mAuth.getCurrentUser().getUid();

        Map<String, Object> updatedData = new HashMap<>();

        // Collect user input data
        if (!editName.getText().toString().trim().isEmpty()) {
            updatedData.put("userName", editName.getText().toString().trim());
        }
        if (!editJobPosition.getText().toString().trim().isEmpty()) {
            updatedData.put("jobPosition", editJobPosition.getText().toString().trim());
        }
        if (!editBio.getText().toString().trim().isEmpty()) {
            updatedData.put("bio", editBio.getText().toString().trim());
        }
        if (!editDob.getText().toString().trim().isEmpty()) {
            updatedData.put("dob", editDob.getText().toString().trim());
        }
        if (!editAddress.getText().toString().trim().isEmpty()) {
            updatedData.put("address", editAddress.getText().toString().trim());
        }
        if (!editResume.getText().toString().trim().isEmpty()) {
            updatedData.put("resume", editResume.getText().toString().trim());
        }

        // Gender selection
        String gender = genderRadioGroup.getCheckedRadioButtonId() == R.id.radioMale ? "Male" : "Female";
        updatedData.put("gender", gender);

        // Profile Image URL update
        String profileImageUrl = editImageUrl.getText().toString().trim();
        if (!profileImageUrl.isEmpty()) {
            updatedData.put("profileImageUrl", profileImageUrl); // Save image URL to the database
        }

        // Update the Firestore document
        db.collection("users").document(userId).update(updatedData)
                .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to update profile: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}

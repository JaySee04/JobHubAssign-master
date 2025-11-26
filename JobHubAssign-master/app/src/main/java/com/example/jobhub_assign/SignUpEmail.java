package com.example.jobhub_assign;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link SignUpEmail#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SignUpEmail extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userName;
    private String dob;
    private String address;
    private String gender;
    private String email;
    private String password;

    public static UserInfo userInfo;

    public SignUpEmail() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment SignUpEmail.
     */
    // TODO: Rename and change types and number of parameters
    public static SignUpEmail newInstance(String param1, String param2) {
        SignUpEmail fragment = new SignUpEmail();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Initialize FirebaseAuth instance
        mAuth = FirebaseAuth.getInstance();

        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_sign_up_email, container, false);

        EditText ETEmail = view.findViewById(R.id.ETEmail);
        EditText ETPassword = view.findViewById(R.id.ETNewPassword);
        Button BtnSignUp_email = view.findViewById(R.id.BtnLoginPage);

        db = FirebaseFirestore.getInstance();

        // Retrieve data from the bundle
        Bundle bundle = getArguments();
        if (bundle != null) {
            userName = bundle.getString("userName");
            dob = bundle.getString("dob");
            address = bundle.getString("address");
            gender = bundle.getString("gender");

            BtnSignUp_email.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    email = ETEmail.getText().toString().trim();
                    password = ETPassword.getText().toString().trim();

                    if (email.isEmpty() || password.isEmpty()) {
                        Toast.makeText(getContext(), "Email and Password cannot be empty!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Register the user with Firebase Authentication
                    mAuth.createUserWithEmailAndPassword(email, password)
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    // Send email verification
                                    mAuth.getCurrentUser().sendEmailVerification()
                                            .addOnCompleteListener(verificationTask -> {
                                                if (verificationTask.isSuccessful()) {
                                                    Toast.makeText(getContext(), "Verification email sent! Please verify your email.", Toast.LENGTH_LONG).show();

                                                    // Notify user to verify and add a listener for button or manual refresh
                                                    BtnSignUp_email.setText("Check Verification");

                                                    BtnSignUp_email.setOnClickListener(view -> {
                                                        // Reload user data
                                                        mAuth.getCurrentUser().reload()
                                                                .addOnCompleteListener(reloadTask -> {
                                                                    if (mAuth.getCurrentUser().isEmailVerified()) {
                                                                        // Save additional user data to Firestore
                                                                        String userId = mAuth.getCurrentUser().getUid();
                                                                        Map<String, Object> userData = new HashMap<>();
                                                                        userData.put("userName", userName);
                                                                        userData.put("dob", dob);
                                                                        userData.put("address", address);
                                                                        userData.put("gender", gender);
                                                                        userData.put("email", email);
                                                                        userData.put("password", password);
                                                                        userData.put("bookmarkedJobs", new ArrayList<>());
                                                                        userData.put("bookmarkedResources", new ArrayList<>());
                                                                        userData.put("bookmarkedTips",new ArrayList<>());
                                                                        userInfo = new UserInfo(userName, dob, address, gender, email, password);
                                                                        db.collection("users").document(userId).set(userData)
                                                                                .addOnSuccessListener(documentReference -> {
                                                                                    Toast.makeText(getContext(), "Sign up successful!", Toast.LENGTH_SHORT).show();
                                                                                    Navigation.findNavController(v).navigate(R.id.action_signUpEmail_to_login_page2);
                                                                                })
                                                                                .addOnFailureListener(e -> {
                                                                                    Toast.makeText(getContext(), "Failed to save user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                                                });
                                                                         //Save additional user data to Firestore
                                                                        //storeUserData(v);
                                                                    } else {
                                                                        Toast.makeText(getContext(), "Email not verified yet. Please check your email.", Toast.LENGTH_SHORT).show();
                                                                    }
                                                                });
                                                    });
                                                } else {
                                                    Toast.makeText(getContext(), "Failed to send verification email: " + verificationTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                } else {
                                    Toast.makeText(getContext(), "Sign up failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                }
            });
        }
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

//    public void storeUserData(View v){
//        // Firebase Firestore and Authentication instances
//        db = FirebaseFirestore.getInstance();
//        mAuth = FirebaseAuth.getInstance();
//
//        String userId = mAuth.getCurrentUser().getUid();
//        Map<String, Object> userData = new HashMap<>();
//        userData.put("userName", userName);
//        userData.put("dob", dob);
//        userData.put("address", address);
//        userData.put("gender", gender);
//        userData.put("email", email);
//        userData.put("password", password);
//        userInfo = new UserInfo(userName, dob, address, gender, email, password);
//
//// Check the current count of users to generate the custom ID
//        db.collection("users").get()
//                .addOnCompleteListener(task -> {
//                    if (task.isSuccessful()) {
//                        int userCount = task.getResult().size(); // Count existing users
//                        String customUserId = "user" + (userCount + 1); // Assign next custom ID (e.g., user1, user2)
//
//                        // Save the data with the custom ID
//                        db.collection("users").document(customUserId).set(userData)
//                                .addOnSuccessListener(documentReference -> {
//                                    Toast.makeText(getContext(), "Sign up successful!", Toast.LENGTH_SHORT).show();
//                                    Navigation.findNavController(v).navigate(R.id.action_signUpEmail_to_login_page2);
//                                })
//                                .addOnFailureListener(e -> {
//                                    Toast.makeText(getContext(), "Failed to save user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                                });
//                    } else {
//                        Toast.makeText(getContext(), "Failed to fetch user count: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }
}
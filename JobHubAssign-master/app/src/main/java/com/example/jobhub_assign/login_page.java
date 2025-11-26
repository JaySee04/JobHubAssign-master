package com.example.jobhub_assign;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link login_page#newInstance} factory method to
 * create an instance of this fragment.
 */
public class login_page extends Fragment {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    public login_page() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2    .
     * @return A new instance of fragment login_page.
     */
    // TODO: Rename and change types and number of parameters
    public static login_page newInstance(String param1, String param2) {
        login_page fragment = new login_page();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_login_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        NavController navController = Navigation.findNavController(view);

        EditText ETEmail = view.findViewById(R.id.ETEmail);
        EditText ETPassword = view.findViewById(R.id.ETNewPassword);
        Button BtnLogin = view.findViewById(R.id.BtnLoginPage);

        BtnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String email = ETEmail.getText().toString();
                String password = ETPassword.getText().toString();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(getContext(), "Email and Password cannot be empty!", Toast.LENGTH_SHORT).show();
                    return;
                } else if (!email.contains("@")) {
                    Toast.makeText(getContext(), "Invalid Email!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Authenticate the user with Firebase Auth
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                // Login successful
                                Toast.makeText(getContext(), "Login successful!", Toast.LENGTH_SHORT).show();
                                // Update Firestore with the new password
                                updateFirestorePassword(password, navController);
                                NotificationWorker.sendNotification(getContext());
//                                navController.navigate(R.id.action_login_page2_to_DestHome);
                            } else {
                                // Login failed
                                Toast.makeText(getContext(), "Authentication failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                Log.e("AuthError", task.getException().getMessage(), task.getException());
                            }
                        });

            }
        });

        TextView forgot_password = view.findViewById(R.id.forgot_password);
        forgot_password.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(view).navigate(R.id.action_login_page2_to_forgot_password2);
            }
        });
    }

    private void updateFirestorePassword(String password, NavController navController) {
        String userId = mAuth.getCurrentUser().getUid(); // Get the currently logged-in user's ID

        // Update the Firestore document
        db.collection("users").document(userId)
                .update("password", password) // Ensure this matches your Firestore schema
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Password updated successfully!", Toast.LENGTH_SHORT).show();

                    // Navigate to Home/Dashboard
                    navController.navigate(R.id.action_login_page2_to_DestHome);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to update password in Firestore: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("FirestoreError", e.getMessage(), e);
                });
    }

    private void clearBackStack(NavController navController) {
        navController.popBackStack(R.id.DestHome, false);
    }

}

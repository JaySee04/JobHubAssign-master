package com.example.jobhub_assign;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ResetPassword#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ResetPassword extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private FirebaseFirestore db;

    public ResetPassword() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment ResetPassword.
     */
    // TODO: Rename and change types and number of parameters
    public static ResetPassword newInstance(String param1, String param2) {
        ResetPassword fragment = new ResetPassword();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_reset_password, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        EditText ETNewPassword = view.findViewById(R.id.ETNewPassword);
        EditText ETConfirmPW = view.findViewById(R.id.ETConfirmPassword);
        Button BtnSave = view.findViewById(R.id.BtnSave);

        String email = getArguments().getString("email");
        BtnSave.setOnClickListener(v -> {
            String newPassword = ETNewPassword.getText().toString();
            String confirmPassword = ETConfirmPW.getText().toString();

            if (newPassword.isEmpty()) {
                Toast.makeText(getContext(), "Please enter a new password", Toast.LENGTH_SHORT).show();
                return;
            } else if(confirmPassword.isEmpty()) {
                Toast.makeText(getContext(), "Please enter the confirmation password", Toast.LENGTH_SHORT).show();
                return;
            } else if(!(confirmPassword.equals(newPassword))){
                Toast.makeText(getContext(), "Confirmation password should be the same as new password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update Firestore with the new password
            db.collection("users")
                    .whereEqualTo("email", email)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0);
                            String documentId = document.getId();

                            // Update the password in Firestore
                            db.collection("users").document(documentId)
                                    .update("password", newPassword)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(getContext(), "Password updated successfully!", Toast.LENGTH_SHORT).show();
                                        Navigation.findNavController(view).navigate(R.id.action_resetPassword_to_login_page2);
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(getContext(), "Failed to update password: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        } else {
                            Toast.makeText(getContext(), "No user found with this email!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }
}
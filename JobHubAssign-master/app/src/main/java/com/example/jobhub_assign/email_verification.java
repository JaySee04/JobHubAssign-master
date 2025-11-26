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

import com.google.firebase.firestore.FirebaseFirestore;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link email_verification#newInstance} factory method to
 * create an instance of this fragment.
 */
public class email_verification extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private FirebaseFirestore db;

    public email_verification() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment email_verification.
     */
    // TODO: Rename and change types and number of parameters
    public static email_verification newInstance(String param1, String param2) {
        email_verification fragment = new email_verification();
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
        View view =  inflater.inflate(R.layout.fragment_email_verification, container, false);

        db = FirebaseFirestore.getInstance();
        EditText ETCode1 = view.findViewById(R.id.code1);
        EditText ETCode2 = view.findViewById(R.id.code2);
        EditText ETCode3 = view.findViewById(R.id.code3);
        EditText ETCode4 = view.findViewById(R.id.code4);
        Button BtnVerify = view.findViewById(R.id.BtnVerify);

        String email = getArguments().getString("email");

        BtnVerify.setOnClickListener(v -> {
            String code = ETCode1.getText().toString() + ETCode2.getText().toString() +
                    ETCode3.getText().toString() + ETCode4.getText().toString();

            if (code.isEmpty() || code.length() < 4) {
                Toast.makeText(getContext(), "Please enter a valid 4-digit code", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate the code stored in Firestore
            db.collection("users")
                    .whereEqualTo("email", email)
                    .whereEqualTo("verificationCode", code)  // Assuming Firestore stores the code for validation
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            Toast.makeText(getContext(), "Code verified successfully", Toast.LENGTH_SHORT).show();
                            Bundle bundle = new Bundle();
                            bundle.putString("email", email);
                            Navigation.findNavController(view).navigate(R.id.action_email_verification_to_resetPassword, bundle);
                        } else {
                            Toast.makeText(getContext(), "Invalid verification code. Please try again", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Error verifying code: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
}
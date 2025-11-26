package com.example.jobhub_assign;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HelpDesk extends Fragment {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private EditText editTextTextMultiLine2;
    private RadioGroup radioGroup;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_help_desk, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        editTextTextMultiLine2 = view.findViewById(R.id.editTextTextMultiLine2);
        radioGroup = view.findViewById(R.id.radioGroup);
        Button buttonSubmit = view.findViewById(R.id.button4);

        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitHelpDeskForm(view);
            }
        });
    }

    private void submitHelpDeskForm(View view) {
        String userText = editTextTextMultiLine2.getText().toString();
        int selectedRadioButtonId = radioGroup.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = view.findViewById(selectedRadioButtonId);
        String category = selectedRadioButton != null ? selectedRadioButton.getText().toString() : "";

        if (userText.isEmpty() || category.isEmpty()) {
            Toast.makeText(getActivity(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId;
        if (mAuth.getCurrentUser() != null) {
            userId = mAuth.getCurrentUser().getUid();
        } else {
            Toast.makeText(getContext(), "Please log in to submit a help desk request!", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String username = documentSnapshot.getString("userName");
                        Map<String, Object> helpDeskData = new HashMap<>();
                        helpDeskData.put("userText", userText);
                        helpDeskData.put("category", category);
                        helpDeskData.put("userId", userId);
                        helpDeskData.put("userName", username);
                        helpDeskData.put("submissionDate", FieldValue.serverTimestamp());

                        Log.d("Firestore", "Help Desk data: " + helpDeskData.toString());

                        CollectionReference helpDeskRef = db.collection("help_desk_requests");
                        String requestId = helpDeskRef.document().getId();
                        helpDeskRef.document(requestId).set(helpDeskData)
                                .addOnSuccessListener(documentReference -> {
                                    Log.d("Firestore", "Help Desk request added with ID: " + requestId);
                                    Toast.makeText(getContext(), "Help Desk request submitted successfully!", Toast.LENGTH_SHORT).show();
                                    Navigation.findNavController(view).navigate(R.id.action_help_desk_to_target_fragment);
                                })
                                .addOnFailureListener(e -> {
                                    Log.w("Firestore", "Error adding Help Desk request", e);
                                    Toast.makeText(getContext(), "Failed to submit Help Desk request: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    Log.w("Firestore", "Error fetching username", e);
                });
    }
}

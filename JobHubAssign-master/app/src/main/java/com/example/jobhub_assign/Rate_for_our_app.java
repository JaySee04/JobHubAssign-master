package com.example.jobhub_assign;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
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

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link Rate_for_our_app#newInstance} factory method to
 * create an instance of this fragment.
 */
public class Rate_for_our_app extends Fragment {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public Rate_for_our_app() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment Rate_for_our_app.
     */
    // TODO: Rename and change types and number of parameters
    public static Rate_for_our_app newInstance(String param1, String param2) {
        Rate_for_our_app fragment = new Rate_for_our_app();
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
        return inflater.inflate(R.layout.fragment_rate_for_our_app, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        EditText ETReviewText = view.findViewById(R.id.editTextTextMultiLine);
        RatingBar ratingBar = view.findViewById(R.id.ratingBar);

        Button BtnSubmitFeedback = view.findViewById(R.id.btn_SubmtiFeedback);
        BtnSubmitFeedback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String reviewText = ETReviewText.getText().toString();
                float rating = ratingBar.getRating();
                System.out.println("chicken");
                if (reviewText.isEmpty()) {
                    Toast.makeText(getActivity(), "Please write a review", Toast.LENGTH_SHORT).show();
                    return;
                }

                String userId;
                if (mAuth.getCurrentUser() != null) {
                    userId = mAuth.getCurrentUser().getUid();
                } else {
                    Toast.makeText(getContext(), "Please log in to submit a review!", Toast.LENGTH_SHORT).show();
                    return;
                }

                Date currentDate = new Date();
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
                String reviewDate = dateFormat.format(currentDate);

                db.collection("users").document(userId).get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists()) {
                                String username = documentSnapshot.getString("userName");
                                Map<String, Object> reviewData = new HashMap<>();
                                reviewData.put("reviewText", reviewText);
                                reviewData.put("rating", rating);
                                reviewData.put("userId", userId);
                                reviewData.put("userName", username);
                                reviewData.put("reviewDate", FieldValue.serverTimestamp());

                                Log.d("Firestore", "Review data: " + reviewData.toString());

                                // Save the review to Firestore
                                FirebaseFirestore db = FirebaseFirestore.getInstance();
                                CollectionReference postsRef = db.collection("user_review");
                                String postId = postsRef.document().getId();
                                postsRef.document(postId).set(reviewData)
                                        .addOnSuccessListener(documentReference -> {
                                            Log.d("Firestore", "Review added with ID: " + postId);
                                            Toast.makeText(getContext(), "Review submitted successfully!", Toast.LENGTH_SHORT).show();
                                    Navigation.findNavController(view).navigate(R.id.action_rate_for_our_app_to_other_review);
                                        })
                                        .addOnFailureListener(e -> {
                                            Log.w("Firestore", "Error adding review", e);
                                            Toast.makeText(getContext(), "Failed to submit review: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        });
                            }
                        })
                        .addOnFailureListener(e -> {
                            Log.w("Firestore", "Error fetching username", e);
                        });
            }
        });

        Button BtnViewOther = view.findViewById(R.id.btn_ViewReviews);
        BtnViewOther.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(view).navigate(R.id.action_rate_for_our_app_to_other_review);
            }
        });

        TextView TVDisplayRating = view.findViewById(R.id.TVDisplayRating);

        // Correct syntax for RatingBar listener
        ratingBar.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                TVDisplayRating.setText("You have rated " + rating);
            }
        });
    }
}

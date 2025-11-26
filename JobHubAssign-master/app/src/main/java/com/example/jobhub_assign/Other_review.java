package com.example.jobhub_assign;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class Other_review extends Fragment {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_other_review, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RecyclerView recyclerView = view.findViewById(R.id.RVReview);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference reviewsRef = db.collection("user_review");
        List<Review> reviewList = new ArrayList<>();
        ReviewAdapter adapter = new ReviewAdapter(reviewList);
        recyclerView.setAdapter(adapter);

        // Get current user ID
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        reviewsRef.orderBy("reviewDate", Query.Direction.DESCENDING).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                reviewList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    String userId = document.getString("userId");
                    String userName = document.getString("userName");
                    double rating = document.getDouble("rating");
                    String reviewText = document.getString("reviewText");
                    Timestamp reviewDate = document.getTimestamp("reviewDate");
                    Review review = new Review(userId, userName, rating, reviewText, reviewDate);
                    reviewList.add(review);
                    System.out.println("Review data: " + review.toString());
                }
                adapter.notifyDataSetChanged();
            } else {
                Log.w("Firestore", "Error getting documents.", task.getException());
                Toast.makeText(getContext(), "Failed to load reviews.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}


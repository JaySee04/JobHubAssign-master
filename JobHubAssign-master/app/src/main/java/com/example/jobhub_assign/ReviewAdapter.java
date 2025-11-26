package com.example.jobhub_assign;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private List<Review> reviewList;

    public ReviewAdapter(List<Review> reviewList) {
        this.reviewList = reviewList;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.individual_other_review_view, parent, false);
        ReviewAdapter.ReviewViewHolder holder = new  ReviewAdapter.ReviewViewHolder(view);
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);
        holder.reviewText.setText(review.getReviewText());
        holder.userName.setText(review.getUserName());
        holder.reviewDate.setText(review.getReviewDate());
        holder.ratingBar.setRating(review.getRating());
        String userId = review.getReviewId();

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Check if the user has already update the profile
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String profileImageUrl = documentSnapshot.getString("profileImageUrl");
                        // Set the profile image
                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                            // Load the profile image using Glide
                            Glide.with(holder.itemView.getContext())
                                    .load(profileImageUrl)
                                    .placeholder(R.drawable.profile) // Placeholder image
                                    //.error(R.drawable.ic_profile)      // Error image
                                    .into(holder.ReviewAvatar);
                        }else{
                            // Set default image if profileImageUrl is empty
                            holder.ReviewAvatar.setImageResource(R.drawable.profile);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // Handle error
                    Toast.makeText(holder.itemView.getContext(), "Error loading profile", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    public static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView reviewText, userName, reviewDate;
        RatingBar ratingBar;
        ImageView ReviewAvatar;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            reviewText = itemView.findViewById(R.id.TVReviewComment);
            userName = itemView.findViewById(R.id.TVReviewName);
            reviewDate = itemView.findViewById(R.id.TVReviewDate);
            ratingBar = itemView.findViewById(R.id.RBReview);
            ReviewAvatar = itemView.findViewById(R.id.IVReviewAvatar);
        }
    }
}

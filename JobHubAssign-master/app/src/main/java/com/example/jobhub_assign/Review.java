package com.example.jobhub_assign;

import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Review {
    private String reviewId;
    private String userName;
    private double rating;
    private String reviewText;
    private Timestamp reviewDate;

    public Review(String reviewId, String userName, double rating, String reviewText, Timestamp reviewDate) {
        this.reviewId = reviewId;
        this.userName = userName;
        this.rating = rating;
        this.reviewText = reviewText;
        this.reviewDate = reviewDate;
    }

    public String getReviewId() {
        return reviewId;
    }

    public String getUserName() {
        return userName;
    }

    public float getRating() {
        return (float) rating;
    }

    public String getReviewText() {
        return reviewText;
    }

    public String getReviewDate() {
        if (reviewDate == null){
            return null;
        }
        Date date = reviewDate.toDate();

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        return sdf.format(date);
    }
}

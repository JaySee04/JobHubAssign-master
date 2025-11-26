package com.example.jobhub_assign;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class OtherReviewFragment extends Fragment {
    private RecyclerView recyclerView;
    private ReviewAdapter adapter;
    private List<Review> reviewList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_other_review, container, false);

        recyclerView = view.findViewById(R.id.RVReview);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize your data list
        reviewList = new ArrayList<>();

        adapter = new ReviewAdapter(reviewList);
        recyclerView.setAdapter(adapter);

        return view;
    }
}

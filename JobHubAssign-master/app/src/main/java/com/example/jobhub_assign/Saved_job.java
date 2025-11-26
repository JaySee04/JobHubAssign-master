package com.example.jobhub_assign;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class Saved_job extends Fragment {

    RecyclerView savedJobsRecyclerView;
    List<Job> savedJobsList;
    JobAdapter jobAdapter;
    FirebaseFirestore db;
    String userId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_saved_job, container, false);

        savedJobsRecyclerView = view.findViewById(R.id.recyclerViewBookmarks);
        savedJobsRecyclerView.setHasFixedSize(true);
        savedJobsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        savedJobsList = new ArrayList<>();

        jobAdapter = new JobAdapter(savedJobsList, job -> {
            if (job != null) {
                Bundle bundle = new Bundle();
                bundle.putString("title", job.getTitle());
                bundle.putString("company", job.getCompany());
                bundle.putString("salary", job.getSalary());
                bundle.putString("type", job.getType());
                bundle.putString("location", job.getLocation());
                bundle.putString("manager", job.getManager());
                bundle.putString("contact", job.getContactNumber());
                bundle.putString("requirements", job.getRequirement());
                //bundle.putInt("logo", job.getImage());
                bundle.putBoolean("bookmark", job.isBookmarked());

                Job_Details jobDetails = new Job_Details();
                jobDetails.setArguments(bundle);

                getParentFragmentManager().beginTransaction()
                        .replace(R.id.NHFMain, jobDetails)
                        .addToBackStack(null)
                        .commit();
            }
        });

        savedJobsRecyclerView.setAdapter(jobAdapter);

        // Load saved jobs
        loadSavedJobs();

        return view;
    }

    private void loadSavedJobs() {
        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> bookmarkedJobIds = (List<String>) documentSnapshot.get("bookmarkedJobs");
                        if (bookmarkedJobIds != null && !bookmarkedJobIds.isEmpty()) {
                            loadSavedJobsFromFirestore();
                        } else {
                            Log.d("Saved_job", "No bookmarked jobs found.");
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e("Saved_job", "Failed to fetch user data", e));
    }

    private void loadSavedJobsFromFirestore() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DocumentReference userDoc = db.collection("users").document(userId);

        userDoc.get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> bookmarkedJobIds = (List<String>) documentSnapshot.get("bookmarkedJobs");
                        if (bookmarkedJobIds != null && !bookmarkedJobIds.isEmpty()) {
                            db.collection("jobs")
                                    .whereIn(FieldPath.documentId(), bookmarkedJobIds)
                                    .get()
                                    .addOnSuccessListener(querySnapshot -> {
                                        savedJobsList.clear();
                                        for (QueryDocumentSnapshot document : querySnapshot) {
                                            Job job = new Job(
                                                    document.getString("Title"),
                                                    document.getString("Company"),
                                                    document.getString("Salary"),
                                                    document.getString("Type"),
                                                    document.getString("Location"),
                                                    document.getString("Manager"),
                                                    document.getString("Contact Number"),
                                                    document.getString("Requirement"),
                                                    document.getString("Job Logo"),
                                                    document.getString("JobApplyURL")
                                            );
                                            job.setBookmarked(true);
                                            savedJobsList.add(job);
                                        }
                                        jobAdapter.notifyDataSetChanged();
                                    })
                                    .addOnFailureListener(e -> Log.e("Firestore", "Failed to fetch saved jobs", e));
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Failed to fetch user document", e));
    }

}

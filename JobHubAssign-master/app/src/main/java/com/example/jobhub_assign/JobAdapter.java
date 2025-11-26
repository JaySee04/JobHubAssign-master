package com.example.jobhub_assign;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {
    FirebaseFirestore db;
    private List<Job> jobList;
    private final OnJobClickListener listener;

    public interface OnJobClickListener{
        void onJobClick(Job job);
    }

    public JobAdapter(List<Job>jobList, OnJobClickListener listener){
        this.jobList=jobList;
        this.listener=listener;
    }
    public void setJobList(List<Job> filteredList) {
        this.jobList=filteredList;
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.each_job, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        Job job = jobList.get(position);
        holder.jobTitle.setText(job.getTitle());
        holder.jobCompany.setText(job.getCompany());
        holder.jobSalary.setText(job.getSalary());
        holder.bookmarkIconJobs.setImageResource(job.isBookmarked() ? R.drawable.ic_bookmarked : R.drawable.ic_bookmark);

        holder.bookmarkIconJobs.setOnClickListener(v -> {
            boolean newState = !job.isBookmarked();
            job.setBookmarked(newState); // Update local state
            notifyItemChanged(position); // Update UI
            // Toggle bookmark in Firestore
            toggleBookmark(job, newState);
        });
        Glide.with(holder.itemView.getContext())
                        .load(job.getLogo()).into(holder.jobLogo);
        holder.jobCard.setOnClickListener(view -> {
            Bundle bundle = new Bundle();
            bundle.putString("title", job.getTitle());
            bundle.putString("company", job.getCompany());
            bundle.putString("salary", job.getSalary());
            bundle.putString("type", job.getType());
            bundle.putString("location", job.getLocation());
            bundle.putString("manager", job.getManager());
            bundle.putString("contact", job.getContactNumber());
            bundle.putString("requirements", job.getRequirement());
            bundle.putString("logo",job.getLogo());
            bundle.putBoolean("bookmark",job.isBookmarked());
            bundle.putString("JobApplyURL", job.getJobApplyURL());
            Navigation.findNavController(view).navigate(R.id.job_Details, bundle);
        });
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    public static class JobViewHolder extends RecyclerView.ViewHolder {
        TextView jobTitle, jobCompany, jobSalary;
        ImageView jobLogo,bookmarkIconJobs;
        CardView jobCard;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            jobTitle = itemView.findViewById(R.id.TVJobTitle);
            jobCompany = itemView.findViewById(R.id.TVCompany);
            jobSalary=itemView.findViewById(R.id.Salary);
            bookmarkIconJobs = itemView.findViewById(R.id.bookmarkIconJobs);
            jobLogo=itemView.findViewById(R.id.IVLogo);
            jobCard = itemView.findViewById(R.id.JobCard);
        }

    }

    private void toggleBookmark(Job job, boolean isBookmarked) {
        db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid(); // Get current user ID
        DocumentReference userDoc = db.collection("users").document(userId);

        db.collection("jobs")
                .whereEqualTo("Title", job.getTitle())
                .whereEqualTo("Company", job.getCompany())
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String jobId = queryDocumentSnapshots.getDocuments().get(0).getId();

                        if (isBookmarked) {
                            userDoc.update("bookmarkedJobs", FieldValue.arrayUnion(jobId))
                                    .addOnSuccessListener(aVoid -> Log.d("Bookmark", "Job bookmarked successfully"))
                                    .addOnFailureListener(e -> Log.e("Bookmark", "Failed to bookmark job", e));
                        } else {
                            userDoc.update("bookmarkedJobs", FieldValue.arrayRemove(jobId))
                                    .addOnSuccessListener(aVoid -> Log.d("Bookmark", "Job unbookmarked successfully"))
                                    .addOnFailureListener(e -> Log.e("Bookmark", "Failed to unbookmark job", e));
                        }
                    } else {
                        Log.e("Firestore", "Job document not found for title: " + job.getTitle());
                    }
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Failed to fetch job document", e));
    }

}

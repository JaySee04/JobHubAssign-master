package com.example.jobhub_assign;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class ResourcesAdapter extends RecyclerView.Adapter<ResourcesAdapter.ResourcesViewHolder> {
    @NonNull
    private List<Resources> resourcesList;
    FirebaseFirestore db;
    // Constructor
    public ResourcesAdapter(List<Resources> resourcesList) {
        this.resourcesList = resourcesList;
    }

    public void setResourcesList(List<Resources>resourcesList) {
        this.resourcesList =resourcesList ;
        notifyDataSetChanged();
    }

    @Override
    public ResourcesAdapter.ResourcesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_resources, parent, false);
        return new ResourcesViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ResourcesAdapter.ResourcesViewHolder holder, int position) {
        // Get the resources at the current position
        Resources resources = resourcesList.get(position);

        // Set the resources title
        holder.title.setText(resources.getTitle());
        holder.job.setText(resources.getJob());

        // Load the YouTube resources in the WebView
        String videoUrl = resources.getURL();
        holder.loadVideo(videoUrl);
        holder.bookmarkResources.setImageResource(resources.isBookmarkedResources() ? R.drawable.ic_bookmarked : R.drawable.ic_bookmark);

        holder.bookmarkResources.setOnClickListener(v -> {
            boolean newState = !resources.isBookmarkedResources();
            resources.setBookmarkedResources(newState); // Update local state
            notifyItemChanged(position); // Update UI

            // Toggle bookmark in Firestore
            toggleBookmark(resources, newState);
            /*job.setBookmarked(!job.isBookmarked());
            notifyItemChanged(position);
            toggleBookmark(job, job.isBookmarked());*/
        });
    }

    @Override
    public int getItemCount() {
        return resourcesList.size();
    }
    public static class ResourcesViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        WebView video;
        TextView job;
        CardView cardView;
        ImageView bookmarkResources;
        public ResourcesViewHolder(View view) {
            super(view);
            cardView=view.findViewById(R.id.ResourcesCard);
            title = view.findViewById(R.id.TVResourcesTitle);
            job = view.findViewById(R.id.TVJob);
            video=view.findViewById(R.id.webViewResources);
            bookmarkResources=view.findViewById(R.id.bookmarkIconResources);
        }
        public void loadVideo(String videoUrl) {
            video.getSettings().setJavaScriptEnabled(true);
            video.getSettings().setMediaPlaybackRequiresUserGesture(false); // Allow autoplay and sound
            video.loadUrl(videoUrl);
        }
    }
    private void toggleBookmark(Resources resources, boolean isBookmarked) {
        db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid(); // Get current user ID
        DocumentReference userDoc = db.collection("users").document(userId);

        db.collection("resources")
                .whereEqualTo("Title", resources.getTitle())
                .whereEqualTo("Job", resources.getJob())
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String resourcesId = queryDocumentSnapshots.getDocuments().get(0).getId();

                        if (isBookmarked) {
                            userDoc.update("bookmarkedResources", FieldValue.arrayUnion(resourcesId))
                                    .addOnSuccessListener(aVoid -> Log.d("Bookmark", "Job bookmarked successfully"))
                                    .addOnFailureListener(e -> Log.e("Bookmark", "Failed to bookmark job", e));
                        } else {
                            userDoc.update("bookmarkedResources", FieldValue.arrayRemove(resourcesId))
                                    .addOnSuccessListener(aVoid -> Log.d("Bookmark", "Job unbookmarked successfully"))
                                    .addOnFailureListener(e -> Log.e("Bookmark", "Failed to unbookmark job", e));
                        }
                    } else {
                        Log.e("Firestore", "Job document not found for title: " + resources.getTitle());
                    }
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Failed to fetch tip document", e));
    }

}

package com.example.jobhub_assign;


import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private List<Video> videoList;
    FirebaseFirestore db;
    // Constructor
    public VideoAdapter(List<Video> videoList) {
        this.videoList = videoList;
    }

    public void setTipsList(List<Video> videoList) {
        this.videoList = videoList;
        notifyDataSetChanged();
    }

    @Override
    public VideoViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflate the item_video layout
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_career_tips_video, parent, false);
        return new VideoViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(VideoViewHolder holder, int position) {
        // Get the video at the current position
        Video video = videoList.get(position);

        // Set the video title
        holder.videoTitle.setText(video.getTitle());

        // Load the YouTube video in the WebView
        String videoUrl = video.getUrl();
        holder.loadVideo(videoUrl);
        holder.bookmarkTips.setImageResource(video.isBookmarkedTips() ? R.drawable.ic_bookmarked : R.drawable.ic_bookmark);

        holder.bookmarkTips.setOnClickListener(v -> {
            boolean newState = !video.isBookmarkedTips();
            video.setBookmarkedTips(newState); // Update local state
            notifyItemChanged(position); // Update UI
            toggleBookmark(video, newState);
        });
    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }

    public static class VideoViewHolder extends RecyclerView.ViewHolder {
        TextView videoTitle;
        WebView webView;
        CardView cardView;
        ImageView bookmarkTips;
        // Constructor
        public VideoViewHolder(View view) {
            super(view);
            cardView=view.findViewById(R.id.TipsCard);
            videoTitle = view.findViewById(R.id.TVTipsTitle);
            webView = view.findViewById(R.id.WebViewTips);
            bookmarkTips=view.findViewById(R.id.bookmarkIconTips);
        }

        // Method to load the YouTube video
        public void loadVideo(String videoUrl) {
            webView.getSettings().setJavaScriptEnabled(true);
            webView.loadUrl(videoUrl);
        }
    }
    private void toggleBookmark(Video video, boolean isBookmarked) {
        db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid(); // Get current user ID
        DocumentReference userDoc = db.collection("users").document(userId);

        db.collection("tips")
                .whereEqualTo("Tips Title", video.getTitle())
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String tipsId = queryDocumentSnapshots.getDocuments().get(0).getId();

                        if (isBookmarked) {
                            userDoc.update("bookmarkedTips", FieldValue.arrayUnion(tipsId))
                                    .addOnSuccessListener(aVoid -> Log.d("Bookmark", "Tips bookmarked successfully"))
                                    .addOnFailureListener(e -> Log.e("Bookmark", "Failed to bookmark tips", e));
                        } else {
                            userDoc.update("bookmarkedTips", FieldValue.arrayRemove(tipsId))
                                    .addOnSuccessListener(aVoid -> Log.d("Bookmark", "Tips unbookmarked successfully"))
                                    .addOnFailureListener(e -> Log.e("Bookmark", "Failed to unbookmark tips", e));
                        }
                    } else {
                        Log.e("Firestore", "Tips document not found for title: " + video.getTitle());
                    }
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Failed to fetch tip document", e));
    }

}

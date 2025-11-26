package com.example.jobhub_assign;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class PostViewAdapter extends RecyclerView.Adapter<PostViewAdapter.PostViewHolder> {

    public interface OnPostClickListener {
        void onPostClick(Post post);
    }

    public interface OnLikeClickListener {
        void onLikeClick(String postId, View view);
    }

    class PostViewHolder extends RecyclerView.ViewHolder{
        TextView TVPostUser, TVPostTitle, TVPostContent, TVPostDate, TVLikeCount;
        ImageView IVLike;
        MaterialButton BtnComment;

        public PostViewHolder(@NonNull View itemView) {
            super(itemView);
            TVPostUser = itemView.findViewById(R.id.TVCommentUser);
            TVPostTitle = itemView.findViewById(R.id.TVPostTitle);
            TVPostContent = itemView.findViewById(R.id.TVPostContent);
            TVPostDate = itemView.findViewById(R.id.TVPostDate);
            TVLikeCount = itemView.findViewById(R.id.TVLikeCount);
            IVLike = itemView.findViewById(R.id.IVLike);
            BtnComment = itemView.findViewById(R.id.BtnComment);
        }
    }

    private Context context;
    private List<Post> postList;
    private OnPostClickListener listener;
    private OnLikeClickListener likeClickListener;

    public PostViewAdapter(List<Post> postList, Context context, OnLikeClickListener likeClickListener) {
        this.postList = postList;
        this.context = context;
        this.likeClickListener = likeClickListener;
    }

    public void setOnPostClickListener(OnPostClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.individual_forum_view, parent, false);
        PostViewHolder holder = new PostViewHolder(view);
        return holder;
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        holder.TVPostUser.setText(postList.get(position).getPostUser());
        holder.TVPostTitle.setText(postList.get(position).getPostTitle());
        holder.TVPostContent.setText(postList.get(position).getPostContent());
        holder.TVPostDate.setText(postList.get(position).getFormattedDate());
        holder.TVLikeCount.setText(String.valueOf(postList.get(position).getLikes()));

        // Log to verify that data is bound correctly
        Log.d("PostViewAdapter", "Binding post: " + postList.get(position).getPostTitle());

        // Get current user ID
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Check if the user has already liked the post
        FirebaseFirestore.getInstance()
                .collection("forum")
                .document(postList.get(position).getPostID())
                .collection("reactions")
                .document(currentUserId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        // User has liked the post, update the like icon
                        holder.IVLike.setImageResource(R.drawable.favorite_black);
                    } else {
                        // User has not liked the post, set default like icon
                        holder.IVLike.setImageResource(R.drawable.vector);
                    }
                });

        // Handle "Comment" button click
        holder.BtnComment.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("postId", postList.get(position).getPostID()); // Pass postId to the Comment Fragment
            Log.d("PostViewAdapter", "postId: " + postList.get(position).getPostID());

            // Navigate to CommentFragment
            Navigation.findNavController(v).navigate(R.id.action_DestForum_to_comment, bundle);
        });

        // Handle like button click
        holder.IVLike.setOnClickListener(v -> {
            DocumentReference reactionRef = FirebaseFirestore.getInstance()
                    .collection("forum")
                    .document(postList.get(position).getPostID())
                    .collection("reactions")
                    .document(currentUserId);

            reactionRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult().exists()) {
                    // User has already liked, so remove the like
                    reactionRef.delete()
                            .addOnSuccessListener(aVoid -> {
                                // Update UI
                                holder.IVLike.setImageResource(R.drawable.vector);
                                postList.get(position).setLikes(postList.get(position).getLikes() - 1);
                                holder.TVLikeCount.setText(String.valueOf(postList.get(position).getLikes()));

                                // Decrement the likes count in Firestore
                                FirebaseFirestore.getInstance()
                                        .collection("forum")
                                        .document(postList.get(position).getPostID())
                                        .update("likes", FieldValue.increment(-1));
                            });
                } else {
                    // User has not liked, so add a like
                    reactionRef.set(new Reaction(currentUserId)) // Create a Reaction object if needed
                            .addOnSuccessListener(aVoid -> {
                                // Update UI
                                holder.IVLike.setImageResource(R.drawable.favorite_black);
                                postList.get(position).setLikes(postList.get(position).getLikes() + 1);
                                holder.TVLikeCount.setText(String.valueOf(postList.get(position).getLikes()));

                                // Increment the likes count in Firestore
                                FirebaseFirestore.getInstance()
                                        .collection("forum")
                                        .document(postList.get(position).getPostID())
                                        .update("likes", FieldValue.increment(1));
                            });
                }
            });
        });
    }
}

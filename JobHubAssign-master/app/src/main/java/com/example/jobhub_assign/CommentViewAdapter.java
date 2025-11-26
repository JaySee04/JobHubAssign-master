package com.example.jobhub_assign;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CommentViewAdapter extends RecyclerView.Adapter<CommentViewAdapter.CommentViewHolder>{

    private Context context;
    private List<StoreComment> commentList;
    private CommentViewAdapter.OnCommentClickListener listener;

    public interface OnCommentClickListener {
        void onCommentClick(StoreComment comment);
    }

    public CommentViewAdapter(List<StoreComment> commentList, Context context){
        this.commentList = commentList;
        this.context = context;
    }

    class CommentViewHolder extends RecyclerView.ViewHolder{
        TextView TVCommentUser, TVCommentContent, TVCommentDate;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            TVCommentUser = itemView.findViewById(R.id.TVCommentUser);
            TVCommentContent = itemView.findViewById(R.id.TVCommentContent);
            TVCommentDate = itemView.findViewById(R.id.TVCommentDate);
        }
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.individual_comment_view, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        StoreComment comment = commentList.get(position);
        holder.TVCommentUser.setText(comment.getCommentUser());
        holder.TVCommentContent.setText(comment.getCommentContent());
        holder.TVCommentDate.setText(comment.getCommentDate());
    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }

    // Method to update comments dynamically
    public void updateComments(List<StoreComment> newComments) {
        Log.d("RecyclerView", "Updating RecyclerView with " + newComments.size() + " comments.");
        this.commentList = newComments;
//        commentList.clear();
//        commentList.addAll(newComments);
        notifyDataSetChanged(); // Notify adapter to refresh the RecyclerView
    }
}

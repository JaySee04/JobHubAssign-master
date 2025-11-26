package com.example.jobhub_assign;

import com.google.android.gms.tasks.Tasks;
import com.google.android.gms.tasks.Task;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Post {
    private String PostID;
    private String PostTitle;
    private String PostContent;
    private String PostUser;
    private Date PostDate;
    private int likes;
    private int commentsCount;

    public Post(String PostID, String PostTitle, String PostContent, String PostUser, Date PostDate, int likes, int commentsCount) {
        this.PostID = PostID;
        this.PostTitle = PostTitle;
        this.PostContent = PostContent;
        this.PostUser = PostUser;
        this.PostDate = PostDate;
        this.likes = likes;
        this.commentsCount = commentsCount;
    }

    // Add getter and setter for commentsCount
    public int getCommentsCount() {
        return commentsCount;
    }

    public void setCommentsCount(int commentsCount) {
        this.commentsCount = commentsCount;
    }

    public String getPostID() {
        return PostID;
    }

    public String getPostTitle(){
        return this.PostTitle;
    }

    public String getPostContent() {
        return PostContent;
    }

    public String getPostUser() {
        return PostUser;
    }

    // Add a method to get formatted date string for display
    public String getFormattedDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
        return dateFormat.format(PostDate);
    }

    // Modify getPostDate to return Date object
    public Date getPostDate() {
        return PostDate;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }
}

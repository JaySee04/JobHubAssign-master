package com.example.jobhub_assign;

public class StoreComment {
    private String commentID;
    private String commentContent;
    private String commentUser;
    private String commentDate;

    public StoreComment(String commentID, String commentContent, String commentUser, String commentDate) {
        this.commentID = commentID;
        this.commentContent = commentContent;
        this.commentUser = commentUser;
        this.commentDate = commentDate;
    }

    public String getCommentID() {
        return commentID;
    }

    public String getCommentContent() {
        return commentContent;
    }

    public String getCommentUser() {
        return commentUser;
    }

    public String getCommentDate() {
        return commentDate;
    }
}

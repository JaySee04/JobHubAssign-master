package com.example.jobhub_assign;

public class Reaction {
    private String userId;

    public Reaction() {}

    public Reaction(String userId) {
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}

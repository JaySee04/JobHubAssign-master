package com.example.jobhub_assign;


import java.util.Objects;

public class Video {
    private String title;
    private String url;

    // Constructor
    private boolean isBookmarked;
    public Video(String title, String url) {
        this.title = title;
        this.url = url;
    }

    // Getter methods
    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }
    public void setBookmarkedTips(boolean bookmarked){
        isBookmarked=bookmarked;
    }
    public boolean isBookmarkedTips(){
        return isBookmarked;
    }


}

package com.example.jobhub_assign;

import java.util.Objects;

public class Resources {
    private String title, job, url;
    private boolean isBookmarked;
    public Resources(String title, String job, String url){
        this.title=title;
        this.job=job;
        this.url=url;
        this.isBookmarked=false;
    }
    public String getTitle(){
        return title;
    }
    public String getJob(){
        return job;
    }
    public String getURL(){
        return url;
    }

    public boolean isBookmarkedResources() {
        return isBookmarked;
    }

    public void setBookmarkedResources(boolean isBookmarked){
        this.isBookmarked=isBookmarked;
    }
}

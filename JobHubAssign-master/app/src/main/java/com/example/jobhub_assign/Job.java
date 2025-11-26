package com.example.jobhub_assign;

public class Job {
    private final String title;
    private final String company;
    private final String salary;
    private final String type;
    private final String location;
    private final String manager;
    private final String contactNumber;
    private final String requirement;
    private final String logo;
    private boolean isBookmarked;
    private final String jobApplyURL;

    // Modify the constructor
    public Job(String title, String company, String salary, String type, String location,
               String manager, String contactNumber, String requirement, String logo, String jobApplyURL) {
        this.title = title;
        this.company = company;
        this.salary = salary;
        this.type = type;
        this.location = location;
        this.manager = manager;
        this.contactNumber = contactNumber;
        this.requirement = requirement;
        this.logo = logo;
        this.isBookmarked = false; // Default
        this.jobApplyURL = jobApplyURL;
    }

    // Getter for jobApplyURL
    public String getJobApplyURL() {
        return jobApplyURL;
    }

    // Getters and setters
    public String getTitle() {
        return title;
    }

    public String getCompany() {
        return company;
    }

    public String getSalary() {
        return salary;
    }

    public String getType() {
        return type;
    }

    public String getLocation() {
        return location;
    }

    public String getManager() {
        return manager;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getRequirement() {
        return requirement;
    }

    public String getLogo(){
        return logo;
    }

    public boolean isBookmarked() {
        return isBookmarked;
    }

    public void setBookmarked(boolean bookmarked) {
        isBookmarked = bookmarked;
    }
}

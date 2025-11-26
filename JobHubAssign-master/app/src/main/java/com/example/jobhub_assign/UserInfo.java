package com.example.jobhub_assign;

public class UserInfo {
    private String userName;
    private String dob;
    private String address;
    private String gender;
    private String email;
    private String password;
    private String bio;
    private String profilePic;
    public  UserInfo() {}

    public UserInfo(String userName, String dob, String address, String gender, String email, String password) {
        this.userName = userName;
        this.dob = dob;
        this.address = address;
        this.gender = gender;
        this.email = email;
        this.password = password;
    }

    public void setBio(String bio){
        this.bio = bio;
    }

    public void setProfilePic(String profilePic){
        this.profilePic = profilePic;
    }

    public String getUserName() {
        return this.userName;
    }

    public String getPassword(){
        return this.password;
    }

    public String getEmail(){
        return this.email;
    }

    public String getAddress() {
        return address;
    }

    public String getDob(){
        return this.dob;
    }

    public String getGender() {
        return gender;
    }

    public String getBio(){
        return this.bio;
    }

    public String getProfilePic(){
        return this.profilePic;
    }
}

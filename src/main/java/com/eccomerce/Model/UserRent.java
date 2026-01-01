package com.eccomerce.Model;

public class UserRent {
    private String userName;
    private String userEmail;
    private String userNum;
    private String location;

    public UserRent(String userName,String userEmail,String userNum){
        this.userName=userName;
       this. userEmail=userEmail;
       this.userNum=userNum;
     

    }
    public String getUserName() {
        return userName;
    }
    public void setUserName(String userName) {
        this.userName = userName;
    }
    public String getUserEmail() {
        return userEmail;
    }
    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }
    public String getUserNum() {
        return userNum;
    }
    public void setUserNum(String userNum) {
        this.userNum = userNum;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }
    

}

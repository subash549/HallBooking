package com.hallsymphony.model.user;

public class Customer extends User {
    private String phoneNumber;
    private String address;
    private String registrationDate;

    public Customer(String userId, String fullName, String email, String password,
                    String status, String phoneNumber, String address, String registrationDate) {
        super(userId, fullName, email, password, status);
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.registrationDate = registrationDate;
    }

    @Override
    public String getUserType() {
        return "CUSTOMER";
    }

    // Customer specific methods
    public void register() {
        this.status = "ACTIVE";
    }

    // Getters and Setters
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(String registrationDate) { this.registrationDate = registrationDate; }

    @Override
    public String toString() {
        return super.toString() + ";" + getUserType() + ";" + phoneNumber + ";" + address + ";" + registrationDate;
    }
}
package com.example.appadminapp.models;

import java.io.Serializable;

public class User implements Serializable {
    private long id;
    private String fullName;
    private String username;
    private String email;
    private String phone;
    private String password;
    private String gender; // "Nam", "Nữ", "Khác"
    private String dob; // dd/MM/yyyy
    private String role; // "Quản lý" or "Nhân viên"

    public User() {}

    public User(String fullName, String username, String email, String phone, String password, String gender, String dob, String role) {
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.gender = gender;
        this.dob = dob;
        this.role = role;
    }

    public User(long id, String fullName, String username, String email, String phone, String password, String gender, String dob, String role) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.gender = gender;
        this.dob = dob;
        this.role = role;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isValidForRegistration() {
        return notEmpty(fullName) && notEmpty(username) && notEmpty(password);
    }

    private boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", gender='" + gender + '\'' +
                ", dob='" + dob + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
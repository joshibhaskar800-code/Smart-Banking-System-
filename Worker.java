
import java.sql.Timestamp;

public class Worker {

    private int id;
    private String fullName;
    private String employeeId;
    private String email;
    private String phone;
    private String department;
    private String username;
    private String password;
    private Timestamp createdAt;


    // Empty Constructor

    public Worker() {
    }


    // Full Constructor

    public Worker(
            int id,
            String fullName,
            String employeeId,
            String email,
            String phone,
            String department,
            String username,
            String password,
            Timestamp createdAt) {

        this.id = id;
        this.fullName = fullName;
        this.employeeId = employeeId;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.username = username;
        this.password = password;
        this.createdAt = createdAt;
    }


    // ID

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    // Full Name

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }


    // Employee ID

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }


    // Email

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    // Phone

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }


    // Department

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }


    // Username

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }


    // Password

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    // Created At

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }


    // To String

    @Override
    public String toString() {

        return "Worker{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", employeeId='" + employeeId + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", department='" + department + '\'' +
                ", username='" + username + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}


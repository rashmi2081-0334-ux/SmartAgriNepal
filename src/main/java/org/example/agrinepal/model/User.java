package org.example.agrinepal.model;

public class User {

    private String fullName;
    private String username;
    private String password;
    private String email;
    private String phone;
    private int age;
    private String district;
    private String role;
    private String status;
    private String userId;

    public User() {}

    public User(String fullName, String username, String password,
                String email, String phone, int age, String district,
                String role, String status) {
        this(fullName, username, password, email, phone, age, district, role, status, "");
    }

    public User(String fullName, String username, String password,
                String email, String phone, int age, String district,
                String role, String status, String userId) {
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.email    = email;
        this.phone    = phone;
        this.age      = age;
        this.district = district;
        this.role     = role;
        this.status   = status;
        this.userId   = userId;
    }

    public String getFullName()  { return fullName; }
    public String getUsername()  { return username; }
    public String getPassword()  { return password; }
    public String getEmail()     { return email; }
    public String getPhone()     { return phone; }
    public int    getAge()       { return age; }
    public String getDistrict()  { return district; }
    public String getRole()      { return role; }
    public String getStatus()    { return status; }
    public String getUserId()    { return userId; }

    public void setFullName(String fullName)   { this.fullName = fullName; }
    public void setUsername(String username)   { this.username = username; }
    public void setPassword(String password)   { this.password = password; }
    public void setEmail(String email)         { this.email = email; }
    public void setPhone(String phone)         { this.phone = phone; }
    public void setAge(int age)                { this.age = age; }
    public void setDistrict(String district)   { this.district = district; }
    public void setRole(String role)           { this.role = role; }
    public void setStatus(String status)       { this.status = status; }
    public void setUserId(String userId)       { this.userId = userId; }

    public String toFileString() {
        return fullName + "|" + username + "|" + password + "|" +
                email + "|" + phone + "|" + age + "|" + district + "|" +
                role + "|" + status + "|" + (userId != null ? userId : "");
    }

    public static User fromFileString(String line) {
        String[] parts = line.split("\\|");
        try {
            if (parts.length == 8)
                return new User(parts[0], parts[1], parts[2], parts[3],
                        parts[4], Integer.parseInt(parts[5]),
                        parts[6], parts[7], "approved", "");
            if (parts.length == 9)
                return new User(parts[0], parts[1], parts[2], parts[3],
                        parts[4], Integer.parseInt(parts[5]),
                        parts[6], parts[7], parts[8], "");
            if (parts.length == 10)
                return new User(parts[0], parts[1], parts[2], parts[3],
                        parts[4], Integer.parseInt(parts[5]),
                        parts[6], parts[7], parts[8], parts[9]);
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }
}
package model;

import java.sql.Timestamp;

public class User {

    private int user_id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private String ho_ten;
    private Timestamp created_at;
    private String role; // <-- THÊM MỚI: Thuộc tính lưu vai trò người dùng

    public User() {
    }

    // Constructor cũ (7 tham số) - GIỮ NGUYÊN để các file cũ không bị lỗi khi gọi
    public User(int user_id, String username, String password, String email, String phone, String ho_ten, Timestamp created_at) {
        this.user_id = user_id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.phone = phone;
        this.ho_ten = ho_ten;
        this.created_at = created_at;
    }

    // Constructor mới (8 tham số) - THÊM MỚI để phục vụ luồng đọc dữ liệu từ UserDAO lên
    public User(int user_id, String username, String password, String email, String phone, String ho_ten, Timestamp created_at, String role) {
        this.user_id = user_id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.phone = phone;
        this.ho_ten = ho_ten;
        this.created_at = created_at;
        this.role = role;
    }

    public int getUserId() {
        return user_id;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getHo_ten() {
        return ho_ten;
    }

    public void setHo_ten(String ho_ten) {
        this.ho_ten = ho_ten;
    }

    public Timestamp getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Timestamp created_at) {
        this.created_at = created_at;
    }

    // --- THÊM MỚI: Getter và Setter cho thuộc tính role ---
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
    // -----------------------------------------------------

    @Override
    public String toString() {
        return "User{" +
                "id=" + user_id +
                ", tài khoản='" + username + '\'' +
                ", họ tên='" + ho_ten + '\'' +
                ", email='" + email + '\'' +
                ", vai trò='" + role + '\'' + // Bổ sung in thông tin role nếu cần debug
                '}';
    }
}
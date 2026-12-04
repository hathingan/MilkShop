package vn.edu.hcmuaf.fit.project.model.auth;

import java.io.Serializable;
import java.sql.Timestamp;

public class User implements Serializable {

    private int id;
    private String full_name;
    private String email;
    private String gender;
    private String password_hash;
    private String phone;
    private String address;
    private String role;
    private Timestamp created_at;
    private String google_id;
    private String auth_provider;
    private Timestamp lock_time;
    private int count_failed;
    private int account_locked; // 1:bị khóa, 0 hoặc null là bình thường


    public int getAccount_locked() {
        return account_locked;
    }

    public void setAccount_locked(int  account_locked) {
        this.account_locked = account_locked;
    }

    public int getCount_failed() {
        return count_failed;
    }

    public void setCount_failed(int count_failed) {
        this.count_failed = count_failed;
    }

    public Timestamp getLock_time() {
        return lock_time;
    }

    public void setLock_time(Timestamp lock_time) {
        this.lock_time = lock_time;
    }


    public User() {

    }

    public String getGoogle_id() {
        return google_id;
    }

    public void setGoogle_id(String google_id) {
        this.google_id = google_id;
    }

    public String getAuth_provider() {
        return auth_provider;
    }

    public void setAuth_provider(String auth_provider) {
        this.auth_provider = auth_provider;
    }

    public User(int id, String full_name, String email, String gender, String password_hash,
                String phone, String address, String role, Timestamp created_at, String google_id, String auth_provider) {
        this.id = id;
        this.full_name = full_name;
        this.email = email;
        this.gender = gender;
        this.password_hash = password_hash;
        this.phone = phone;
        this.address = address;
        this.role = role;
        this.created_at = created_at;
        this.google_id = google_id;
        this.auth_provider = auth_provider;
    }

    public User(int id, String full_name, String email, String gender, String password_hash,
                String phone, String address, String role, Timestamp created_at) {
        this.id = id;
        this.full_name = full_name;
        this.email = email;
        this.gender = gender;
        this.password_hash = password_hash;
        this.phone = phone;
        this.address = address;
        this.role = role;
        this.created_at = created_at;
    }

    public void setId(int id) {
        this.id = id;
    }

    public User(int id, String full_name, String email, String gender, String phone,
                String address, String role, Timestamp created_at, int account_locked) {
        this.id = id;
        this.full_name = full_name;
        this.email = email;
        this.gender = gender;
        this.phone = phone;
        this.address = address;
        this.role = role;
        this.created_at = created_at;
        this.account_locked = account_locked;
    }

    public User(String full_name, String email,
                String password_hash){

        this.full_name= full_name;
        this.email = email;
        this.password_hash = password_hash;
    }

    public int getId() {
        return id;
    }

    public String getFull_name() {
        return full_name;
    }

    public String getEmail() {
        return email;
    }

    public String getGender() {
        return gender;
    }

    public String getPassword_hash() {
        return password_hash;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getRole() {
        return role;
    }

    public Timestamp getCreated_at() {
        return created_at;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setPassword_hash(String password_hash) {
        this.password_hash = password_hash;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setCreated_at(Timestamp created_at) {
        this.created_at = created_at;
    }
}

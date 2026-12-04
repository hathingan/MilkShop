package vn.edu.hcmuaf.fit.project.model.order;

import java.io.Serializable;

public class OrderUserInfo implements Serializable {
    private int userId;
    private String fullName;
    private String phone;
    private String address;

    public OrderUserInfo() {}

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}


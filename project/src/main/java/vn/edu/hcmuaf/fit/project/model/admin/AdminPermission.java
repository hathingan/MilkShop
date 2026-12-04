package vn.edu.hcmuaf.fit.project.model.admin;

import java.io.Serializable;
import java.sql.Timestamp;

public class AdminPermission implements Serializable {
    private int id;
    private int userId;
    private String module;
    private int permission; // 0: No access, hoặc theo cấu hình Bitmask của bạn
    private Timestamp updatedAt;

    public AdminPermission() {}

    public AdminPermission(int id, int userId, String module, int permission, Timestamp updatedAt) {
        this.id = id;
        this.userId = userId;
        this.module = module;
        this.permission = permission;
        this.updatedAt = updatedAt;
    }

    // Getter và Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }

    public int getPermission() { return permission; }
    public void setPermission(int permission) { this.permission = permission; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
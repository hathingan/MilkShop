package vn.edu.hcmuaf.fit.project.model.review;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Model đánh giá sản phẩm.
 */
public class Review implements Serializable {
    private int id;
    private int userId;
    private int productId;
    private int rating;
    private String content;
    private Timestamp createdAt;
    /** Tên khách hàng (JOIN từ users). */
    private String nameCus;

    public Review() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getNameCus() { return nameCus; }
    public void setNameCus(String nameCus) { this.nameCus = nameCus; }
}

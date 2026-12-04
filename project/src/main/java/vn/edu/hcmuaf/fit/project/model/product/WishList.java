package vn.edu.hcmuaf.fit.project.model.product;

import java.io.Serializable;

public class WishList implements Serializable {
    private int id;
    private int userId;
    private int productId;
    private String name;
    private String thumbnailUrl;
    private double originalPrice;
    private double currentPrice;
    private String slug;

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public WishList(int userId, int productId, String name, String thumbnailUrl, double originalPrice, double currentPrice, String slug ) {
        this.userId = userId;
        this.productId = productId;
        this.name = name;
        this.thumbnailUrl = thumbnailUrl;
        this.originalPrice = originalPrice;
        this.currentPrice = currentPrice;
        this.slug = slug;
    }
    public WishList(){
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUser_id() {
        return userId;
    }

    public void setUser_id(int user_id) {
        this.userId = user_id;
    }

    public int getProduct_id() {
        return productId;
    }

    public void setProduct_id(int productId) {
        this.productId = productId;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnail_url(String thumbnail_url) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(double originalPrice) {
        this.originalPrice = originalPrice;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }
}

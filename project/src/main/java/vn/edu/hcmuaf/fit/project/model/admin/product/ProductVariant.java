package vn.edu.hcmuaf.fit.project.model.admin.product;

import java.io.Serializable;

public class ProductVariant implements Serializable {
    private int id;
    private Integer productId;
    private Double price;
    private Double originalPrice;
    private Double unitCost;
    private Integer stockQuantity;
    private int minStock;
    private Integer soldCount;
    private String weight;
    private String ageRange;
    private String flavor;
    private String thumbnailUrl;

    public ProductVariant() {
    }

    public ProductVariant(int id, Integer productId, Double price, Double originalPrice,
                          Double unitCost, Integer stockQuantity, int minStock, Integer soldCount,
                          String weight, String ageRange, String flavor, String thumbnailUrl) {
        this.id = id;
        this.productId = productId;
        this.price = price;
        this.originalPrice = originalPrice;
        this.unitCost = unitCost;
        this.stockQuantity = stockQuantity;
        this.minStock = minStock;
        this.soldCount = soldCount;
        this.weight = weight;
        this.ageRange = ageRange;
        this.flavor = flavor;
        this.thumbnailUrl = thumbnailUrl;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(Double originalPrice) {
        this.originalPrice = originalPrice;
    }

    public Double getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(Double unitCost) {
        this.unitCost = unitCost;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public int getMinStock() {
        return minStock;
    }

    public void setMinStock(int minStock) {
        this.minStock = minStock;
    }

    public Integer getSoldCount() {
        return soldCount;
    }

    public void setSoldCount(Integer soldCount) {
        this.soldCount = soldCount;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public String getAgeRange() {
        return ageRange;
    }

    public void setAgeRange(String ageRange) {
        this.ageRange = ageRange;
    }

    public String getFlavor() {
        return flavor;
    }

    public void setFlavor(String flavor) {
        this.flavor = flavor;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
}

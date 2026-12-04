package vn.edu.hcmuaf.fit.project.model.product;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Product implements Serializable {
    private int id;
    /** ID của variant đang hiển thị (variant rẻ nhất theo SELECT_BASE join). Cần khi tạo order item. */
    private int variantId;
    private String name;
    private String slug; 
    private double price;
    private double originalPrice;
    private String img;
    private String brand;
    private String origin;
    private String category;
    private String status;
    private int quantity;
    private int soldCount;
    private java.sql.Timestamp endTime;
    
    // New fields for product details
    private String description;
    
    // Mapped from JSON specifications
    private String age;
    private String weight;
    private String temperature;
    private String pop; // Origin
    private List<String> features = new ArrayList<>();
    private String shelfLife;
    private String flavor;
    private String yield;
    private String targetUser;
    private String categorySlug;
    // Mapped from JSON image_gallery
    private List<String> imageGallery = new ArrayList<>();

    public Product() {
    }
    
    // Constructor matching detail view in JSP
    public Product(int id, String name, double price, double originalPrice, String img, String brand,String origin, String category, int quantity, int soldCount,
                   String description, String age, String weight, String temperature, String pop) {
        this(id, name, price, originalPrice, img, brand,origin, category, quantity, soldCount);
        this.description = description;
        this.age = age;
        this.weight = weight;
        this.temperature = temperature;
        this.pop = pop;
    }

    public Product(int id, String name, double price, String img) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.img = img;
    }

    // Constructor for full details from DB
    public Product(int id, String name, double price, double originalPrice, String img, String brand,String origin, String category, int quantity, int soldCount) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.originalPrice = originalPrice;
        this.img = img;
        this.brand = brand;
        this.origin=origin;
        this.category = category;
        this.quantity = quantity;
        this.soldCount = soldCount;
    }

    public Product(int id, String name, double price, double originalPrice, String img, String brand, String category, int quantity, int soldCount, java.sql.Timestamp endTime) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.originalPrice = originalPrice;
        this.img = img;
        this.brand = brand;
        this.category = category;
        this.quantity = quantity;
        this.soldCount = soldCount;
        this.endTime = endTime;
    }

    // Helper to parse JSON
    public void setSpecificationsFromJson(String json) {
        if (json == null || json.isEmpty()) return;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<Map<String, Object>>(){}.getType();
            Map<String, Object> specs = gson.fromJson(json, type);
            
            // Legacy mappings
            if (specs.containsKey("Tuoi")) this.age = (String) specs.get("Tuoi");
            if (specs.containsKey("XuatXu")) this.pop = (String) specs.get("XuatXu");
            if (specs.containsKey("TrongLuong")) this.weight = String.valueOf(specs.get("TrongLuong"));
            if (specs.containsKey("NhietDo")) this.temperature = String.valueOf(specs.get("NhietDo"));

            // New mappings
            if (specs.containsKey("age_range")) this.age = (String) specs.get("age_range");
            if (specs.containsKey("target_user")) {
                this.targetUser = (String) specs.get("target_user");
                if (this.age == null) this.age = this.targetUser; // Fallback for display
            }
            if (specs.containsKey("manufactured_in")) this.pop = (String) specs.get("manufactured_in");
            if (specs.containsKey("weight")) this.weight = (String) specs.get("weight");
            if (specs.containsKey("brewing_temperature")) this.temperature = (String) specs.get("brewing_temperature");
            if (specs.containsKey("shelf_life_after_opening")) this.shelfLife = (String) specs.get("shelf_life_after_opening");
            if (specs.containsKey("flavor")) this.flavor = (String) specs.get("flavor");
            if (specs.containsKey("yield")) this.yield = (String) specs.get("yield");
            
            if (specs.containsKey("features")) {
                 Object f = specs.get("features");
                 if (f instanceof List) {
                     this.features = (List<String>) f;
                 }
            }
        } catch (Exception e) {
            System.err.println("Error parsing specifications JSON: " + e.getMessage());
        }
    }

    public void setImageGalleryFromJson(String json) {
        if (json == null || json.isEmpty()) return;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<List<String>>(){}.getType();
            this.imageGallery = gson.fromJson(json, type);
        } catch (Exception e) {
             System.err.println("Error parsing image gallery JSON: " + e.getMessage());
        }
    }

    public String getCategorySlug() {
        return categorySlug;
    }

    public void setCategorySlug(String categorySlug) {
        this.categorySlug = categorySlug;
    }

    public List<String> getImageGallery() {
        return imageGallery;
    }

    public void setImageGallery(List<String> imageGallery) {
        this.imageGallery = imageGallery;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public String getTemperature() {
        return temperature;
    }

    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }

    public String getPop() {
        return pop;
    }

    public void setPop(String pop) {
        this.pop = pop;
    }

    public String getFlavor() {
        return flavor;
    }

    public void setFlavor(String flavor) {
        this.flavor = flavor;
    }

    public String getShelfLife() {
        return shelfLife;
    }

    public void setShelfLife(String shelfLife) {
        this.shelfLife = shelfLife;
    }

    public String getYield() {
        return yield;
    }

    public void setYield(String yield) {
        this.yield = yield;
    }

    public String getTargetUser() {
        return targetUser;
    }

    public void setTargetUser(String targetUser) {
        this.targetUser = targetUser;
    }

    public List<String> getFeatures() {
        return features;
    }

    public void setFeatures(List<String> features) {
        this.features = features;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getVariantId() {
        return variantId;
    }

    public void setVariantId(int variantId) {
        this.variantId = variantId;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public java.sql.Timestamp getEndTime() {
        return endTime;
    }

    public void setEndTime(java.sql.Timestamp endTime) {
        this.endTime = endTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(double originalPrice) {
        this.originalPrice = originalPrice;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getSoldCount() {
        return soldCount;
    }

    public void setSoldCount(int soldCount) {
        this.soldCount = soldCount;
    }
    
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }
}


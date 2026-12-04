package vn.edu.hcmuaf.fit.project.model.product;

import java.io.Serializable;

public class Brand implements Serializable {
    private int id;
    private String name;
    private String slug;
    private String logoUrl;
    private String origin;
    private int isActive;


    public Brand() {
    }

    public Brand(int id, String name, String slug, String logo_url, String origin, int isActive) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.logoUrl = logo_url;
        this.origin = origin;
        this.isActive = isActive;
    }
    public Brand(int id, String name, String slug, String logo_url, String origin) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.logoUrl = logo_url;
        this.origin = origin;

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public int getIsActive() {
        return isActive;
    }

    public void setIsActive(int isActive) {
        this.isActive = isActive;
    }
}

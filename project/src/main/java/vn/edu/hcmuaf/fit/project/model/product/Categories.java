package vn.edu.hcmuaf.fit.project.model.product;

import java.io.Serializable;

public class Categories implements Serializable {
    private  int id;
    private  String name;
    private  String slug;
    private  int parentId;
    private  String iconUrl;
    private  int isActive;

    public Categories() {
    }
    public Categories(int id, String name, String slug, int parentId,String iconUrl,int isActive) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.parentId = parentId;
        this.iconUrl = iconUrl;
        this.isActive = isActive;
    }

    public Categories(int id, String name, String slug, int parentId, String iconUrl) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.parentId = parentId;
        this.iconUrl = iconUrl;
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

    public int getParentId() {
        return parentId;
    }

    public void setParentId(int parentId) {
        this.parentId = parentId;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public int getIsActive() {
        return isActive;
    }

    public void setIsActive(int isActive) {
        this.isActive = isActive;
    }
}

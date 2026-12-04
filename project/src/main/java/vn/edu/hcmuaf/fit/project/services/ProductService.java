package vn.edu.hcmuaf.fit.project.services;

import vn.edu.hcmuaf.fit.project.dao.product.BrandDao;
import vn.edu.hcmuaf.fit.project.dao.product.CategoriesDao;
import vn.edu.hcmuaf.fit.project.dao.product.ProductDao;
import vn.edu.hcmuaf.fit.project.model.product.Brand;
import vn.edu.hcmuaf.fit.project.model.product.Categories;
import vn.edu.hcmuaf.fit.project.model.product.Product;

import java.util.List;

public class ProductService {
    private ProductDao productDao;
    private CategoriesDao categoriesDao;
    private BrandDao brandDao;

    public ProductService() {
        this.productDao = new ProductDao();
        this.categoriesDao = new CategoriesDao();
        this.brandDao = new BrandDao();
    }

    public List<Product> getNewProduct() {
        return productDao.getNewProduct();
    }

    public List<Product> getNewProduct(int pageSize, int offset) {
        return productDao.getNewProduct(pageSize, offset);
    }

    public int getNewProductCount() {
        return productDao.getNewProductCount();
    }

    public List<Product> getFlashSaleProduct() {
        return productDao.getFlashSaleProduct();
    }

    public List<Product> getAdultMilkProduct() {
        return productDao.getAdultMilkProduct();
    }

    public List<Product> getAdultMilkProduct(int pageSize, int offset) {
        return productDao.getAdultMilkProduct(pageSize, offset);
    }

    public int getAdultMilkProductCount() {
        return productDao.getAdultMilkProductCount();
    }

    public List<Categories> getCategories() {return categoriesDao.getCategories();}

    public List<Brand> getBrands() {return brandDao.getAllBrands();}
    
    public Product getProductById(int id) {
        return productDao.getProductById(id);
    }

    public Product getProductByVariantId(int variantId) {
        return productDao.getProductByVariantId(variantId);
    }
    
    public List<Product> getRelatedProducts(String categoryName) {
        return productDao.getRelatedProducts(categoryName);
    }

    public List<Product> getAllProducts(String sort) {
        return productDao.getAllProducts(sort);
    }

    public List<Product> getAllProducts(String sort, int pageSize, int offset) {
        return productDao.getAllProducts(sort, pageSize, offset);
    }

    public int getAllProductsCount() {
        return productDao.getAllProductsCount();
    }

    public List<Product> getProductsByCategory(String categorySlug, String sort) {
        return productDao.getProductsByCategory(categorySlug, sort);
    }

    public List<Product> getProductsByCategory(String categorySlug, String sort, int pageSize, int offset) {
        return productDao.getProductsByCategory(categorySlug, sort, pageSize, offset);
    }

    public int getProductsByCategoryCount(String categorySlug) {
        return productDao.getProductsByCategoryCount(categorySlug);
    }

    public List<Product> getProductsByBrand(String brandSlug, String sort) {
        return productDao.getProductsByBrand(brandSlug, sort);
    }

    public List<Product> getProductsByBrand(String brandSlug, String sort, int pageSize, int offset) {
        return productDao.getProductsByBrand(brandSlug, sort, pageSize, offset);
    }

    public int getProductsByBrandCount(String brandSlug) {
        return productDao.getProductsByBrandCount(brandSlug);
    }

    public List<Product> searchProducts(String keyword, String sort) {
        return productDao.searchProducts(keyword, sort);
    }

    public List<Product> searchProducts(String keyword, String sort, int pageSize, int offset) {
        return productDao.searchProducts(keyword, sort, pageSize, offset);
    }

    public int searchProductsCount(String keyword) {
        return productDao.searchProductsCount(keyword);
    }
    
    public Product getProductBySlug(String slug) {
        return productDao.getProductBySlug(slug);
    }

    public List<Product> getProductsForAdminPicker() {
        return productDao.getProductsForAdminPicker();
    }
}

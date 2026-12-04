package vn.edu.hcmuaf.fit.project.dao.product;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.product.Brand;
import vn.edu.hcmuaf.fit.project.model.product.Categories;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BrandDao {

    // Danh sách thuong hieu
    // Lấy danh sách thương hiệu đang hoạt động
    public List<Brand> getAllBrands() {

        List<Brand> brands = new ArrayList<>();

        String sql = "SELECT * FROM brands WHERE is_active = 1";

        try (Connection connection = DBConnect.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                brands.add(new Brand(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("slug"),
                        rs.getString("logo_url"),
                        rs.getString("origin"),
                        rs.getInt("is_active")
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Lỗi khi lấy danh sách thương hiệu đang hoạt động", e
            );
        }

        return brands;
    }

    /** Thêm mới một thương hiệu. Trả về id được tạo ra, hoặc -1 nếu thất bại. */
    public int insertBrand(Brand brand) {
        String sql = "INSERT INTO brands (name, slug, logo_url, origin) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, brand.getName());
            ps.setString(2, brand.getSlug());
            ps.setString(3, brand.getLogoUrl());
            ps.setString(4, brand.getOrigin());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /** Cập nhật thương hiệu theo id. Trả về true nếu thành công. */
    public boolean updateBrand(Brand brand) {
        String sql = "UPDATE brands SET name = ?, slug = ?, logo_url = ?, origin = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, brand.getName());
            ps.setString(2, brand.getSlug());
            ps.setString(3, brand.getLogoUrl());
            ps.setString(4, brand.getOrigin());
            ps.setInt(5, brand.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteBrand(Brand brand) {
        String sql = "UPDATE brands SET is_active=0 WHERE id=?";
        try(Connection connection = DBConnect.getConnection()){
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1,brand.getId());
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;


        }catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        BrandDao brandDao = new BrandDao();
        Brand brandr = new Brand();
        brandr.setId(1);
        brandDao.deleteBrand(brandr);
    }
}


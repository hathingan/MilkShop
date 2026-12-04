package vn.edu.hcmuaf.fit.project.dao.product;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.product.Categories;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriesDao {
    //Lấy các danh mục
    public List<Categories> getCategories() {

        String sql = "SELECT * FROM categories WHERE is_active = 1";

        List<Categories> categories = new ArrayList<>();

        try (Connection connection = DBConnect.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                categories.add(new Categories(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("slug"),
                        rs.getInt("parent_id"),
                        rs.getString("icon_url"),
                        rs.getInt("is_active")
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Lỗi khi lấy danh sách danh mục", e
            );
        }

        return categories;
    }

    //tao 1 danh muc moi

    public int insertCategories(Categories categories) {
        String sql = "INSERT INTO categories (name, slug, parent_id,icon_url) VALUES (?,?,?,?)";
        try(Connection connection = DBConnect.getConnection()){
            PreparedStatement ps = connection.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);
            ps.setString(1,categories.getName());
            ps.setString(2,categories.getSlug());
            if (categories.getParentId() == 0) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, categories.getParentId());
            }
            ps.setString(4,categories.getIconUrl());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try(ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        rs.getInt(1);
                    }
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }

        return 0;
    }

    // chinh sua 1 danh muc
    public boolean updateCategories(Categories categories) {
        String sql = "UPDATE categories SET name = ?, slug = ?, parent_id = ?, icon_url = ? WHERE id = ?";
        try(Connection connection = DBConnect.getConnection()){
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1,categories.getName());
            ps.setString(2,categories.getSlug());
            if (categories.getParentId() == 0) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, categories.getParentId());
            }
            ps.setString(4,categories.getIconUrl());
            ps.setInt(5,categories.getId());

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        }catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }
    public boolean deleteCategories(Categories categories) {
        String sql = "UPDATE categories SET is_active=0 WHERE id=?";
        try(Connection connection = DBConnect.getConnection()){
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1,categories.getId());
            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;


        }catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        CategoriesDao dao = new CategoriesDao();
        Categories categories =new Categories();
        categories.setId(2);

        dao.deleteCategories(categories);


    }
}

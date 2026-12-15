package com.cafe.Repositories;

import com.cafe.Classes.*;
import com.cafe.Database.DatabaseConnection;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;

//import com.cafe.Users.Admin;

public class ProductRepository extends BaseRepository {
//    private ArrayList<Products> products;


    public ProductRepository() throws SQLException {
        super();
    }

    public void addProduct(Products product) {
        String sql = "INSERT INTO products (name, price, description, category, image_path, is_available) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, product.getName());
            ps.setBigDecimal(2, product.getPrice());
            ps.setString(3, product.getDescription());
            ps.setString(4, product.getCategory().name());
            ps.setString(5, product.getImagePath());
            ps.setBoolean(6, product.isAvailable());


            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    product.setProductId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to add product", e);
          }
    }

    public boolean removeProduct(int productId) {
        String sql = "DELETE FROM products WHERE product_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, productId);
            int check = ps.executeUpdate();
            return check > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove product", e);
        }
    }


    public ArrayList<Products> getALLProducts() {
        ArrayList<Products> products = new ArrayList<>();
        String sql = "SELECT * FROM products";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Products product = new Products(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getBigDecimal("price"),
                        rs.getString("description"),
                        foodCategory.valueOf(rs.getString("category")),
                        rs.getString("image_path"),
                        rs.getBoolean("is_available")
                );

                products.add(product);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve products", e);
        }

        return products;
    }

    public Products getProductById(int productId) {
        String sql="SELECT * FROM products WHERE product_id=?";

        try (PreparedStatement ps=connection.prepareStatement(sql)) {
            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery();) {

                if (rs.next()) {
                    Products product = new Products(
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getBigDecimal("price"),
                            rs.getString("description"),
                            foodCategory.valueOf(rs.getString("category")),
                            rs.getString("image_path"),
                            rs.getBoolean("is_available")
                    );
                    return product;

                }

            }
        }catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve products", e);
        }
        return null;
    }

    public Products updateProduct(Products product){
        String sql="UPDATE products SET name=? ,price=?,description=?,category=?,image_path=?,is_available=? WHERE product_id=?";
        int check;
        try(PreparedStatement ps=connection.prepareStatement(sql)) {

            ps.setString(1, product.getName());
            ps.setBigDecimal(2, product.getPrice());
            ps.setString(3, product.getDescription());
            ps.setString(4, product.getCategory().name());
            ps.setString(5, product.getImagePath());
            ps.setBoolean(6, product.isAvailable());
            ps.setInt(7,product.getProductId());

            check= ps.executeUpdate();


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }if (check>0){
            return product;
        }
        return null;
    }

}
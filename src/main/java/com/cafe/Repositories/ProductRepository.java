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
        String Isql = "DELETE FROM product_ingredients WHERE product_id = ?";
        String sql = "DELETE FROM products WHERE product_id = ?";

        int check;
    try {
        connection.setAutoCommit(false);
        try(PreparedStatement Ips=connection.prepareStatement(Isql)) {
            Ips.setInt(1, productId);
          Ips.executeUpdate();

        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, productId);
             check = ps.executeUpdate();

        }
        if (check==0){
            connection.rollback();
            return false;
        }
        connection.commit();
        return true;

     } catch (SQLException e) {

        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            e.addSuppressed(rollbackError);
        }

        throw new RuntimeException("Failed to remove product", e);

    } finally {

        try {
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to reset AutoCommit", e);
        }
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
                loadProductIngredients(product);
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
                    loadProductIngredients(product);
                    return product;

                }

            }
        }catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve products", e);
        }
        return null;
    }

    public Products updateProduct(Products product) {

        String sql = "UPDATE products SET name=?, price=?, description=?, " +
                "category=?, image_path=?, is_available=? WHERE product_id=?";

        String dSql = "DELETE FROM product_ingredients WHERE product_id=?";

        String aSql = "INSERT INTO product_ingredients " +
                "(product_id, ingredient_id, quantity_required) VALUES (?, ?, ?)";

        try {
            // Start Transaction
            connection.setAutoCommit(false);

            //Update product information
            try (PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setString(1, product.getName());
                ps.setBigDecimal(2, product.getPrice());
                ps.setString(3, product.getDescription());
                ps.setString(4, product.getCategory().name());
                ps.setString(5, product.getImagePath());
                ps.setBoolean(6, product.isAvailable());
                ps.setInt(7, product.getProductId());

                int check = ps.executeUpdate();

                if (check == 0) {
                    connection.rollback();
                    return null;
                }
            }

            //Delete old ingredients
            try (PreparedStatement dPs = connection.prepareStatement(dSql)) {

                dPs.setInt(1, product.getProductId());
                dPs.executeUpdate();
            }

            //Insert new ingredients
            try (PreparedStatement aPs = connection.prepareStatement(aSql)) {

                for (ProductIngredients pi : product.getIngredientsAssigned()) {

                    aPs.setInt(1, product.getProductId());
                    aPs.setInt(2, pi.getIngredient().getIngredient_id());
                    aPs.setDouble(3, pi.getSubtractAmount());

                    aPs.executeUpdate();
                }
            }

            //Save all changes
            connection.commit();

            return product;

        } catch (SQLException e) {

            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }

            throw new RuntimeException("Failed to update product", e);

        } finally {

            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                throw new RuntimeException("Failed to reset AutoCommit", e);
            }
        }
    }


    private void loadProductIngredients(Products product) throws SQLException{
        String sql="SELECT * " +
                "FROM product_ingredients " +
                "JOIN ingredients " +
                "ON product_ingredients.ingredient_id = ingredients.ingredient_id "+
                "WHERE product_ingredients.product_id=?";

        try (PreparedStatement ps=connection.prepareStatement(sql)) {
            ps.setInt(1,product.getProductId());
            ResultSet rs=ps.executeQuery();

            while (rs.next()){
                Ingredients ingredient=new Ingredients(
                        rs.getInt("ingredient_id"),
                        rs.getString("name"),
                        rs.getDouble("low_threshold"),
                        rs.getDouble("max_threshold"),
                        rs.getDouble("stock_quantity"),
                        IngredientType.valueOf(rs.getString("type")),
                        IngredientMeasuringUnits.valueOf(rs.getString("unit")),
                        rs.getBoolean("is_available"));

                ProductIngredients productIngredient=new ProductIngredients(ingredient,rs.getDouble("quantity_required"));
                product.assignIngredient(productIngredient);
            }
        }

    }


}
package com.cafe.Repositories;

import com.cafe.Classes.*;
import com.cafe.Controllers.*;
import javafx.collections.ObservableList;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class IngredientRepository extends BaseRepository{
    public IngredientRepository() throws SQLException {
        super();
    }

    public void addIngredient(Ingredients ingredient) {
        String sql = "INSERT INTO ingredients (name, type, unit, stock_quantity, low_threshold, max_threshold) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, ingredient.getName());
            ps.setString(2, ingredient.getType().name());
            ps.setString(3, ingredient.getUnit().name());
            ps.setDouble(4, ingredient.getCurrentWeight());
            ps.setDouble(5, ingredient.getLowThresHold());
            ps.setDouble(6, ingredient.getMaxThresHold());


            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    ingredient.setIngredientId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to add ingredient", e);
        }
    }


    public boolean removeIngredient(int ingredientId) {
        String sql = "DELETE FROM ingredients WHERE ingredient_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, ingredientId);
            int check = ps.executeUpdate();
            return check > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove Ingredient", e);
        }
    }

    public Ingredients updateIngredient(Ingredients ingredient){
        String sql="UPDATE ingredients SET name=? ,type=?,unit=?,stock_quantity=?,low_threshold=?,max_threshold=? ,is_available=? WHERE ingredient_id=?";

        int check;
        try(PreparedStatement ps=connection.prepareStatement(sql)) {

            ps.setString(1, ingredient.getName());
            ps.setString(2, ingredient.getType().name());
            ps.setString(3, ingredient.getUnit().name());
            ps.setDouble(4, ingredient.getCurrentWeight());
            ps.setDouble(5, ingredient.getLowThresHold());
            ps.setDouble(6, ingredient.getMaxThresHold());
            ps.setBoolean(7, ingredient.isAvailable());
            ps.setInt(8, ingredient.getIngredient_id());
            check= ps.executeUpdate();


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }if (check>0){
            return ingredient;
        }
        return null;
    }


    public Ingredients getIngredientById(int ingrediantId) {
        String sql="SELECT * FROM ingredients WHERE ingredient_id=?";

        try (PreparedStatement ps=connection.prepareStatement(sql)) {
            ps.setInt(1, ingrediantId);

            try (ResultSet rs = ps.executeQuery();) {

                if (rs.next()) {
                    Ingredients ingredient = new Ingredients(
                            rs.getInt("ingredient_id"),
                            rs.getString("name"),
                            rs.getDouble("low_threshold"),
                            rs.getDouble("max_threshold"),
                            rs.getDouble("stock_quantity"),
                            IngredientType.valueOf(rs.getString("type")),
                            IngredientMeasuringUnits.valueOf(rs.getString("unit")),
                            rs.getBoolean("is_available")
                    );
                    return ingredient;

                }

            }
        }catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve ingredients", e);
        }
        return null;
    }

    public ArrayList<Ingredients> getAllIngredients() {
        ArrayList<Ingredients> ingredients = new ArrayList<>();
        String sql = "SELECT * FROM ingredients";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Ingredients ingredient = new Ingredients(
                        rs.getInt("ingredient_id"),
                        rs.getString("name"),
                        rs.getDouble("low_threshold"),
                        rs.getDouble("max_threshold"),
                        rs.getDouble("stock_quantity"),
                        IngredientType.valueOf(rs.getString("type")),
                        IngredientMeasuringUnits.valueOf(rs.getString("unit")),
                        rs.getBoolean("is_available")
                );

                ingredients.add(ingredient);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve Ingredient", e);
        }

        return ingredients;
    }
}

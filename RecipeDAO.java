
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecipeDAO {

    // Add a new recipe
    public boolean addRecipe(int ownerId, String title, String category,
            String ingredients, String instructions,
            int cookingTime, String difficulty) {

        String sql = "INSERT INTO recipes "
                + "(owner_id, title, category, ingredients, instructions, "
                + "cooking_time, difficulty, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) return false;

            ps.setInt(1, ownerId);
            ps.setString(2, title);
            ps.setString(3, category);
            ps.setString(4, ingredients);
            ps.setString(5, instructions);
            ps.setInt(6, cookingTime);
            ps.setString(7, difficulty);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding recipe: " + e.getMessage());
            return false;
        }
    }

    // View all approved recipes
    public List<String> getApprovedRecipes() {
        List<String> recipes = new ArrayList<>();

        String sql = "SELECT recipe_id, title, category, ingredients, "
                + "instructions, cooking_time, difficulty "
                + "FROM recipes WHERE status = 'APPROVED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String recipe = "ID: " + rs.getInt("recipe_id")
                        + "\nTitle: " + rs.getString("title")
                        + "\nCategory: " + rs.getString("category")
                        + "\nIngredients: " + rs.getString("ingredients")
                        + "\nInstructions: " + rs.getString("instructions")
                        + "\nCooking Time: " + rs.getInt("cooking_time")
                        + " minutes\nDifficulty: " + rs.getString("difficulty");

                recipes.add(recipe);
            }

        } catch (SQLException e) {
            System.out.println("Error viewing recipes: " + e.getMessage());
        }

        return recipes;
    }

    // Search approved recipes by title or category
    public List<String> searchRecipes(String keyword) {
        List<String> recipes = new ArrayList<>();

        String sql = "SELECT recipe_id, title, category "
                + "FROM recipes WHERE status = 'APPROVED' "
                + "AND (title LIKE ? OR category LIKE ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    recipes.add("ID: " + rs.getInt("recipe_id")
                            + " | Title: " + rs.getString("title")
                            + " | Category: " + rs.getString("category"));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching recipes: " + e.getMessage());
        }

        return recipes;
    }

    // Update a recipe owned by the user; it returns to pending approval
    public boolean updateRecipe(int recipeId, int ownerId, String title,
            String category, String ingredients, String instructions,
            int cookingTime, String difficulty) {

        String sql = "UPDATE recipes SET title=?, category=?, ingredients=?, "
                + "instructions=?, cooking_time=?, difficulty=?, status='PENDING' "
                + "WHERE recipe_id=? AND owner_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, category);
            ps.setString(3, ingredients);
            ps.setString(4, instructions);
            ps.setInt(5, cookingTime);
            ps.setString(6, difficulty);
            ps.setInt(7, recipeId);
            ps.setInt(8, ownerId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating recipe: " + e.getMessage());
            return false;
        }
    }

    // Delete a recipe owned by the user
    public boolean deleteRecipe(int recipeId, int ownerId) {
        String sql = "DELETE FROM recipes WHERE recipe_id=? AND owner_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, recipeId);
            ps.setInt(2, ownerId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting recipe: " + e.getMessage());
            return false;
        }
    }

    // Admin approves or rejects a recipe
    public boolean reviewRecipe(int recipeId, String status) {

        if (!status.equals("APPROVED") && !status.equals("REJECTED")) {
            System.out.println("Invalid status.");
            return false;
        }

        String sql = "UPDATE recipes SET status=? WHERE recipe_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, recipeId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error reviewing recipe: " + e.getMessage());
            return false;
        }
    }
}

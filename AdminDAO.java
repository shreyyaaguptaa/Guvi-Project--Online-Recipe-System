
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    // View recipes waiting for admin approval
    public List<String> getPendingRecipes() {

        List<String> recipes = new ArrayList<>();

        String sql = "SELECT recipe_id, title, category, owner_id "
                + "FROM recipes WHERE status = 'PENDING'";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return recipes;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    recipes.add(
                        "Recipe ID: " + rs.getInt("recipe_id")
                        + " | Title: " + rs.getString("title")
                        + " | Category: " + rs.getString("category")
                        + " | Owner ID: " + rs.getInt("owner_id")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error fetching pending recipes: " + e.getMessage());
        }

        return recipes;
    }

    // Approve a recipe
    public boolean approveRecipe(int recipeId) {
        return updateRecipeStatus(recipeId, "APPROVED");
    }

    // Reject a recipe
    public boolean rejectRecipe(int recipeId) {
        return updateRecipeStatus(recipeId, "REJECTED");
    }

    // Update recipe status
    private boolean updateRecipeStatus(int recipeId, String status) {

        String sql = "UPDATE recipes SET status = ? "
                + "WHERE recipe_id = ? AND status = 'PENDING'";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setInt(2, recipeId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating recipe status: " + e.getMessage());
            return false;
        }
    }

    // View all registered users
    public List<String> getAllUsers() {

        List<String> users = new ArrayList<>();

        String sql = "SELECT user_id, full_name, email, role, active FROM users";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return users;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    users.add(
                        "User ID: " + rs.getInt("user_id")
                        + " | Name: " + rs.getString("full_name")
                        + " | Email: " + rs.getString("email")
                        + " | Role: " + rs.getString("role")
                        + " | Active: " + rs.getBoolean("active")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error fetching users: " + e.getMessage());
        }

        return users;
    }

    // Activate or deactivate a user
    public boolean updateUserStatus(int userId, boolean active) {

        String sql = "UPDATE users SET active = ? WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setBoolean(1, active);
                ps.setInt(2, userId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating user: " + e.getMessage());
            return false;
        }
    }
}

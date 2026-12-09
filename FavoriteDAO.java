
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FavoriteDAO {

    // Add a recipe to user's favorites
    public boolean addFavorite(int userId, int recipeId) {

        String sql = "INSERT IGNORE INTO favorites (user_id, recipe_id) "
                + "VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) return false;

            ps.setInt(1, userId);
            ps.setInt(2, recipeId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding favorite: " + e.getMessage());
            return false;
        }
    }

    // Remove a recipe from user's favorites
    public boolean removeFavorite(int userId, int recipeId) {

        String sql = "DELETE FROM favorites "
                + "WHERE user_id = ? AND recipe_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) return false;

            ps.setInt(1, userId);
            ps.setInt(2, recipeId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error removing favorite: " + e.getMessage());
            return false;
        }
    }

    // View all favorite recipes of a user
    public List<String> getFavorites(int userId) {

        List<String> favorites = new ArrayList<>();

        String sql = "SELECT r.recipe_id, r.title, r.category "
                + "FROM recipes r "
                + "JOIN favorites f ON r.recipe_id = f.recipe_id "
                + "WHERE f.user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) return favorites;

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    favorites.add(
                        "ID: " + rs.getInt("recipe_id")
                        + " | Title: " + rs.getString("title")
                        + " | Category: " + rs.getString("category")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error viewing favorites: " + e.getMessage());
        }

        return favorites;
    }
}

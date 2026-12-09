
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    // Add or update a rating for a recipe
    public boolean addRating(int recipeId, int userId, int rating) {

        if (rating < 1 || rating > 5) {
            System.out.println("Rating must be between 1 and 5.");
            return false;
        }

        String sql = "INSERT INTO ratings (recipe_id, user_id, rating) "
                + "VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE rating = VALUES(rating)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, recipeId);
            ps.setInt(2, userId);
            ps.setInt(3, rating);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding rating: " + e.getMessage());
            return false;
        }
    }

    // Add a comment to a recipe
    public boolean addComment(int recipeId, int userId, String comment) {

        String sql = "INSERT INTO comments "
                + "(recipe_id, user_id, comment_text) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, recipeId);
            ps.setInt(2, userId);
            ps.setString(3, comment);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding comment: " + e.getMessage());
            return false;
        }
    }

    // View all comments for a recipe
    public List<String> getComments(int recipeId) {

        List<String> comments = new ArrayList<>();

        String sql = "SELECT u.full_name, c.comment_text, c.created_at "
                + "FROM comments c "
                + "JOIN users u ON c.user_id = u.user_id "
                + "WHERE c.recipe_id = ? ORDER BY c.created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, recipeId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    comments.add(
                        rs.getString("full_name") + ": "
                        + rs.getString("comment_text")
                        + " (" + rs.getTimestamp("created_at") + ")"
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error viewing comments: " + e.getMessage());
        }

        return comments;
    }

    // Calculate average rating for a recipe
    public double getAverageRating(int recipeId) {

        String sql = "SELECT AVG(rating) AS average_rating "
                + "FROM ratings WHERE recipe_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, recipeId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("average_rating");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error calculating rating: " + e.getMessage());
        }

        return 0.0;
    }
}

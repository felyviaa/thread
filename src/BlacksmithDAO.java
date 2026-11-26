import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BlacksmithDAO {

    public static class MaterialRow {
        public final String name;
        public final int quantity;

        public MaterialRow(String name, int quantity) {
            this.name = name;
            this.quantity = quantity;
        }
    }

    public static class InventoryRow {
        public final String name;
        public final int quantity;

        public InventoryRow(String name, int quantity) {
            this.name = name;
            this.quantity = quantity;
        }
    }

    public void addMaterial(String materialName, int quantity) throws SQLException {
        String sql = "INSERT INTO materials (material_name, quantity) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, materialName);
            ps.setInt(2, quantity);
            ps.executeUpdate();
        }
    }

    public void updateMaterial(int materialId, String materialName, int quantity)
            throws SQLException {
        String sql = "UPDATE materials SET material_name = ?, quantity = ? " +
                     "WHERE material_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, materialName);
            ps.setInt(2, quantity);
            ps.setInt(3, materialId);
            ps.executeUpdate();
        }
    }

    public void deleteMaterial(int materialId) throws SQLException {
        String sql = "DELETE FROM materials WHERE material_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, materialId);
            ps.executeUpdate();
        }
    }

    public List<MaterialRow> getMaterials() throws SQLException {
        String sql = "SELECT material_name, quantity FROM materials ORDER BY material_name";
        List<MaterialRow> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new MaterialRow(rs.getString("material_name"),
                                         rs.getInt("quantity")));
            }
        }
        return rows;
    }

    public List<InventoryRow> getInventory() throws SQLException {
        String sql = "SELECT item_name, quantity FROM player_inventory ORDER BY item_name";
        List<InventoryRow> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new InventoryRow(rs.getString("item_name"),
                                           rs.getInt("quantity")));
            }
        }
        return rows;
    }

    public List<Recipe> getRecipes() throws SQLException {
        String sql = "SELECT recipe_id, item_name, description, output_quantity " +
                     "FROM recipes ORDER BY item_name";
        List<Recipe> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Recipe(
                        rs.getInt("recipe_id"),
                        rs.getString("item_name"),
                        rs.getString("description"),
                        rs.getInt("output_quantity")));
            }
        }
        return rows;
    }

    public List<String> getRecipeRequirements(int recipeId) throws SQLException {
        String sql = "SELECT m.material_name, rm.required_quantity " +
                     "FROM recipe_materials rm " +
                     "JOIN materials m ON m.material_id = rm.material_id " +
                     "WHERE rm.recipe_id = ? ORDER BY m.material_name";
        List<String> requirements = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recipeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    requirements.add(rs.getString("material_name") + " x" +
                                     rs.getInt("required_quantity"));
                }
            }
        }
        return requirements;
    }

    public void forge(int recipeId) throws SQLException {
        String recipeSql = "SELECT item_name, output_quantity FROM recipes WHERE recipe_id = ?";
        String requirementsSql =
                "SELECT material_id, required_quantity FROM recipe_materials WHERE recipe_id = ?";
        String stockSql =
                "SELECT quantity FROM materials WHERE material_id = ? FOR UPDATE";
        String updateStockSql =
                "UPDATE materials SET quantity = quantity - ? WHERE material_id = ? AND quantity >= ?";
        String addItemSql =
                "INSERT INTO player_inventory (item_name, quantity) VALUES (?, ?) " +
                "ON DUPLICATE KEY UPDATE quantity = quantity + VALUES(quantity)";
        String historySql =
                "INSERT INTO crafting_history (item_name, crafted_quantity) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String itemName;
                int outputQuantity;

                try (PreparedStatement ps = conn.prepareStatement(recipeSql)) {
                    ps.setInt(1, recipeId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Resep tidak ditemukan.");
                        }
                        itemName = rs.getString("item_name");
                        outputQuantity = rs.getInt("output_quantity");
                    }
                }

                List<int[]> requirements = new ArrayList<>();
                try (PreparedStatement ps = conn.prepareStatement(requirementsSql)) {
                    ps.setInt(1, recipeId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            requirements.add(new int[] {
                                    rs.getInt("material_id"),
                                    rs.getInt("required_quantity")
                            });
                        }
                    }
                }

                if (requirements.isEmpty()) {
                    throw new SQLException("Resep ini belum memiliki bahan.");
                }

                for (int[] requirement : requirements) {
                    try (PreparedStatement ps = conn.prepareStatement(stockSql)) {
                        ps.setInt(1, requirement[0]);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next() || rs.getInt("quantity") < requirement[1]) {
                                throw new SQLException("Bahan tidak mencukupi. Crafting dibatalkan.");
                            }
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(updateStockSql)) {
                    for (int[] requirement : requirements) {
                        ps.setInt(1, requirement[1]);
                        ps.setInt(2, requirement[0]);
                        ps.setInt(3, requirement[1]);
                        int affected = ps.executeUpdate();
                        if (affected != 1) {
                            throw new SQLException("Stok bahan berubah. Crafting dibatalkan.");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(addItemSql)) {
                    ps.setString(1, itemName);
                    ps.setInt(2, outputQuantity);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(historySql)) {
                    ps.setString(1, itemName);
                    ps.setInt(2, outputQuantity);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                if (ex instanceof SQLException) {
                    throw (SQLException) ex;
                }
                throw new SQLException("Crafting gagal dan transaksi dibatalkan.", ex);
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                    
                }
            }
        }
    }
}

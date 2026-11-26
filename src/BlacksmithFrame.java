import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class BlacksmithFrame extends JFrame {
    private final BlacksmithDAO dao = new BlacksmithDAO();

    private final DefaultTableModel materialModel = new DefaultTableModel(
            new Object[]{"Material", "Stok"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel inventoryModel = new DefaultTableModel(
            new Object[]{"Item", "Jumlah"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    private final JTable materialTable = new JTable(materialModel);
    private final JTable inventoryTable = new JTable(inventoryModel);
    private final JComboBox<Recipe> recipeCombo = new JComboBox<>();
    private final JTextArea recipeDescription = new JTextArea(3, 25);
    private final JLabel statusLabel = new JLabel("Workshop siap.");
    private final JProgressBar progressBar = new JProgressBar();

    private JButton forgeButton;
    private JButton refreshButton;

    public BlacksmithFrame() {
        setTitle("Blacksmith Workshop");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 620);
        setMinimumSize(new Dimension(780, 540));
        setLocationRelativeTo(null);

        buildUI();
        loadInitialData();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBorder(new EmptyBorder(18, 18, 18, 18));
        root.setBackground(new Color(25, 29, 38));
        setContentPane(root);

        JLabel title = new JLabel("BLACKSMITH WORKSHOP");
        title.setForeground(new Color(245, 190, 95));
        title.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel subtitle = new JLabel("Craft materials into items for your adventure");
        subtitle.setForeground(new Color(205, 210, 220));
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 4));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);
        root.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 14, 0));
        center.setOpaque(false);
        center.add(createTablePanel("MATERIAL STORAGE", materialTable));
        center.add(createTablePanel("PLAYER INVENTORY", inventoryTable));
        root.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setOpaque(false);

        JPanel forgePanel = new JPanel(new GridBagLayout());
        forgePanel.setBackground(new Color(39, 45, 57));
        forgePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(83, 91, 107)),
                new EmptyBorder(12, 14, 12, 14)));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 5, 4, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        JLabel forgeTitle = new JLabel("FORGE TABLE");
        forgeTitle.setForeground(new Color(245, 190, 95));
        forgeTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        forgePanel.add(forgeTitle, c);

        c.gridy = 1; c.gridwidth = 1; c.weightx = 0;
        JLabel recipeLabel = new JLabel("Pilih resep:");
        recipeLabel.setForeground(Color.WHITE);
        forgePanel.add(recipeLabel, c);

        c.gridx = 1; c.weightx = 1;
        recipeCombo.setBackground(Color.WHITE);
        forgePanel.add(recipeCombo, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        recipeDescription.setEditable(false);
        recipeDescription.setLineWrap(true);
        recipeDescription.setWrapStyleWord(true);
        recipeDescription.setOpaque(false);
        recipeDescription.setForeground(new Color(220, 224, 232));
        recipeDescription.setFont(new Font("SansSerif", Font.PLAIN, 12));
        forgePanel.add(recipeDescription, c);

        c.gridy = 3; c.gridwidth = 1; c.weightx = 1;
        forgeButton = new JButton("Forge Item");
        forgeButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        forgeButton.setBackground(new Color(190, 116, 45));
        forgeButton.setFocusPainted(false);
        forgePanel.add(forgeButton, c);

        c.gridx = 1;
        refreshButton = new JButton("Refresh Data");
        forgePanel.add(refreshButton, c);

        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        progressBar.setIndeterminate(false);
        progressBar.setVisible(false);
        forgePanel.add(progressBar, c);

        c.gridy = 5;
        statusLabel.setForeground(new Color(245, 205, 130));
        forgePanel.add(statusLabel, c);

        bottom.add(forgePanel, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        recipeCombo.addActionListener(e -> updateRecipeDescription());
        forgeButton.addActionListener(e -> forgeSelectedRecipe());
        refreshButton.addActionListener(e -> refreshData());
    }

    private JPanel createTablePanel(String heading, JTable table) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(39, 45, 57));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(83, 91, 107)),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel label = new JLabel(heading);
        label.setForeground(new Color(245, 190, 95));
        label.setFont(new Font("SansSerif", Font.BOLD, 15));

        table.setRowHeight(27);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        panel.add(label, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadInitialData() {
        setBusy(true, "Menghubungkan ke database...");
        new Thread(() -> {
            try {
                List<Recipe> recipes = dao.getRecipes();
                List<BlacksmithDAO.MaterialRow> materials = dao.getMaterials();
                List<BlacksmithDAO.InventoryRow> inventory = dao.getInventory();

                SwingUtilities.invokeLater(() -> {
                    recipeCombo.removeAllItems();
                    for (Recipe recipe : recipes) recipeCombo.addItem(recipe);
                    updateMaterialTable(materials);
                    updateInventoryTable(inventory);
                    updateRecipeDescription();
                    setBusy(false, "Workshop siap.");
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Gagal memuat database.");
                    showDatabaseError(ex);
                });
            }
        }, "load-workshop-data").start();
    }

    private void refreshData() {
        setBusy(true, "Memuat data...");
        new Thread(() -> {
            try {
                List<BlacksmithDAO.MaterialRow> materials = dao.getMaterials();
                List<BlacksmithDAO.InventoryRow> inventory = dao.getInventory();
                SwingUtilities.invokeLater(() -> {
                    updateMaterialTable(materials);
                    updateInventoryTable(inventory);
                    setBusy(false, "Data berhasil diperbarui.");
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Gagal memperbarui data.");
                    showDatabaseError(ex);
                });
            }
        }, "refresh-workshop-data").start();
    }

    private void forgeSelectedRecipe() {
        Recipe selected = (Recipe) recipeCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih resep terlebih dahulu.");
            return;
        }

        int recipeId = selected.getId();
        String itemName = selected.getItemName();
        setBusy(true, "Menempa " + itemName + "...");

        new Thread(() -> {
            try {
                dao.forge(recipeId);
                List<BlacksmithDAO.MaterialRow> materials = dao.getMaterials();
                List<BlacksmithDAO.InventoryRow> inventory = dao.getInventory();

                SwingUtilities.invokeLater(() -> {
                    updateMaterialTable(materials);
                    updateInventoryTable(inventory);
                    setBusy(false, "Crafting berhasil: " + itemName + "!");
                    JOptionPane.showMessageDialog(this,
                            itemName + " berhasil dibuat dan masuk ke inventaris!",
                            "Crafting Berhasil", JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false, "Crafting gagal. Tidak ada bahan yang terpakai.");
                    JOptionPane.showMessageDialog(this, ex.getMessage(),
                            "Crafting Gagal", JOptionPane.WARNING_MESSAGE);
                });
            }
        }, "forge-item").start();
    }

    private void updateMaterialTable(List<BlacksmithDAO.MaterialRow> rows) {
        materialModel.setRowCount(0);
        for (BlacksmithDAO.MaterialRow row : rows) {
            materialModel.addRow(new Object[]{row.name, row.quantity});
        }
    }

    private void updateInventoryTable(List<BlacksmithDAO.InventoryRow> rows) {
        inventoryModel.setRowCount(0);
        for (BlacksmithDAO.InventoryRow row : rows) {
            inventoryModel.addRow(new Object[]{row.name, row.quantity});
        }
    }

    private void updateRecipeDescription() {
        Recipe selected = (Recipe) recipeCombo.getSelectedItem();
        if (selected == null) {
            recipeDescription.setText("Tidak ada resep tersedia.");
            return;
        }

        recipeDescription.setText(selected.getDescription() + "\nMemuat kebutuhan bahan...");
        int recipeId = selected.getId();
        new Thread(() -> {
            try {
                List<String> requirements = dao.getRecipeRequirements(recipeId);
                String text = selected.getDescription() + "\nBahan: " +
                        String.join(", ", requirements);
                SwingUtilities.invokeLater(() -> {
                    if (recipeCombo.getSelectedItem() instanceof Recipe
                            && ((Recipe) recipeCombo.getSelectedItem()).getId() == recipeId) {
                        recipeDescription.setText(text);
                    }
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() ->
                        recipeDescription.setText("Gagal memuat kebutuhan bahan."));
            }
        }, "load-recipe-requirements").start();
    }

    private void setBusy(boolean busy, String message) {
        forgeButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        recipeCombo.setEnabled(!busy);
        progressBar.setIndeterminate(busy);
        progressBar.setVisible(busy);
        statusLabel.setText(message);
    }

    private void showDatabaseError(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Tidak dapat mengakses database.\n" + ex.getMessage() +
                "\n\nPeriksa Laragon, nama database, port, username, dan password.",
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}

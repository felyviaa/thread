public class Recipe {
    private final int id;
    private final String itemName;
    private final String description;
    private final int outputQuantity;

    public Recipe(int id, String itemName, String description, int outputQuantity) {
        this.id = id;
        this.itemName = itemName;
        this.description = description;
        this.outputQuantity = outputQuantity;
    }

    public int getId() { return id; }
    public String getItemName() { return itemName; }
    public String getDescription() { return description; }
    public int getOutputQuantity() { return outputQuantity; }

    @Override
    public String toString() {
        return itemName;
    }
}
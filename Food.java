/** Encapsulates a food donation and controls available quantity. */
public class Food {

    private final int id;
    private final String donor;
    private final String donorPhone;
    private final String foodName;
    private final String quantity;
    private final String category;
    private final String location;
    private final String deadline;
    private final String ingredients;

    private double availableAmount;
    private final String unit;

    public Food(int id, String donor, String donorPhone, String foodName,
                String quantity, String category, String location,
                String deadline, String ingredients) {
        this.id = id;
        this.donor = donor;
        this.donorPhone = donorPhone;
        this.foodName = foodName;
        this.quantity = quantity;
        this.category = category;
        this.location = location;
        this.deadline = deadline;
        this.ingredients = ingredients;

        String[] parts = quantity.trim().split("\\s+", 2);
        this.availableAmount = Double.parseDouble(parts[0]);
        this.unit = parts.length > 1 ? parts[1] : "units";
    }

    public int getId() { return id; }
    public String getDonor() { return donor; }
    public String getDonorPhone() { return donorPhone; }
    public String getFoodName() { return foodName; }
    public String getQuantity() { return quantity; }
    public String getAvailableQuantity() { return format(availableAmount) + " " + unit; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public String getDeadline() { return deadline; }
    public String getIngredients() { return ingredients; }

    public double amountFor(String requestedQuantity) {
        String[] parts = requestedQuantity.trim().split("\\s+", 2);
        double amount = Double.parseDouble(parts[0]);

        if (parts.length > 1 && !unit.equalsIgnoreCase(parts[1])) {
            throw new IllegalArgumentException("Quantity unit must be " + unit);
        }
        return amount;
    }

    public boolean hasQuantity(String requestedQuantity) {
        double amount = amountFor(requestedQuantity);
        return amount > 0 && amount <= availableAmount;
    }

    public void reduce(String requestedQuantity) {
        double amount = amountFor(requestedQuantity);

        if (amount <= 0 || amount > availableAmount) {
            throw new IllegalArgumentException(
                "Requested quantity is more than available quantity (" + getAvailableQuantity() + ")"
            );
        }
        availableAmount -= amount;
    }

    public void restore(String requestedQuantity) {
        double amount = amountFor(requestedQuantity);

        if (amount <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        availableAmount += amount;
    }

    private String format(double amount) {
        return amount == (long) amount
            ? String.valueOf((long) amount)
            : String.valueOf(amount);
    }
}

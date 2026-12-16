/** Encapsulates one receiver request and its approval/tracking status. */
public class FoodRequest {

    private final int id;
    private final int foodId;
    private final String receiver;
    private final String receiverPhone;
    private final String receiverLocation;
    private final String quantity;
    private final String createdAt;

    private String status = "Pending";
    private String tracking = "Not Started";

    public FoodRequest(int id, int foodId, String receiver, String receiverPhone,
                       String receiverLocation, String quantity) {
        this.id = id;
        this.foodId = foodId;
        this.receiver = receiver;
        this.receiverPhone = receiverPhone;
        this.receiverLocation = receiverLocation;
        this.quantity = quantity;
        this.createdAt = java.time.LocalDateTime.now().toString().replace('T', ' ');
    }

    public int getId() { return id; }
    public int getFoodId() { return foodId; }
    public String getReceiver() { return receiver; }
    public String getReceiverPhone() { return receiverPhone; }
    public String getReceiverLocation() { return receiverLocation; }
    public String getQuantity() { return quantity; }
    public String getStatus() { return status; }
    public String getTracking() { return tracking; }
    public String getCreatedAt() { return createdAt; }

    public void setStatus(String status) { this.status = status; }
    public void setTracking(String tracking) { this.tracking = tracking; }
}

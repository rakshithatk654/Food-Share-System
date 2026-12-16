import java.util.ArrayList;
import java.util.List;

/** Handles receiver requests, donor decisions, cancellation and tracking. */
public class RequestService {
    private final FoodShareData data;
    private final DonationService donations;
    private final HistoryService history;

    public RequestService(FoodShareData data, DonationService donations, HistoryService history) {
        this.data = data;
        this.donations = donations;
        this.history = history;
    }

    public List<FoodRequest> getAllRequests() { return new ArrayList<>(data.requests); }

    public FoodRequest createRequest(int foodId, String receiverName, String phone,
                                     String location, String quantity) throws Exception {
        Food food = donations.findFood(foodId);
        if (!food.hasQuantity(quantity)) {
            throw new FoodShareException("Requested quantity is not available. Available: " + food.getAvailableQuantity());
        }
        Receiver receiver = new Receiver(receiverName, phone);
        FoodRequest request = new FoodRequest(data.nextRequestId++, foodId, receiver.getName(),
                receiver.getPhone(), location, quantity);
        data.requests.add(request);
        history.record(food.getDonor(), receiver.getName(),
                "Food request submitted for " + food.getFoodName() + " (" + quantity + ")");
        return request;
    }

    public void decideRequest(int id, String decision) throws Exception {
        FoodRequest request = findRequest(id);
        Food food = donations.findFood(request.getFoodId());
        if (!"Pending".equals(request.getStatus())) throw new FoodShareException("Request already processed");
        if (!"Accepted".equals(decision) && !"Rejected".equals(decision)) throw new FoodShareException("Invalid status");
        if ("Accepted".equals(decision)) {
            if (!food.hasQuantity(request.getQuantity())) throw new FoodShareException("Not enough food remains. Available: " + food.getAvailableQuantity());
            food.reduce(request.getQuantity());
            request.setTracking("Accepted");
        }
        request.setStatus(decision);
        String activity = "Request for " + food.getFoodName() + " was " + decision;
        if ("Accepted".equals(decision)) activity += "; remaining food: " + food.getAvailableQuantity();
        history.record(food.getDonor(), request.getReceiver(), activity);
    }

    public void cancelRequest(int id, String receiverName) throws Exception {
        FoodRequest request = findRequest(id);
        Food food = donations.findFood(request.getFoodId());
        if (!request.getReceiver().equalsIgnoreCase(receiverName.trim())) throw new FoodShareException("Only the receiver who placed this request can cancel it");
        if (!"Pending".equals(request.getStatus()) && !"Accepted".equals(request.getStatus())) throw new FoodShareException("This request can no longer be cancelled");
        if ("Picked Up".equals(request.getTracking()) || "Delivered".equals(request.getTracking())) throw new FoodShareException("Food cannot be cancelled after pickup");
        boolean accepted = "Accepted".equals(request.getStatus());
        if (accepted) food.restore(request.getQuantity());
        request.setStatus("Cancelled");
        request.setTracking("Cancelled");
        history.record(food.getDonor(), request.getReceiver(), accepted
                ? "Receiver cancelled " + food.getFoodName() + "; quantity returned to available stock"
                : "Receiver cancelled " + food.getFoodName() + " before approval");
    }

    public void updateTracking(int id, String nextStatus) throws Exception {
        FoodRequest request = findRequest(id);
        Food food = donations.findFood(request.getFoodId());
        if (!"Accepted".equals(request.getStatus())) throw new FoodShareException("Request must be accepted first");
        boolean valid = ("Picked Up".equals(nextStatus) && "Accepted".equals(request.getTracking()))
                || ("Delivered".equals(nextStatus) && "Picked Up".equals(request.getTracking()));
        if (!valid) throw new FoodShareException("Tracking must move from Accepted to Picked Up to Delivered");
        request.setTracking(nextStatus);
        history.record(food.getDonor(), request.getReceiver(), food.getFoodName() + " tracking updated: " + nextStatus);
    }

    private FoodRequest findRequest(int id) throws FoodShareException {
        for (FoodRequest request : data.requests) if (request.getId() == id) return request;
        throw new FoodShareException("Request not found");
    }
}

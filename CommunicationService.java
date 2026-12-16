import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Handles messages exchanged between the donor and receiver of a request. */
public class CommunicationService {
    private final FoodShareData data;
    private final DonationService donations;
    private final RequestService requests;
    private final HistoryService history;

    public CommunicationService(FoodShareData data, DonationService donations,
                                RequestService requests, HistoryService history) {
        this.data = data;
        this.donations = donations;
        this.requests = requests;
        this.history = history;
    }

    public void sendMessage(int requestId, String sender, String messageText) throws Exception {
        FoodRequest request = null;
        for (FoodRequest item : requests.getAllRequests()) if (item.getId() == requestId) request = item;
        if (request == null) throw new FoodShareException("Request not found");
        Food food = donations.findFood(request.getFoodId());
        if (!sender.equals(request.getReceiver()) && !sender.equals(food.getDonor())) {
            throw new FoodShareException("Sender must be the donor or receiver on this request");
        }
        Map<String, String> message = new LinkedHashMap<>();
        message.put("requestId", String.valueOf(requestId));
        message.put("sender", sender);
        message.put("text", messageText);
        message.put("time", LocalDateTime.now().toString().replace('T', ' '));
        message.put("donor", food.getDonor());
        message.put("receiver", request.getReceiver());
        message.put("food", food.getFoodName());
        data.messages.add(message);
        history.record(food.getDonor(), request.getReceiver(), "Message sent about " + food.getFoodName() + " by " + sender);
    }

    public List<Map<String, String>> getAllMessages() {
        List<Map<String, String>> copy = new ArrayList<>();
        for (Map<String, String> message : data.messages) copy.add(new LinkedHashMap<>(message));
        return copy;
    }
}

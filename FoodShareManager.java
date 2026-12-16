import java.util.List;
import java.util.Map;

/** Application facade: connects the separate OOP service classes to the web server. */
public class FoodShareManager {
    private final FoodShareData data;
    private final HistoryService historyService;
    private final DonationService donationService;
    private final RequestService requestService;
    private final CommunicationService communicationService;

    public FoodShareManager() {
        data = new FoodShareData();
        historyService = new HistoryService(data);
        donationService = new DonationService(data, historyService);
        requestService = new RequestService(data, donationService, historyService);
        communicationService = new CommunicationService(data, donationService, requestService, historyService);
    }

    public synchronized Food donateFood(String donor, String phone, String food, String quantity,
                                        String category, String location, String deadline,
                                        String ingredients) {
        return donationService.donate(donor, phone, food, quantity, category, location, deadline, ingredients);
    }
    public synchronized List<Food> getFoods() { return donationService.getAllFoods(); }
    public synchronized Food getFood(int id) throws FoodShareException { return donationService.findFood(id); }
    public synchronized FoodRequest requestFood(int foodId, String receiver, String phone,
                                                String location, String quantity) throws Exception {
        return requestService.createRequest(foodId, receiver, phone, location, quantity);
    }
    public synchronized List<FoodRequest> getRequests() { return requestService.getAllRequests(); }
    public synchronized void updateRequest(int id, String status) throws Exception { requestService.decideRequest(id, status); }
    public synchronized void cancelRequest(int id, String receiver) throws Exception { requestService.cancelRequest(id, receiver); }
    public synchronized void updateTracking(int id, String status) throws Exception { requestService.updateTracking(id, status); }
    public synchronized void addMessage(int id, String sender, String text) throws Exception { communicationService.sendMessage(id, sender, text); }
    public synchronized List<Map<String, String>> getMessages() { return communicationService.getAllMessages(); }
    public synchronized List<Map<String, String>> getHistory(String role) { return historyService.getHistory(role); }
}

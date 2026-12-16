import java.util.ArrayList;
import java.util.List;

/** Owns food donation and available-stock operations. */
public class DonationService {
    private final FoodShareData data;
    private final HistoryService history;

    public DonationService(FoodShareData data, HistoryService history) {
        this.data = data;
        this.history = history;
    }

    public Food donate(String donorName, String phone, String foodName,
                       String quantity, String category, String location,
                       String deadline, String ingredients) {
        Donor donor = new Donor(donorName, phone);
        Food food = new Food(data.nextFoodId++, donor.getName(), donor.getPhone(),
                foodName, quantity, category, location, deadline, ingredients);
        data.foods.add(food);
        history.record(donor.getName(), "", "Donation added: " + foodName + " (" + quantity + ")");
        return food;
    }

    public List<Food> getAllFoods() { return new ArrayList<>(data.foods); }

    public Food findFood(int id) throws FoodShareException {
        for (Food food : data.foods) if (food.getId() == id) return food;
        throw new FoodShareException("Food not found");
    }
}

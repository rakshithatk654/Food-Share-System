import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Shared in-memory data used by the application services. */
public class FoodShareData {
    final List<Food> foods = new ArrayList<>();
    final List<FoodRequest> requests = new ArrayList<>();
    final List<Map<String, String>> messages = new ArrayList<>();
    final List<Map<String, String>> history = new ArrayList<>();
    int nextFoodId = 1;
    int nextRequestId = 1;
}

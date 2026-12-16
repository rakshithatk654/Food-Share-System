import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Records activities and returns role-specific history. */
public class HistoryService {
    private final FoodShareData data;

    public HistoryService(FoodShareData data) { this.data = data; }

    public void record(String donor, String receiver, String activity) {
        Map<String, String> entry = new LinkedHashMap<>();
        entry.put("time", LocalDateTime.now().toString().replace('T', ' '));
        entry.put("donor", donor == null ? "" : donor);
        entry.put("receiver", receiver == null ? "" : receiver);
        entry.put("activity", activity);
        data.history.add(entry);
    }

    public List<Map<String, String>> getHistory(String role) {
        List<Map<String, String>> result = new ArrayList<>();
        for (Map<String, String> entry : data.history) {
            boolean include = "Donor".equalsIgnoreCase(role)
                    ? !entry.get("donor").isEmpty()
                    : !entry.get("receiver").isEmpty();
            if (include) result.add(new LinkedHashMap<>(entry));
        }
        return result;
    }
}

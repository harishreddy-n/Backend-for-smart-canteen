package com.harishreddyn.smartcanteen.services;

import com.harishreddyn.smartcanteen.models.Order;
import com.harishreddyn.smartcanteen.repositories.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.util.*;

@Service
public class AdminService {

    @Autowired
    private OrderRepository orderRepository;

    private static final List<Map<String, Object>> MENU_DB = List.of(
            Map.of("id", 1, "name", "Rice Sambar",
                    "price", 40, "category", "Meals", "avgDaily", 120),
            Map.of("id", 2, "name", "Mudde Meal",
                    "price", 80, "category", "Meals", "avgDaily", 60),
            Map.of("id", 3, "name", "Curd Rice",
                    "price", 30, "category", "Meals", "avgDaily", 85),
            Map.of("id", 4, "name", "Masala Dosa",
                    "price", 50, "category", "Dosa", "avgDaily", 150),
            Map.of("id", 5, "name", "Plain Dosa",
                    "price", 40, "category", "Dosa", "avgDaily", 90),
            Map.of("id", 6, "name", "Butter Masala Dosa",
                    "price", 70, "category", "Dosa", "avgDaily", 70),
            Map.of("id", 7, "name", "Veg Fried Rice",
                    "price", 70, "category", "Chinese", "avgDaily", 100),
            Map.of("id", 8, "name", "Gobi Manchurian",
                    "price", 70, "category", "Chinese", "avgDaily", 130)
    );

    private Map<String, Object> analyzeTraffic() {
        LocalDateTime today = LocalDateTime.now()
                .withHour(0).withMinute(0)
                .withSecond(0).withNano(0);

        long ordersToday = orderRepository
                .countByCreatedAtGreaterThanEqual(today);

        DayOfWeek day = LocalDateTime.now().getDayOfWeek();

        String trafficLevel = "Medium";
        String reason = "Normal day";

        if (day == DayOfWeek.MONDAY) {
            trafficLevel = "High";
            reason = "Monday Rush (+15% demand)";
        } else if (day == DayOfWeek.SATURDAY
                || day == DayOfWeek.SUNDAY) {
            trafficLevel = "Low";
            reason = "Weekend pattern (-15% demand)";
        }

        Map<String, Object> traffic = new HashMap<>();
        traffic.put("level", trafficLevel);
        traffic.put("reason", reason);
        traffic.put("ordersToday", ordersToday);
        traffic.put("dayName", day.toString());
        return traffic;
    }

    private Map<String, Object> getWeatherRecommendations() {
        int month = LocalDateTime.now().getMonthValue();

        String weatherFactor;
        List<Map<String, Object>> recommendations = new ArrayList<>();

        if (month >= 6 && month <= 10) {
            // Rainy season
            weatherFactor = "🌧️ Rainy";
            recommendations.add(Map.of(
                    "item", "Veg Maggi",
                    "boost", 1.3,
                    "reason", "Hot snacks popular in rain"
            ));
        } else if (month >= 4 && month <= 6) {
            // Hot season
            weatherFactor = "🌞 Hot";
            recommendations.add(Map.of(
                    "item", "Fruit Juice",
                    "boost", 1.4,
                    "reason", "Cold beverages in demand"
            ));
        } else {
            // Winter
            weatherFactor = "❄️ Cold";
            recommendations.add(Map.of(
                    "item", "Veg Maggi",
                    "boost", 1.2,
                    "reason", "Hot snacks in winter"
            ));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("weatherFactor", weatherFactor);
        result.put("recommendation", recommendations);
        return result;
    }

    public Map<String, Object> generateCookingPlan() {
        Map<String, Object> traffic = analyzeTraffic();
        Map<String, Object> weather = getWeatherRecommendations();
        String trafficLevel = (String) traffic.get("level");

        List<Map<String, Object>> weatherRecs =
                (List<Map<String, Object>>) weather.get("recommendation");

        List<Map<String, Object>> cookPlan = new ArrayList<>();

        for (Map<String, Object> item : MENU_DB) {
            int avgDaily = (int) item.get("avgDaily");
            double adjustment = 1.0;
            String reason = "📊 Normal Trend";

            if (trafficLevel.equals("High")) {
                adjustment *= 1.15;
                reason = "📈 High Traffic";
            } else if (trafficLevel.equals("Low")) {
                adjustment *= 0.85;
                reason = "📉 Low Traffic";
            }

            for (Map<String, Object> rec : weatherRecs) {
                if (rec.get("item").equals(item.get("name"))) {
                    if (rec.containsKey("boost")) {
                        adjustment *= (double) rec.get("boost");
                        reason = "🌦️ " + rec.get("reason");
                    }
                }
            }

            int quantity = (int)(avgDaily * adjustment * 0.95);

            Map<String, Object> planItem = new HashMap<>();
            planItem.put("id", item.get("id"));
            planItem.put("name", item.get("name"));
            planItem.put("avgDaily", avgDaily);
            planItem.put("recommendedQty", quantity);
            planItem.put("reason", reason);
            planItem.put("adjustment",
                    String.format("%.2f", adjustment));
            cookPlan.add(planItem);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("traffic", traffic);
        response.put("weather", weather.get("weatherFactor"));
        response.put("cookPlan", cookPlan);
        response.put("estimatedSavings", cookPlan.size() * 45);
        return response;
    }

    public Map<String, Object> analyzeWaste() {
        LocalDateTime yesterday = LocalDateTime.now()
                .minusDays(1)
                .withHour(0).withMinute(0)
                .withSecond(0).withNano(0);

        LocalDateTime endOfYesterday = yesterday.plusDays(1);

        List<Order> ordersYesterday = orderRepository
                .findByCreatedAtBetween(yesterday, endOfYesterday);

        List<Map<String, Object>> wasteData = new ArrayList<>();

        for (Map<String, Object> menuItem : MENU_DB) {
            String itemName = (String) menuItem.get("name");

            // Count how many of this item were sold yesterday
            int totalSold = ordersYesterday.stream()
                    .flatMap(order -> order.getItems().stream())
                    .filter(item -> item.getName().equals(itemName))
                    .mapToInt(item -> item.getQuantity())
                    .sum();

            if (totalSold > 0) {
                int estimatedCooked = (int) Math.ceil(totalSold * 1.1);
                int wasted = estimatedCooked - totalSold;
                double wastePercentage =
                        ((double) wasted / estimatedCooked) * 100;

                Map<String, Object> wasteItem = new HashMap<>();
                wasteItem.put("name", itemName);
                wasteItem.put("cooked", estimatedCooked);
                wasteItem.put("sold", totalSold);
                wasteItem.put("wasted", wasted);
                wasteItem.put("wastePercentage",
                        String.format("%.1f", wastePercentage));
                wasteItem.put("status",
                        wastePercentage > 10 ? "⚠️ High" : "✅ Good");
                wasteData.add(wasteItem);
            }
        }

        double avgWaste = wasteData.isEmpty() ? 0 :
                wasteData.stream()
                .mapToDouble(d ->
                        Double.parseDouble(
                                (String) d.get("wastePercentage")
                        ))
                .average()
                .orElse(0);

        Map<String, Object> response = new HashMap<>();
        response.put("date", yesterday.toLocalDate().toString());
        response.put("totalItems", wasteData.size());
        response.put("averageWaste",
                String.format("%.1f", avgWaste));
        response.put("systemHealth",
                avgWaste > 10 ? "⚠️ High Wastage" : "✅ System Healthy");
        response.put("items", wasteData);
        return response;
    }

    public Map<String, Object> getDashboard() {
        List<Order> orders = orderRepository.findAll();

        double totalRevenue = orders.stream()
                .mapToDouble(Order::getTotal)
                .sum();

        Map<String, Map<String, Object>> itemsSold = new HashMap<>();

        for (Order order : orders) {
            for (var item : order.getItems()) {
                itemsSold.putIfAbsent(item.getName(),
                        new HashMap<>(Map.of(
                                "quantity", 0,
                                "revenue", 0.0
                        ))
                );
                Map<String, Object> data =
                        itemsSold.get(item.getName());
                data.put("quantity",
                        (int) data.get("quantity") + item.getQuantity());
                data.put("revenue",
                        (double) data.get("revenue") +
                                (item.getPrice() * item.getQuantity()));
            }
        }

        List<Map<String, Object>> topItems = itemsSold.entrySet()
                .stream()
                .sorted((a, b) ->
                        (int) b.getValue().get("quantity") -
                                (int) a.getValue().get("quantity"))
                .limit(5)
                .map(e -> Map.of(
                        "name", e.getKey(),
                        "quantity", e.getValue().get("quantity"),
                        "revenue", e.getValue().get("revenue")
                ))
                .toList();

        List<Order> recentOrders = orders.stream()
                .sorted((a, b) -> b.getCreatedAt()
                        .compareTo(a.getCreatedAt()))
                .limit(10)
                .toList();

        Map<String, Object> cookingPlan = generateCookingPlan();
        Map<String, Object> wasteAnalysis = analyzeWaste();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRevenue", totalRevenue);
        stats.put("totalOrders", orders.size());
        stats.put("topItems", topItems);

        Map<String, Object> response = new HashMap<>();
        response.put("stats", stats);
        response.put("aiChef", cookingPlan);
        response.put("waste", wasteAnalysis);
        response.put("recentOrders", recentOrders);
        return response;
    }
}
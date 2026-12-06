package com.quickbite.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.quickbite.entity.Order;
import com.quickbite.entity.OrderItem;
import com.quickbite.entity.OrderStatus;
import com.quickbite.entity.User;
import com.quickbite.repository.OrderItemRepository;
import com.quickbite.repository.OrderRepository;
import com.quickbite.repository.UserRepository;

@Service
public class AnalyticsService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;

    public AnalyticsService(OrderRepository orderRepository,
                            OrderItemRepository orderItemRepository,
                            UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.userRepository = userRepository;
    }

    public Map<String, Object> getDashboardSummary() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged-in user not found"));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());

        List<Order> orders = isAdmin
                ? orderRepository.findAllByOrderByOrderDateDesc()
                : orderRepository.findOrdersByRestaurantOwnerId(currentUser.getId());

        Set<Integer> validOrderIds = orders.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .map(Order::getId)
                .collect(Collectors.toSet());

        LocalDate today = LocalDate.now();
        double totalRevenue = 0.0;
        double todayRevenue = 0.0;
        int todayOrders = 0;
        int deliveredOrders = 0;
        int cancelledOrders = 0;
        int activeOrders = 0;

        // Prepare last 7 days buckets (oldest -> today)
        DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("dd MMM");
        Map<LocalDate, double[]> dailyMap = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            dailyMap.put(today.minusDays(i), new double[] { 0.0, 0.0 }); // [revenue, orderCount]
        }

        Map<String, Integer> statusCounts = new LinkedHashMap<>();

        for (Order order : orders) {
            String statusName = order.getStatus() != null ? order.getStatus().name() : "PLACED";
            statusCounts.put(statusName, statusCounts.getOrDefault(statusName, 0) + 1);

            if (order.getStatus() == OrderStatus.CANCELLED) {
                cancelledOrders++;
                continue;
            }

            if (order.getStatus() == OrderStatus.DELIVERED) {
                deliveredOrders++;
            } else {
                activeOrders++;
            }

            double amt = order.getTotalAmount(); 
            totalRevenue += amt;

            if (order.getOrderDate() != null) {
                LocalDate orderDay = order.getOrderDate().toLocalDate();
                if (orderDay.equals(today)) {
                    todayRevenue += amt;
                    todayOrders++;
                }
                if (dailyMap.containsKey(orderDay)) {
                    dailyMap.get(orderDay)[0] += amt;
                    dailyMap.get(orderDay)[1] += 1;
                }
            }
        }

        int nonCancelledCount = orders.size() - cancelledOrders;
        double avgOrderValue = nonCancelledCount > 0
                ? Math.round((totalRevenue / nonCancelledCount) * 100.0) / 100.0
                : 0.0;

        // Build dailyRevenue list for Line/Bar Chart
        List< Map<String, Object> > dailyRevenue = new ArrayList<>();
        for (Map.Entry<LocalDate, double[]> entry : dailyMap.entrySet()) {
            Map<String, Object> point = new HashMap<>();
            point.put("date", entry.getKey().format(dayFormatter));
            point.put("revenue", Math.round(entry.getValue()[0] * 100.0) / 100.0);
            point.put("orders", (int) entry.getValue()[1]);
            dailyRevenue.add(point);
        }

        // Build statusBreakdown list for Pie Chart
        List< Map<String, Object> > statusBreakdown = statusCounts.entrySet().stream()
                .map(e -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", e.getKey().replace("_", " "));
                    item.put("value", e.getValue());
                    return item;
                })
                .toList();

        // Aggregate Top Dishes & Top Restaurants from non-cancelled OrderItems
        List<OrderItem> allItems = orderItemRepository.findAll();
        Map<String, int[]> dishQtyMap = new HashMap<>();
        Map<String, Double> dishRevMap = new HashMap<>();
        Map<String, Double> restRevMap = new HashMap<>();
        Map<String, Set<Integer>> restOrderSetMap = new HashMap<>();

        for (OrderItem item : allItems) {
            if (item.getOrder() == null || !validOrderIds.contains(item.getOrder().getId())) {
                continue;
            }
            if (item.getFood() == null) {
                continue;
            }

            // For partners, only count items belonging to their own restaurants
            if (!isAdmin) {
                if (item.getFood().getRestaurant() == null
                        || item.getFood().getRestaurant().getOwner() == null
                        || item.getFood().getRestaurant().getOwner().getId() != currentUser.getId()) {
                    continue;
                }
            }

            String dishName = item.getFood().getName();
            int qty = item.getQuantity();
            double lineRev = (item.getFood().getPrice() != null ? item.getFood().getPrice() : 0.0) * qty;

            dishQtyMap.computeIfAbsent(dishName, k -> new int[] { 0 })[0] += qty;
            dishRevMap.put(dishName, dishRevMap.getOrDefault(dishName, 0.0) + lineRev);

            if (item.getFood().getRestaurant() != null) {
                String restName = item.getFood().getRestaurant().getName();
                restRevMap.put(restName, restRevMap.getOrDefault(restName, 0.0) + lineRev);
                restOrderSetMap
                        .computeIfAbsent(restName, k -> new java.util.HashSet<>())
                        .add(item.getOrder().getId());
            }
        }

        List< Map<String, Object> > topDishes = dishQtyMap.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue()[0], a.getValue()[0]))
                .limit(5)
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", e.getKey());
                    m.put("quantity", e.getValue()[0]);
                    m.put("revenue", Math.round(dishRevMap.getOrDefault(e.getKey(), 0.0) * 100.0) / 100.0);
                    return m;
                })
                .toList();

        List< Map<String, Object> > topRestaurants = restRevMap.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", e.getKey());
                    m.put("revenue", Math.round(e.getValue() * 100.0) / 100.0);
                    m.put("orders", restOrderSetMap.getOrDefault(e.getKey(), Set.of()).size());
                    return m;
                })
                .toList();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRevenue", Math.round(totalRevenue * 100.0) / 100.0);
        summary.put("todayRevenue", Math.round(todayRevenue * 100.0) / 100.0);
        summary.put("todayOrders", todayOrders);
        summary.put("totalOrders", orders.size());
        summary.put("deliveredOrders", deliveredOrders);
        summary.put("activeOrders", activeOrders);
        summary.put("cancelledOrders", cancelledOrders);
        summary.put("averageOrderValue", avgOrderValue);
        summary.put("dailyRevenue", dailyRevenue);
        summary.put("statusBreakdown", statusBreakdown);
        summary.put("topDishes", topDishes);
        summary.put("topRestaurants", topRestaurants);

        return summary;
    }
}
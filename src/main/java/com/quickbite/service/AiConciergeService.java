package com.quickbite.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.quickbite.entity.Food;
import com.quickbite.entity.Restaurant;
import com.quickbite.repository.FoodRepository;

@Service
public class AiConciergeService {

    private final FoodRepository foodRepository;

    private static final Pattern BUDGET_PATTERN = Pattern.compile(
            "(?:under|below|less than|within|max|upto|up to|<=)\\s*(?:rs\\.?|inr|₹)?\\s*(\\d+)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Map<String, List<String>> CRAVING_SYNONYMS = Map.ofEntries(
            Map.entry("spicy", List.of("spicy", "masala", "chilli", "chili", "pepper", "schezwan", "tandoori", "biryani", "curry", "tikka", "65")),
            Map.entry("sweet", List.of("sweet", "dessert", "cake", "sundae", "ice cream", "falooda", "brownie", "chocolate", "gulab", "jamun", "shake", "waffle")),
            Map.entry("dessert", List.of("dessert", "cake", "sundae", "ice cream", "falooda", "brownie", "chocolate", "sweet", "waffle", "pastry")),
            Map.entry("coffee", List.of("coffee", "espresso", "latte", "cappuccino", "mocha", "frappe", "cold coffee", "cafe", "brew")),
            Map.entry("drink", List.of("shake", "juice", "cooler", "mojito", "tea", "chai", "coffee", "lassi", "soda", "beverage", "falooda")),
            Map.entry("cold", List.of("cold", "ice", "shake", "sundae", "falooda", "mojito", "cooler", "frappe", "lassi")),
            Map.entry("snack", List.of("fries", "sandwich", "burger", "wrap", "roll", "momos", "nuggets", "toast", "garlic bread", "starter", "chaat")),
            Map.entry("heavy", List.of("biryani", "thali", "combo", "meal", "curry", "rice", "parotta", "naan", "platter")),
            Map.entry("light", List.of("salad", "soup", "sandwich", "idli", "dosa", "wrap", "tea", "coffee", "juice")),
            Map.entry("healthy", List.of("salad", "soup", "grilled", "veg", "idli", "juice", "paneer", "tandoori")),
            Map.entry("chocolate", List.of("chocolate", "brownie", "choco", "belgian", "sundae", "shake", "cake", "mocha"))
    );

    public AiConciergeService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    public Map<String, Object> recommend(String rawQuery) {
        String query = rawQuery == null ? "" : rawQuery.trim();
        String lower = query.toLowerCase(Locale.ROOT);

        // 1. Extract optional budget
        Double maxPrice = extractMaxPrice(lower);
        if (maxPrice == null && (lower.contains("cheap") || lower.contains("budget") || lower.contains("affordable"))) {
            maxPrice = 200.0;
        }

        // 2. Detect Veg / Non-Veg preference
        Boolean vegPreference = null;
        if (lower.contains("non-veg") || lower.contains("non veg") || lower.contains("nonveg")
                || lower.contains("chicken") || lower.contains("mutton") || lower.contains("egg") || lower.contains("fish")) {
            vegPreference = false;
        } else if (lower.matches(".*\\b(veg|vegetarian|pure veg)\\b.*")) {
            vegPreference = true;
        }

        // 3. Extract meaningful tokens & expand synonyms
        List<String> tokens = extractTokens(lower);
        List<String> expandedKeywords = new ArrayList<>(tokens);
        for (String token : tokens) {
            if (CRAVING_SYNONYMS.containsKey(token)) {
                expandedKeywords.addAll(CRAVING_SYNONYMS.get(token));
            }
        }

        List<Food> allAvailable = foodRepository.findAll().stream()
                .filter(f -> f.isAvailable()
                        && f.getRestaurant() != null
                        && f.getRestaurant().isActive())
                .toList();

        // 4. Score each dish
        List<ScoredFood> scored = new ArrayList<>();
        for (Food food : allAvailable) {
            double price = food.getPrice() != null ? food.getPrice() : 0.0;

            // Strict filter on dietary preference
            if (vegPreference != null && food.isVeg() != vegPreference) {
                continue;
            }
            // Strict filter on budget
            if (maxPrice != null && price > maxPrice) {
                continue;
            }

            Restaurant rest = food.getRestaurant();
            String name = safeLower(food.getName());
            String desc = safeLower(food.getDescription());
            String category = safeLower(food.getCategory());
            String restName = safeLower(rest.getName());
            String cuisine = safeLower(rest.getCuisineType());

            int score = 0;
            List<String> matchReasons = new ArrayList<>();

            for (String kw : tokens) {
                if (name.contains(kw)) {
                    score += 35;
                    matchReasons.add("Matches \"" + kw + "\"");
                } else if (category.contains(kw)) {
                    score += 25;
                    matchReasons.add("In " + food.getCategory());
                } else if (restName.contains(kw)) {
                    score += 30;
                    matchReasons.add("From " + rest.getName());
                } else if (desc.contains(kw) || cuisine.contains(kw)) {
                    score += 15;
                }
            }

            for (String syn : expandedKeywords) {
                if (name.contains(syn) || desc.contains(syn) || category.contains(syn)) {
                    score += 10;
                }
            }

            // If user only asked for budget or veg/non-veg or "best/popular", rank by rating
            boolean genericRequest = tokens.isEmpty()
                    || lower.contains("best")
                    || lower.contains("popular")
                    || lower.contains("top")
                    || lower.contains("suggest")
                    || lower.contains("recommend");

            double rating = rest.getRating() != null ? rest.getRating() : 4.2;
            if (score > 0 || genericRequest) {
                score += (int) Math.round(rating * 5);
                if (maxPrice != null) {
                    matchReasons.add("Under Rs. " + Math.round(maxPrice));
                }
                if (vegPreference != null) {
                    matchReasons.add(vegPreference ? "Pure Veg" : "Non-Veg");
                }

                String reason = matchReasons.isEmpty()
                        ? "Top-rated (" + String.format(Locale.ROOT, "%.1f", rating) + "★) at " + rest.getName()
                        : String.join(" • ", matchReasons.stream().distinct().limit(2).toList());

                scored.add(new ScoredFood(food, score, reason));
            }
        }

        scored.sort(Comparator.comparingInt(ScoredFood::score).reversed()
                .thenComparingDouble(sf -> sf.food().getPrice() != null ? sf.food().getPrice() : 0.0));

        List<Map<String,Object>> recommendations = new ArrayList<>();
        for (ScoredFood sf : scored.stream().limit(4).toList()) {
            Food f = sf.food();
            Restaurant r = f.getRestaurant();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", f.getId());
            item.put("name", f.getName());
            item.put("description", f.getDescription());
            item.put("price", f.getPrice());
            item.put("veg", f.isVeg());
            item.put("category", f.getCategory());
            item.put("imageUrl", f.getImageUrl());
            item.put("restaurantId", r.getId());
            item.put("restaurantName", r.getName());
            item.put("restaurantRating", r.getRating() != null ? r.getRating() : 4.5);
            item.put("deliveryTime", r.getDeliveryTime() != null ? r.getDeliveryTime() : "25-35 min");
            item.put("reason", sf.reason());
            recommendations.add(item);
        }

        String reply = buildReplyMessage(query, recommendations, maxPrice, vegPreference);

        Map<String, Object> response = new HashMap<>();
        response.put("reply", reply);
        response.put("recommendations", recommendations);
        response.put("appliedFilters", Map.of(
                "maxPrice", maxPrice != null ? maxPrice : 0,
                "diet", vegPreference == null ? "ANY" : (vegPreference ? "VEG" : "NON_VEG")
        ));
        return response;
    }

    private Double extractMaxPrice(String lower) {
        Matcher m = BUDGET_PATTERN.matcher(lower);
        if (m.find()) {
            try {
                return Double.parseDouble(m.group(1));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private List<String> extractTokens(String lower) {
        List<String> stopWords = List.of(
                "i", "want", "something", "some", "give", "me", "show", "find", "best", "good",
                "for", "from", "with", "and", "or", "the", "a", "an", "in", "on", "to", "of",
                "under", "below", "less", "than", "within", "max", "rs", "inr", "rupees",
                "food", "dish", "dishes", "eat", "craving", "hungry", "please", "suggest",
                "recommend", "veg", "vegetarian", "non", "nonveg", "cheap", "budget", "top", "popular"
        );
        String cleaned = lower.replaceAll("[^a-z0-9\\s]", " ");
        List<String> result = new ArrayList<>();
        for (String word : cleaned.split("\\s+")) {
            if (word.length() >= 2 && !stopWords.contains(word) && !word.matches("\\d+")) {
                result.add(word);
            }
        }
        return result;
    }

    private String buildReplyMessage(String query,
    		List<Map<String,Object>>  recs,
                                     Double maxPrice,
                                     Boolean vegPreference) {
        if (recs.isEmpty()) {
            return "I couldn't find an exact match for \"" + query
                    + "\" on the live menu right now. Try relaxing the price limit or searching for biryani, coffee, shakes, or desserts!";
        }

        StringBuilder sb = new StringBuilder("Here ");
        sb.append(recs.size() == 1 ? "is the best pick" : "are the top " + recs.size() + " picks");
        if (vegPreference != null) {
            sb.append(vegPreference ? " (Pure Veg)" : " (Non-Veg)");
        }
        if (maxPrice != null) {
            sb.append(" under Rs. ").append(Math.round(maxPrice));
        }
        sb.append(" from QuickBite's live menu:");
        return sb.toString();
    }

    private String safeLower(String val) {
        return val == null ? "" : val.toLowerCase(Locale.ROOT);
    }

    private record ScoredFood(Food food, int score, String reason) {}
}
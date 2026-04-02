package com.foodapp.foodhaat.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.foodapp.foodhaat.model.Food;
import com.foodapp.foodhaat.repository.FoodRepository;

@Service
public class WeatherRecommendationServiceImplementation implements WeatherRecommendationService {

    @Value("${weather.api.key}")
    private String weatherApiKey;

    @Value("${weather.api.base-url}")
    private String weatherApiUrl;

    @Autowired
    private FoodRepository foodRepository;

    @Override
    public List<Food> getWeatherBasedRecommendations(double lat, double lon, int hour) throws Exception {
        try {
            String url = weatherApiUrl
                    + "?lat=" + lat
                    + "&lon=" + lon
                    + "&appid=" + weatherApiKey
                    + "&units=metric";

            RestTemplate restTemplate = new RestTemplate();
            String response = restTemplate.getForObject(url, String.class);

            JSONObject json = new JSONObject(response);

            double temp = json.getJSONObject("main").getDouble("temp");

            JSONArray weatherArray = json.getJSONArray("weather");
            String weatherCondition = weatherArray
                    .getJSONObject(0)
                    .getString("main")
                    .toLowerCase();

            System.out.println("Weather: " + weatherCondition);
            System.out.println("Temperature: " + temp);
            System.out.println("Hour: " + hour);

            List<String> keywords = buildRecommendationKeywords(weatherCondition, temp, hour);
            List<Food> matchedFoods = getFoodsFromKeywords(keywords);

            if (!matchedFoods.isEmpty()) {
                return matchedFoods;
            }

            return foodRepository.findTop6ByOrderByIdDesc();

        } catch (Exception e) {
            System.out.println("Weather API Error: " + e.getMessage());
            return foodRepository.findTop6ByOrderByIdDesc();
        }
    }

    private List<String> buildRecommendationKeywords(String weatherCondition, double temp, int hour) {
        Set<String> keywordSet = new LinkedHashSet<>();

        boolean rainy = weatherCondition.contains("rain")
                || weatherCondition.contains("drizzle")
                || weatherCondition.contains("thunderstorm");

        boolean hot = temp > 32;
        boolean cold = temp < 20;

        if (rainy) {
            if (hour >= 6 && hour < 12) {
                keywordSet.add("tea");
                keywordSet.add("coffee");
                keywordSet.add("paratha");
                keywordSet.add("snack");
            } else if (hour >= 12 && hour < 18) {
                keywordSet.add("khichuri");
                keywordSet.add("khichdi");
                keywordSet.add("fried");
                keywordSet.add("chicken");
            } else {
                keywordSet.add("soup");
                keywordSet.add("noodles");
                keywordSet.add("tea");
                keywordSet.add("pizza");
            }
        } else if (hot) {
            if (hour >= 6 && hour < 12) {
                keywordSet.add("juice");
                keywordSet.add("lassi");
                keywordSet.add("fruit");
                keywordSet.add("cold");
            } else if (hour >= 12 && hour < 18) {
                keywordSet.add("juice");
                keywordSet.add("lassi");
                keywordSet.add("mocktail");
                keywordSet.add("ice");
            } else {
                keywordSet.add("cold");
                keywordSet.add("ice");
                keywordSet.add("juice");
                keywordSet.add("pizza");
            }
        } else if (cold) {
            if (hour >= 6 && hour < 12) {
                keywordSet.add("coffee");
                keywordSet.add("tea");
                keywordSet.add("paratha");
                keywordSet.add("breakfast");
            } else if (hour >= 12 && hour < 18) {
                keywordSet.add("biryani");
                keywordSet.add("rice");
                keywordSet.add("curry");
                keywordSet.add("grill");
            } else {
                keywordSet.add("soup");
                keywordSet.add("coffee");
                keywordSet.add("noodles");
                keywordSet.add("burger");
            }
        } else {
            if (hour >= 6 && hour < 11) {
                keywordSet.add("breakfast");
                keywordSet.add("tea");
                keywordSet.add("paratha");
                keywordSet.add("sandwich");
            } else if (hour >= 11 && hour < 16) {
                keywordSet.add("biryani");
                keywordSet.add("rice");
                keywordSet.add("curry");
                keywordSet.add("burger");
            } else if (hour >= 16 && hour < 20) {
                keywordSet.add("burger");
                keywordSet.add("pizza");
                keywordSet.add("snack");
                keywordSet.add("roll");
            } else {
                keywordSet.add("pizza");
                keywordSet.add("burger");
                keywordSet.add("noodles");
                keywordSet.add("fried");
            }
        }

        return new ArrayList<>(keywordSet);
    }

    private List<Food> getFoodsFromKeywords(List<String> keywords) {
        List<Food> result = new ArrayList<>();
        Set<Long> seenIds = new LinkedHashSet<>();

        for (int i = 0; i < keywords.size(); i += 4) {
            String k1 = keywords.size() > i ? keywords.get(i) : "";
            String k2 = keywords.size() > i + 1 ? keywords.get(i + 1) : "";
            String k3 = keywords.size() > i + 2 ? keywords.get(i + 2) : "";
            String k4 = keywords.size() > i + 3 ? keywords.get(i + 3) : "";

            List<Food> foods = foodRepository.findRecommendedFoods(k1, k2, k3, k4);

            for (Food food : foods) {
                if (food.getId() != null && !seenIds.contains(food.getId())) {
                    seenIds.add(food.getId());
                    result.add(food);
                }

                if (result.size() == 6) {
                    return result;
                }
            }
        }

        return result;
    }
}
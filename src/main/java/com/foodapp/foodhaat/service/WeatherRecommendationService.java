package com.foodapp.foodhaat.service;

import java.util.List;
import com.foodapp.foodhaat.model.Food;

public interface WeatherRecommendationService {
    List<Food> getWeatherBasedRecommendations(double lat, double lon, int hour) throws Exception;
}
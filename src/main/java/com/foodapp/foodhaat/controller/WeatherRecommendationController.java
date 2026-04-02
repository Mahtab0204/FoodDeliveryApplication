package com.foodapp.foodhaat.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.foodapp.foodhaat.model.Food;
import com.foodapp.foodhaat.service.WeatherRecommendationService;

@RestController
@RequestMapping("/api/weather")
public class WeatherRecommendationController {

    @Autowired
    private WeatherRecommendationService weatherRecommendationService;

    @GetMapping("/recommend")
    public List<Food> recommendFood(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(required = false) Integer hour) throws Exception {

        int currentHour = (hour != null) ? hour : java.time.LocalTime.now().getHour();
        return weatherRecommendationService.getWeatherBasedRecommendations(lat, lon, currentHour);
    }
}
package com.foodapp.foodhaat.service;

import java.util.List;

import com.foodapp.foodhaat.exception.RestaurantException;
import com.foodapp.foodhaat.model.Events;

public interface EventsService {
	
	public Events createEvent(Events event,Long restaurantId) throws RestaurantException;
	
	public List<Events> findAllEvent();
	
	public List<Events> findRestaurantsEvent(Long id);
	
	public void deleteEvent(Long id) throws Exception;
	
	public Events findById(Long id) throws Exception;

}

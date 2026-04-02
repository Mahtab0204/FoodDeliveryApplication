package com.foodapp.foodhaat.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.foodapp.foodhaat.exception.UserException;
import com.foodapp.foodhaat.model.User;
import com.foodapp.foodhaat.dto.RestaurantDto;

import java.util.List;
import com.foodapp.foodhaat.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}


	@GetMapping("/favourites")
	public ResponseEntity<List<RestaurantDto>> getUserFavourites(@RequestHeader("Authorization") String jwt) throws UserException {

		User user = userService.findUserProfileByJwt(jwt);
		return new ResponseEntity<>(user.getFavorites(), HttpStatus.ACCEPTED);
	}

	@GetMapping("/profile")
	public ResponseEntity<User> getUserProfileHandler(@RequestHeader("Authorization") String jwt) throws UserException {

		User user = userService.findUserProfileByJwt(jwt);
		user.setPassword(null);

		return new ResponseEntity<>(user, HttpStatus.ACCEPTED);
	}

}

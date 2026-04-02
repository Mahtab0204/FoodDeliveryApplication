# FoodHaat backend updated for React Native frontend

This version keeps the original `com.foodapp.foodhaat` backend structure and adds a mobile compatibility layer so the Expo React Native app can later switch to API integration by mainly updating frontend service files.

## Existing core backend kept
- auth
- restaurants
- food
- cart
- order
- payment
- reviews
- notifications
- super admin
- events
- weather recommendation

## Added mobile-friendly compatibility endpoints
### Public
- `GET /api/mobile/restaurants`
- `GET /api/mobile/restaurants/search?keyword=`
- `GET /api/mobile/restaurants/{id}`
- `GET /api/mobile/restaurants/{id}/foods`
- `GET /api/mobile/foods/search?keyword=`
- `GET /api/mobile/foods/latest`
- `GET /api/mobile/events`
- `GET /api/mobile/weather/recommendations?lat=&lon=&hour=`

### Customer / user
- `GET /api/mobile/users/me`
- `PUT /api/mobile/users/me`
- `GET /api/mobile/users/addresses`
- `POST /api/mobile/users/addresses`
- `PUT /api/mobile/users/addresses/{addressId}`
- `DELETE /api/mobile/users/addresses/{addressId}`
- `GET /api/mobile/users/notifications`
- `PUT /api/mobile/users/notifications/read-all`
- `DELETE /api/mobile/users/notifications`
- `GET /api/mobile/users/payment-methods`

### Owner
- `GET /api/mobile/owner/restaurant`
- `POST /api/mobile/owner/restaurant`
- `PUT /api/mobile/owner/restaurant`
- `GET /api/mobile/owner/foods`
- `POST /api/mobile/owner/foods`
- `PUT /api/mobile/owner/foods/{foodId}`
- `PATCH /api/mobile/owner/foods/{foodId}/availability`
- `DELETE /api/mobile/owner/foods/{foodId}`
- `GET /api/mobile/owner/orders`
- `PUT /api/mobile/owner/orders/{orderId}/status?status=`
- `GET /api/mobile/owner/reviews`
- `POST /api/mobile/owner/reviews/{reviewId}/reply`
- `GET /api/mobile/owner/dashboard`

### Super admin
- `GET /api/mobile/super-admin/dashboard`

## Notes
- Existing original endpoints remain available.
- `Review` now includes `ownerReply`.
- `Notification` now includes `title` and `type` for mobile UI mapping.
- CORS has been expanded for local web/mobile development ports.
- This was prepared to match frontend features with minimal future frontend service-layer changes.

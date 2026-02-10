package com.carrental.controller;

import com.carrental.config.JwtUtil;
import com.carrental.dto.CarResponse;
import com.carrental.entity.Car;
import com.carrental.entity.Favorite;
import com.carrental.entity.User;
import com.carrental.repository.CarRepository;
import com.carrental.repository.FavoriteRepository;
import com.carrental.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FavoriteController {
    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final JwtUtil jwtUtil;

    @GetMapping
    public ResponseEntity<?> getFavorites(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("message", "Authorization token required"));
            }

            Long userId;
            User user;
            try {
                String token = authHeader.substring(7);
                userId = jwtUtil.extractUserId(token);

                if (userId == null) {
                    return ResponseEntity.status(401).body(Map.of("message", "Invalid token"));
                }

                Optional<User> userOpt = userRepository.findById(userId);
                if (userOpt.isEmpty()) {
                    return ResponseEntity.status(404).body(Map.of("message", "User not found"));
                }

                user = userOpt.get();
            } catch (Exception e) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid or expired token"));
            }
            
            List<Favorite> favorites = favoriteRepository.findByUser(user);
            
            // Convert to CarResponse list
            List<CarResponse> cars = favorites.stream()
                    .map(favorite -> CarResponse.fromEntity(favorite.getCar()))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(cars);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Error fetching favorites: " + e.getMessage()));
        }
    }

    @PostMapping("/{carId}")
    public ResponseEntity<?> addFavorite(
            @PathVariable Long carId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("message", "Authorization token required"));
            }

            Long userId;
            User user;
            Car car;
            try {
                String token = authHeader.substring(7);
                userId = jwtUtil.extractUserId(token);

                if (userId == null) {
                    return ResponseEntity.status(401).body(Map.of("message", "Invalid token"));
                }

                Optional<User> userOpt = userRepository.findById(userId);
                if (userOpt.isEmpty()) {
                    return ResponseEntity.status(404).body(Map.of("message", "User not found"));
                }

                Optional<Car> carOpt = carRepository.findById(carId);
                if (carOpt.isEmpty()) {
                    return ResponseEntity.status(404).body(Map.of("message", "Car not found"));
                }

                user = userOpt.get();
                car = carOpt.get();
            } catch (Exception e) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid or expired token"));
            }

            // Check if already favorite
            if (favoriteRepository.existsByUserAndCar(user, car)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Car is already in favorites"));
            }

            Favorite favorite = new Favorite();
            favorite.setUser(user);
            favorite.setCar(car);
            favoriteRepository.save(favorite);

            return ResponseEntity.status(201).body(Map.of("message", "Car added to favorites"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Error adding favorite: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{carId}")
    public ResponseEntity<?> removeFavorite(
            @PathVariable Long carId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("message", "Authorization token required"));
            }

            Long userId;
            User user;
            Car car;
            try {
                String token = authHeader.substring(7);
                userId = jwtUtil.extractUserId(token);

                if (userId == null) {
                    return ResponseEntity.status(401).body(Map.of("message", "Invalid token"));
                }

                Optional<User> userOpt = userRepository.findById(userId);
                if (userOpt.isEmpty()) {
                    return ResponseEntity.status(404).body(Map.of("message", "User not found"));
                }

                Optional<Car> carOpt = carRepository.findById(carId);
                if (carOpt.isEmpty()) {
                    return ResponseEntity.status(404).body(Map.of("message", "Car not found"));
                }

                user = userOpt.get();
                car = carOpt.get();
            } catch (Exception e) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid or expired token"));
            }

            // Check if favorite exists
            Optional<Favorite> favoriteOpt = favoriteRepository.findByUserAndCar(user, car);
            if (favoriteOpt.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Car is not in favorites"));
            }

            // Delete the favorite using the entity
            favoriteRepository.delete(favoriteOpt.get());
            return ResponseEntity.ok(Map.of("message", "Car removed from favorites", "success", true));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "Error removing favorite: " + e.getMessage()));
        }
    }

    @GetMapping("/{carId}/check")
    public ResponseEntity<?> checkFavorite(
            @PathVariable Long carId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.ok(Map.of("isFavorite", false));
            }

            Long userId;
            User user;
            Car car;
            try {
                String token = authHeader.substring(7);
                userId = jwtUtil.extractUserId(token);

                if (userId == null) {
                    return ResponseEntity.ok(Map.of("isFavorite", false));
                }

                Optional<User> userOpt = userRepository.findById(userId);
                if (userOpt.isEmpty()) {
                    return ResponseEntity.ok(Map.of("isFavorite", false));
                }

                Optional<Car> carOpt = carRepository.findById(carId);
                if (carOpt.isEmpty()) {
                    return ResponseEntity.ok(Map.of("isFavorite", false));
                }

                user = userOpt.get();
                car = carOpt.get();
            } catch (Exception e) {
                // Invalid token or other error - return false
                return ResponseEntity.ok(Map.of("isFavorite", false));
            }
            
            boolean isFavorite = favoriteRepository.existsByUserAndCar(user, car);
            return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("isFavorite", false));
        }
    }
}

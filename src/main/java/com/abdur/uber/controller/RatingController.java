package com.abdur.uber.controller;

import com.abdur.uber.entity.TripRating;
import com.abdur.uber.payload.RatingPayload;
import com.abdur.uber.service.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping("/submit")
    public ResponseEntity<TripRating> submitRating(
            @Valid @RequestBody RatingPayload payload) {
        TripRating rating = ratingService.submitRating(payload);
        return new ResponseEntity<>(rating, HttpStatus.CREATED);
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TripRating>> getRatingsForAccount(
            @PathVariable String accountId) {
        List<TripRating> ratings = ratingService.getRatingsForAccount(accountId);
        return ResponseEntity.ok(ratings);
    }

    @GetMapping("/account/{accountId}/average")
    public ResponseEntity<Map<String, Object>> getAverageRating(
            @PathVariable String accountId) {
        double averageRating = ratingService.getAverageRatingForAccount(accountId);
        Map<String, Object> response = new HashMap<>();
        response.put("accountId", accountId);
        response.put("averageRating", averageRating);
        return ResponseEntity.ok(response);
    }
}

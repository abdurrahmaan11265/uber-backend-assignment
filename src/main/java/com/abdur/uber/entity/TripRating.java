package com.abdur.uber.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "trip_ratings")
public class TripRating {

    @Id
    private String ratingId;

    private String tripId;

    private String raterAccountId;

    private String ratedAccountId;

    private int starRating;

    private String feedbackComment;

    @CreatedDate
    private LocalDateTime submittedAt;
}

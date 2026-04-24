package com.example.opinion.controller;

import com.example.opinion.dto.AnalyzeRequest;
import com.example.opinion.dto.AnalyzeResponse;
import com.example.opinion.dto.ReviewPageResponse;
import com.example.opinion.service.ReviewService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/health")
    public String health() {
        return "ok";
    }

    @GetMapping("/reviews")
    public ReviewPageResponse reviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sentiment,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String shop,
            @RequestParam(required = false) String date) {
        return reviewService.getReviewPage(page, size, sentiment, district, shop, date);
    }

    @GetMapping("/districts")
    public List<String> districts() {
        return reviewService.getDistricts();
    }

    @GetMapping("/shops")
    public List<String> shops() {
        return reviewService.getShops();
    }

    @PostMapping("/analyze")
    public AnalyzeResponse analyze(@RequestBody AnalyzeRequest request) {
        return reviewService.analyze(request.getText(), request.getRating(), request.getDeliveryMinutes());
    }
}

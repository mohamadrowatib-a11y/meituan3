package com.example.opinion.controller;

import com.example.opinion.dto.DailyInsightResponse;
import com.example.opinion.dto.KeywordCount;
import com.example.opinion.dto.SummaryResponse;
import com.example.opinion.dto.TrendPoint;
import com.example.opinion.service.ReviewService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final ReviewService reviewService;

    public DashboardController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/summary")
    public SummaryResponse summary() {
        return reviewService.getSummary();
    }

    @GetMapping("/trends")
    public List<TrendPoint> trends() {
        return reviewService.getTrends();
    }

    @GetMapping("/keywords")
    public List<KeywordCount> keywords() {
        return reviewService.getKeywords();
    }

    @GetMapping("/daily-insight")
    public DailyInsightResponse dailyInsight(@RequestParam String date) {
        return reviewService.getDailyInsight(date);
    }

    @GetMapping("/dates")
    public List<String> dates() {
        return reviewService.getDates();
    }
}

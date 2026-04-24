package com.example.opinion.service;

import com.example.opinion.dto.*;
import com.example.opinion.model.ReviewRecord;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final SentimentAnalyzer sentimentAnalyzer;
    private final List<ReviewRecord> reviews = new ArrayList<>();

    public ReviewService(SentimentAnalyzer sentimentAnalyzer) {
        this.sentimentAnalyzer = sentimentAnalyzer;
    }

    @PostConstruct
    public void init() {
        loadFromCsv();
    }

    private void loadFromCsv() {
        try {
            ClassPathResource resource = new ClassPathResource("data/meituan_reviews_demo_large.csv");
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                String line = reader.readLine();
                while ((line = reader.readLine()) != null) {
                    String[] arr = parseCsvLine(line);
                    if (arr.length < 7) continue;

                    long id = Long.parseLong(arr[0].replace("\ufeff", ""));
                    String shopName = arr[1];
                    String district = arr[2];
                    String orderDate = arr[3];
                    int rating = Integer.parseInt(arr[4]);
                    int deliveryMinutes = Integer.parseInt(arr[5]);
                    String reviewText = arr[6];

                    double score = sentimentAnalyzer.score(reviewText, rating, deliveryMinutes);
                    String sentiment = sentimentAnalyzer.label(score);
                    List<String> reasonTags = sentimentAnalyzer.detectReasonTags(reviewText);

                    reviews.add(new ReviewRecord(id, shopName, district, orderDate, rating, deliveryMinutes,
                            reviewText, sentiment, score, reasonTags));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("CSV 数据加载失败: " + e.getMessage(), e);
        }
    }

    private String[] parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                inQuotes = !inQuotes;
            } else if (ch == ',' && !inQuotes) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        values.add(current.toString());
        return values.stream().map(String::trim).toArray(String[]::new);
    }

    public SummaryResponse getSummary() {
        int positive = 0;
        int neutral = 0;
        int negative = 0;

        Map<String, int[]> shopStats = new HashMap<>();
        for (ReviewRecord review : reviews) {
            shopStats.putIfAbsent(review.getShopName(), new int[]{0, 0});
            shopStats.get(review.getShopName())[1]++;
            switch (review.getSentiment()) {
                case "积极" -> positive++;
                case "中性" -> neutral++;
                case "消极" -> {
                    negative++;
                    shopStats.get(review.getShopName())[0]++;
                }
            }
        }

        String topRiskShop = "暂无";
        double topRiskRatio = 0.0;
        int topNegativeCount = -1;
        for (Map.Entry<String, int[]> entry : shopStats.entrySet()) {
            int negCount = entry.getValue()[0];
            int totalCount = entry.getValue()[1];
            double ratio = totalCount == 0 ? 0 : round((double) negCount * 100.0 / totalCount);
            if (negCount > topNegativeCount || (negCount == topNegativeCount && ratio > topRiskRatio)) {
                topNegativeCount = negCount;
                topRiskShop = entry.getKey();
                topRiskRatio = ratio;
            }
        }

        double negativeRatio = reviews.isEmpty() ? 0 : round((double) negative * 100.0 / reviews.size());
        String warningLevel = negativeRatio >= 35 ? "高" : (negativeRatio >= 20 ? "中" : "低");

        return new SummaryResponse(reviews.size(), positive, neutral, negative, negativeRatio, warningLevel, topRiskShop, topRiskRatio);
    }

    public List<TrendPoint> getTrends() {
        Map<String, TrendPoint> map = new TreeMap<>();
        for (ReviewRecord review : reviews) {
            map.putIfAbsent(review.getOrderDate(), new TrendPoint(review.getOrderDate(), 0, 0, 0));
            TrendPoint point = map.get(review.getOrderDate());
            switch (review.getSentiment()) {
                case "积极" -> point.setPositive(point.getPositive() + 1);
                case "中性" -> point.setNeutral(point.getNeutral() + 1);
                case "消极" -> point.setNegative(point.getNegative() + 1);
            }
        }
        return new ArrayList<>(map.values());
    }

    public List<KeywordCount> getKeywords() {
        Map<String, Integer> counter = new LinkedHashMap<>();
        for (ReviewRecord review : reviews) {
            if (!"消极".equals(review.getSentiment())) continue;
            for (String tag : review.getReasonTags()) {
                counter.put(tag, counter.getOrDefault(tag, 0) + 1);
            }
        }
        return counter.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .map(e -> new KeywordCount(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    public ReviewPageResponse getReviewPage(int page, int size, String sentiment, String district, String shop, String date) {
        List<ReviewRecord> filtered = reviews.stream()
                .filter(r -> sentiment == null || sentiment.isBlank() || sentiment.equals(r.getSentiment()))
                .filter(r -> district == null || district.isBlank() || district.equals(r.getDistrict()))
                .filter(r -> shop == null || shop.isBlank() || shop.equals(r.getShopName()))
                .filter(r -> date == null || date.isBlank() || date.equals(r.getOrderDate()))
                .sorted(Comparator.comparing(ReviewRecord::getOrderDate).reversed().thenComparing(ReviewRecord::getId).reversed())
                .collect(Collectors.toList());

        long total = filtered.size();
        int totalPages = (int) Math.ceil(total / (double) size);
        int from = Math.min(page * size, filtered.size());
        int to = Math.min(from + size, filtered.size());
        List<ReviewRecord> pageData = filtered.subList(from, to);

        return new ReviewPageResponse(pageData, page, size, total, totalPages);
    }

    public AnalyzeResponse analyze(String text, int rating, int deliveryMinutes) {
        double score = sentimentAnalyzer.score(text, rating, deliveryMinutes);
        String label = sentimentAnalyzer.label(score);
        List<String> reasons = sentimentAnalyzer.detectReasonTags(text);
        String advice = sentimentAnalyzer.advice(label, reasons);
        return new AnalyzeResponse(label, score, reasons, advice);
    }

    public List<String> getDistricts() {
        return reviews.stream().map(ReviewRecord::getDistrict).distinct().sorted().collect(Collectors.toList());
    }

    public List<String> getShops() {
        return reviews.stream().map(ReviewRecord::getShopName).distinct().sorted().collect(Collectors.toList());
    }

    public List<String> getDates() {
        return reviews.stream().map(ReviewRecord::getOrderDate).distinct().sorted().collect(Collectors.toList());
    }

    public DailyInsightResponse getDailyInsight(String dateText) {
        DailyInsightResponse response = new DailyInsightResponse();
        response.setDate(dateText);

        List<ReviewRecord> dayReviews = reviews.stream()
                .filter(r -> dateText.equals(r.getOrderDate()))
                .sorted(Comparator.comparing(ReviewRecord::getId))
                .collect(Collectors.toList());

        List<ReviewRecord> negativeReviews = dayReviews.stream()
                .filter(r -> "消极".equals(r.getSentiment()))
                .collect(Collectors.toList());

        response.setTotalReviews(dayReviews.size());
        response.setNegativeReviewsCount(negativeReviews.size());
        response.setNegativeRatio(dayReviews.isEmpty() ? 0 : round((double) negativeReviews.size() * 100.0 / dayReviews.size()));
        response.setNegativeReviews(negativeReviews);

        LocalDate date = LocalDate.parse(dateText);
        String previousDate = date.minusDays(1).toString();
        List<ReviewRecord> prevReviews = reviews.stream()
                .filter(r -> previousDate.equals(r.getOrderDate()))
                .collect(Collectors.toList());
        List<ReviewRecord> prevNegative = prevReviews.stream()
                .filter(r -> "消极".equals(r.getSentiment()))
                .collect(Collectors.toList());

        double averageDailyNegative = getTrends().stream().mapToInt(TrendPoint::getNegative).average().orElse(0);
        String trendDirection = negativeReviews.size() > prevNegative.size() ? "较前一日上升" :
                (negativeReviews.size() < prevNegative.size() ? "较前一日下降" : "与前一日持平");

        response.setCompare(new DailyCompareSummary(
                negativeReviews.size(),
                prevNegative.size(),
                dayReviews.isEmpty() ? 0 : round((double) negativeReviews.size() * 100.0 / dayReviews.size()),
                prevReviews.isEmpty() ? 0 : round((double) prevNegative.size() * 100.0 / prevReviews.size()),
                round(averageDailyNegative),
                trendDirection
        ));

        response.setReasonCards(buildReasonCards(negativeReviews));
        response.setShopRiskRanking(buildShopRanking(dayReviews));
        if (!response.getShopRiskRanking().isEmpty()) {
            response.setFocusShop(response.getShopRiskRanking().get(0));
        }

        response.setSuggestions(buildSuggestions(response));
        return response;
    }

    private List<ReasonCard> buildReasonCards(List<ReviewRecord> negativeReviews) {
        Map<String, Integer> counter = new LinkedHashMap<>();
        Map<String, String> sampleMap = new HashMap<>();

        for (ReviewRecord review : negativeReviews) {
            for (String reason : review.getReasonTags()) {
                counter.put(reason, counter.getOrDefault(reason, 0) + 1);
                sampleMap.putIfAbsent(reason, review.getReviewText());
            }
        }

        int total = negativeReviews.size();
        return counter.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .map(e -> new ReasonCard(
                        e.getKey(),
                        e.getValue(),
                        total == 0 ? "0%" : round((double) e.getValue() * 100.0 / total) + "%",
                        sampleMap.getOrDefault(e.getKey(), "")
                ))
                .collect(Collectors.toList());
    }

    private List<ShopRiskItem> buildShopRanking(List<ReviewRecord> dayReviews) {
        Map<String, List<ReviewRecord>> byShop = dayReviews.stream()
                .collect(Collectors.groupingBy(ReviewRecord::getShopName));

        List<ShopRiskItem> ranking = new ArrayList<>();
        for (Map.Entry<String, List<ReviewRecord>> entry : byShop.entrySet()) {
            List<ReviewRecord> shopReviews = entry.getValue();
            List<ReviewRecord> negative = shopReviews.stream()
                    .filter(r -> "消极".equals(r.getSentiment()))
                    .collect(Collectors.toList());
            if (negative.isEmpty()) {
                continue;
            }

            Map<String, Integer> reasonCounter = new HashMap<>();
            for (ReviewRecord review : negative) {
                for (String tag : review.getReasonTags()) {
                    reasonCounter.put(tag, reasonCounter.getOrDefault(tag, 0) + 1);
                }
            }

            String mainReason = reasonCounter.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("原因待分析");

            ranking.add(new ShopRiskItem(
                    entry.getKey(),
                    negative.size(),
                    shopReviews.size(),
                    round((double) negative.size() * 100.0 / shopReviews.size()),
                    mainReason
            ));
        }

        ranking.sort((a, b) -> {
            if (b.getNegativeCount() != a.getNegativeCount()) {
                return Integer.compare(b.getNegativeCount(), a.getNegativeCount());
            }
            return Double.compare(b.getNegativeRatio(), a.getNegativeRatio());
        });
        return ranking;
    }

    private List<String> buildSuggestions(DailyInsightResponse response) {
        List<String> suggestions = new ArrayList<>();
        DailyCompareSummary compare = response.getCompare();

        if (compare.getCurrentNegativeCount() > compare.getPreviousNegativeCount()) {
            suggestions.add("当日负面评论数量较前一日上升，建议优先复盘高峰时段出餐与配送链路。");
        } else {
            suggestions.add("当日负面评论未继续扩大，可结合趋势继续观察次日变化。");
        }

        ShopRiskItem focusShop = response.getFocusShop();
        if (focusShop != null) {
            suggestions.add("重点关注商家“" + focusShop.getShopName() + "”，其当日负面占比为 " + focusShop.getNegativeRatio() + "%，主要问题为“" + focusShop.getMainReason() + "”。");
        }

        if (!response.getReasonCards().isEmpty()) {
            String topReason = response.getReasonCards().get(0).getReason();
            if ("配送过慢".equals(topReason) || "饭菜变凉".equals(topReason)) {
                suggestions.add("建议增加高峰期骑手调度和保温措施，降低“配送过慢/饭菜变凉”问题。");
            } else if ("漏送错送".equals(topReason) || "包装破损".equals(topReason)) {
                suggestions.add("建议在出餐口增加二次复核，减少漏送、破损等履约问题。");
            } else {
                suggestions.add("建议从菜品标准化和门店操作流程入手，提升整体口碑稳定性。");
            }
        }

        return suggestions;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

package com.example.opinion.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SentimentAnalyzer {

    private final Map<String, Double> positivePatterns = Map.ofEntries(
            Map.entry("非常满意", 2.8),
            Map.entry("很满意", 2.4),
            Map.entry("特别喜欢", 2.3),
            Map.entry("推荐", 1.8),
            Map.entry("回购", 1.8),
            Map.entry("好吃", 1.8),
            Map.entry("不错", 1.3),
            Map.entry("分量足", 1.6),
            Map.entry("新鲜", 1.5),
            Map.entry("热乎", 1.5),
            Map.entry("准时", 1.3),
            Map.entry("很快", 1.3),
            Map.entry("包装好", 1.2),
            Map.entry("服务好", 1.2),
            Map.entry("实惠", 1.0),
            Map.entry("优秀", 1.5),
            Map.entry("靠谱", 1.2),
            Map.entry("赞", 1.0),
            Map.entry("满意", 1.2)
    );

    private final Map<String, Double> negativePatterns = Map.ofEntries(
            Map.entry("饭都凉了", -3.4),
            Map.entry("凉了", -2.5),
            Map.entry("冷了", -2.2),
            Map.entry("送得太慢", -3.0),
            Map.entry("太慢", -2.4),
            Map.entry("很慢", -1.9),
            Map.entry("慢", -1.2),
            Map.entry("漏送", -2.8),
            Map.entry("包装破了", -2.6),
            Map.entry("包装破", -2.2),
            Map.entry("不新鲜", -2.4),
            Map.entry("难吃", -2.6),
            Map.entry("不好吃", -2.4),
            Map.entry("很差", -2.6),
            Map.entry("差评", -2.2),
            Map.entry("失望", -1.8),
            Map.entry("油腻", -1.3),
            Map.entry("太咸", -1.3),
            Map.entry("取消", -1.5),
            Map.entry("晚", -0.8),
            Map.entry("一般", -0.2),
            Map.entry("差", -1.1)
    );

    private final Map<String, List<String>> reasonDictionary = new LinkedHashMap<>();

    public SentimentAnalyzer() {
        reasonDictionary.put("配送过慢", List.of("送得太慢", "配送太晚", "配送超时", "太慢", "很慢", "慢", "晚"));
        reasonDictionary.put("饭菜变凉", List.of("饭都凉了", "凉了", "冷了", "不热", "拌饭都冷了"));
        reasonDictionary.put("漏送错送", List.of("漏送", "漏送鸡蛋", "漏送泡菜", "漏送饮料"));
        reasonDictionary.put("包装破损", List.of("包装破", "包装破了", "包装破损", "撒出来了"));
        reasonDictionary.put("口味不佳", List.of("难吃", "不好吃", "口味不好", "太咸", "油腻", "一般"));
        reasonDictionary.put("菜品不新鲜", List.of("不新鲜", "不新鲜了"));
        reasonDictionary.put("服务体验差", List.of("失望", "很差", "差评", "不满意", "体验很差"));
    }

    public double score(String text, int rating, int deliveryMinutes) {
        String safeText = normalize(text);
        double score = 0.0;

        for (Map.Entry<String, Double> entry : positivePatterns.entrySet()) {
            if (safeText.contains(entry.getKey())) {
                score += entry.getValue();
            }
        }
        for (Map.Entry<String, Double> entry : negativePatterns.entrySet()) {
            if (safeText.contains(entry.getKey())) {
                score += entry.getValue();
            }
        }

        if (rating >= 5) score += 0.6;
        else if (rating == 4) score += 0.2;
        else if (rating == 2) score -= 0.8;
        else if (rating <= 1) score -= 1.4;

        if (deliveryMinutes <= 25) score += 0.3;
        else if (deliveryMinutes >= 45 && deliveryMinutes < 60) score -= 0.4;
        else if (deliveryMinutes >= 60) score -= 0.9;

        if (safeText.contains("但是") || safeText.contains("不过")) {
            score -= 0.2;
        }

        if (containsAny(safeText, List.of("饭都凉了", "漏送", "包装破", "难吃", "很差", "不新鲜"))) {
            score = Math.min(score, -1.0);
        }
        if (containsAny(safeText, List.of("非常满意", "很满意", "特别喜欢", "推荐", "回购", "好吃")) 
            && !containsAny(safeText, List.of("饭都凉了", "漏送", "包装破", "难吃", "很差", "不新鲜"))) {
            score = Math.max(score, 1.2);
        }

        return round(score);
    }

    public String label(double score) {
        if (score >= 1.0) return "积极";
        if (score <= -0.8) return "消极";
        return "中性";
    }

    public List<String> detectReasonTags(String text) {
        String safeText = normalize(text);
        List<String> tags = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : reasonDictionary.entrySet()) {
            if (containsAny(safeText, entry.getValue())) {
                tags.add(entry.getKey());
            }
        }
        if (tags.isEmpty() && safeText.contains("一般")) {
            tags.add("口味不佳");
        }
        return tags;
    }

    public String advice(String label, List<String> reasonTags) {
        if ("积极".equals(label)) {
            return "整体口碑良好，建议持续跟踪高频好评词并用于运营宣传。";
        }
        if ("中性".equals(label)) {
            return "舆情较平稳，建议继续积累样本并观察波动。";
        }

        if (reasonTags.contains("配送过慢") || reasonTags.contains("饭菜变凉")) {
            return "建议优化高峰期配送调度，控制出餐与配送链路时长。";
        }
        if (reasonTags.contains("漏送错送") || reasonTags.contains("包装破损")) {
            return "建议强化打包复核与出餐交接流程，降低漏送和破损。";
        }
        if (reasonTags.contains("口味不佳") || reasonTags.contains("菜品不新鲜")) {
            return "建议复盘菜品标准化和保温环节，提升稳定性。";
        }
        return "建议重点复盘配送、包装和菜品稳定性，并及时处理差评。";
    }

    public String mainReason(List<String> reasons) {
        if (reasons == null || reasons.isEmpty()) {
            return "原因待分析";
        }
        return reasons.get(0);
    }

    private boolean containsAny(String text, List<String> words) {
        for (String word : words) {
            if (text.contains(word)) return true;
        }
        return false;
    }

    private String normalize(String text) {
        if (text == null) return "";
        return text.replace("，", "")
                .replace("。", "")
                .replace("！", "")
                .replace("？", "")
                .replace("、", "")
                .replace(" ", "")
                .trim();
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

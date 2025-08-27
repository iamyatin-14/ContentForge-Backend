package com.contentforge.backend.controller;

import com.contentforge.backend.model.Insight;
import com.contentforge.backend.service.InsightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/insights")
public class InsightController {
    @Autowired
    private InsightService insightService;

    @GetMapping
    public List<Insight> getAllInsights() {
        return insightService.getAllInsights();
    }

    @GetMapping("/{id}")
    public Optional<Insight> getInsightById(@PathVariable Long id) {
        return insightService.getInsightById(id);
    }

    @GetMapping("/post/{postId}")
    public List<Insight> getInsightsByPostId(@PathVariable Long postId) {
        return insightService.getInsightsByPostId(postId);
    }

    @PostMapping
    public Insight createInsight(@RequestBody Insight insight) {
        return insightService.saveInsight(insight);
    }

    @DeleteMapping("/{id}")
    public void deleteInsight(@PathVariable Long id) {
        insightService.deleteInsight(id);
    }
}

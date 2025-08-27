package com.contentforge.backend.service;

import com.contentforge.backend.model.Insight;
import com.contentforge.backend.repository.InsightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InsightService {
    @Autowired
    private InsightRepository insightRepository;

    public List<Insight> getAllInsights() {
        return insightRepository.findAll();
    }

    public Optional<Insight> getInsightById(Long id) {
        return insightRepository.findById(id);
    }

    public List<Insight> getInsightsByPostId(Long postId) {
        return insightRepository.findByPostId(postId);
    }

    public Insight saveInsight(Insight insight) {
        return insightRepository.save(insight);
    }

    public void deleteInsight(Long id) {
        insightRepository.deleteById(id);
    }

    public void deleteInsightsByPostId(Long postId) {
        List<Insight> insights = insightRepository.findByPostId(postId);
        insightRepository.deleteAll(insights);
    }
}

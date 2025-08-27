package com.contentforge.backend.repository;

import com.contentforge.backend.model.Insight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InsightRepository extends JpaRepository<Insight, Long> {
    List<Insight> findByPostId(Long postId);
}

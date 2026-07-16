package com.swiggy.discover.repository;

import com.swiggy.discover.model.ReviewInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewInsightRepository extends JpaRepository<ReviewInsight, Long> {
    List<ReviewInsight> findByReportId(Long reportId);
}

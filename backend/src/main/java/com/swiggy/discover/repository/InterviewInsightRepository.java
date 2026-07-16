package com.swiggy.discover.repository;

import com.swiggy.discover.model.InterviewInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InterviewInsightRepository extends JpaRepository<InterviewInsight, Long> {
}

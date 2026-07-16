package com.swiggy.discover.repository;

import com.swiggy.discover.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByIsProcessedFalse();
    List<Review> findBySource(String source);
    long countBySource(String source);
}

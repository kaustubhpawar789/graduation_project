package com.swiggy.discover.repository;

import com.swiggy.discover.model.ReviewSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewSourceRepository extends JpaRepository<ReviewSource, Long> {
}

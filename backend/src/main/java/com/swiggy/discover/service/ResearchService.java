package com.swiggy.discover.service;

import com.swiggy.discover.model.Interview;
import com.swiggy.discover.model.InterviewInsight;
import com.swiggy.discover.repository.InterviewInsightRepository;
import com.swiggy.discover.repository.InterviewRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResearchService {

    private final InterviewRepository interviewRepository;
    private final InterviewInsightRepository insightRepository;

    public ResearchService(InterviewRepository interviewRepository, InterviewInsightRepository insightRepository) {
        this.interviewRepository = interviewRepository;
        this.insightRepository = insightRepository;
    }

    public List<Interview> getAllInterviews() {
        return interviewRepository.findAll();
    }

    public Map<String, Object> getInterviewDetails(Long id) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Interview not found"));
        
        List<InterviewInsight> insights = insightRepository.findAll().stream()
                .filter(i -> i.getInterviewId().equals(id))
                .toList();

        Map<String, Object> result = new HashMap<>();
        result.put("interview", interview);
        result.put("insights", insights);
        return result;
    }

    public List<InterviewInsight> getAllInsights() {
        return insightRepository.findAll();
    }
}

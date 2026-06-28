package org.example.service;

import org.example.domain.Job;
import org.example.repository.JobRepository;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;

@Service
public class MatchingService {
    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    public MatchingService(UserRepository userRepository, JobRepository jobRepository) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
    }

    public List<Job> getSuggestions(String userName) {
        return userRepository.findByName(userName)
                .map(user -> jobRepository.findAll().stream()
                        .map(job -> new MatchResult(job, user.calculateMatchingScore(job)))
                        .filter(m -> m.score > 0)
                        .sorted(Comparator.comparingDouble(MatchResult::score).reversed())
                        .limit(2)
                        .map(MatchResult::job)
                        .toList())
                .orElse(List.of());
    }

    private record MatchResult(Job job, double score) {}
}
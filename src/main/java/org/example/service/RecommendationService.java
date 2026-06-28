package org.example.service;

import org.example.domain.Job;
import org.example.domain.User;
import org.example.repository.JobRepository;
import org.example.repository.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;

@Service
public class RecommendationService {
    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    public RecommendationService(UserRepository userRepository, JobRepository jobRepository) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
    }

    @Scheduled(fixedRate = 60000)
    public void runSearch() {
        var users = userRepository.findAll();
        var jobs = jobRepository.findAll();

        if (users.isEmpty() || jobs.isEmpty()) return;

        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        out.println("\n--- [Background search Spring] ---");

        for (User user : users) {
            record MatchResult(Job job, double score) {}
            jobs.stream()
                    .map(job -> new MatchResult(job, user.calculateMatchingScore(job)))
                    .filter(m -> m.score() > 0)
                    .max(Comparator.comparingDouble(MatchResult::score))
                    .ifPresent(best -> out.printf("%s, best: %s%n", user.name(), best.job().title()));
        }
        out.print("> ");
    }
}

package org.example.service;

import org.example.domain.Job;
import org.example.domain.User;
import org.example.repository.JobRepository;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatService {
    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    public StatService(UserRepository userRepository, JobRepository jobRepository) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
    }

    public List<Job> getJobsByExp(int minExp) {
        return jobRepository.findAll().stream()
                .filter(job -> job.requiredExp() >= minExp)
                .sorted(Comparator.comparing(Job::title))
                .toList();
    }

    public List<String> getTopSkills(int n) {
        return userRepository.findAll().stream()
                .flatMap(u -> u.skills().stream())
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry::getKey))
                .limit(n)
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }

    public List<User> getUsersByMatch(int minMatches) {
        return userRepository.findAll().stream()
                .filter(u -> jobRepository.findAll().stream()
                        .filter(j -> u.calculateMatchingScore(j) > 0)
                        .count() >= minMatches)
                .toList();
    }
}

package org.example.domain;

import java.util.Set;

public record User(String name, Set<String> skills, int exp) {
    public double calculateMatchingScore(Job job) {
        long matches = skills.stream()
                .filter(skill -> job.tags().contains(skill))
                .count();
        double score = (double) matches;
        if (this.exp < job.requiredExp()) {
            score /= 2.0;
        }
        return score;
    }

    @Override
    public String toString() {
        return name + " " + String.join(",", skills) + " " + exp;
    }
}

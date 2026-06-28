package org.example.domain;

import java.util.Set;

public record Job(String title, String company, Set<String> tags, int requiredExp) {
    @Override
    public String toString() {
        return title + " at " + company;
    }
}

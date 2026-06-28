package org.example.repository;

import org.example.domain.Job;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Repository
public class JobRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JobRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void save(Job job) {
        // 1. Очищаем старые данные вакансии и её тегов
        jdbcTemplate.update("DELETE FROM job_tags WHERE job_title = :title", Map.of("title", job.title()));
        jdbcTemplate.update("DELETE FROM jobs WHERE title = :title", Map.of("title", job.title()));

        // 2. Вставляем вакансию
        String jobSql = "INSERT INTO jobs (title, company, required_exp) VALUES (:title, :company, :exp)";
        jdbcTemplate.update(jobSql, Map.of(
                "title", job.title(),
                "company", job.company(),
                "exp", job.requiredExp()
        ));

        // 3. Вставляем теги
        if (job.tags() != null && !job.tags().isEmpty()) {
            String tagSql = "INSERT INTO job_tags (job_title, tag) VALUES (:title, :tag)";
            for (String tag : job.tags()) {
                jdbcTemplate.update(tagSql, Map.of("title", job.title(), "tag", tag));
            }
        }
    }

    public Collection<Job> findAll() {
        String sql = "SELECT j.title, j.company, j.required_exp, t.tag FROM jobs j " +
                "LEFT JOIN job_tags t ON j.title = t.job_title";

        Map<String, Job> jobMap = new HashMap<>();
        jdbcTemplate.query(sql, rs -> {
            String title = rs.getString("title");
            String company = rs.getString("company");
            int exp = rs.getInt("required_exp");
            String tag = rs.getString("tag");

            Job job = jobMap.computeIfAbsent(title, k -> new Job(k, company, new HashSet<>(), exp));
            if (tag != null) {
                job.tags().add(tag);
            }
        });
        return jobMap.values();
    }
}
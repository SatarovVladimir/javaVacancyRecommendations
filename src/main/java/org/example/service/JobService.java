package org.example.service;

import org.example.domain.Job;
import org.example.repository.JobRepository;
import org.springframework.stereotype.Service;
import java.util.Collection;

@Service
public class JobService {
    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public void create(Job job) {
        jobRepository.save(job);
    }

    public Collection<Job> getAll() {
        return jobRepository.findAll();
    }
}

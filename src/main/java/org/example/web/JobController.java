package org.example.web;

import org.example.domain.Job;
import org.example.service.JobService;
import org.springframework.web.bind.annotation.*;
import java.util.Collection;

@RestController
@RequestMapping("/jobs")
public class JobController {
    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    public void addJob(@RequestBody Job job) {
        jobService.create(job);
    }

    @GetMapping
    public Collection<Job> listJobs() {
        return jobService.getAll();
    }
}

package org.example.web;

import org.example.domain.Job;
import org.example.domain.User;
import org.example.service.StatService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/stat")
public class StatController {
    private final StatService statService;

    public StatController(StatService statService) {
        this.statService = statService;
    }

    @GetMapping("/exp")
    public List<Job> getJobsByExp(@RequestParam int minExp) {
        return statService.getJobsByExp(minExp);
    }

    @GetMapping("/top-skills")
    public List<String> getTopSkills(@RequestParam int n) {
        return statService.getTopSkills(n);
    }

    @GetMapping("/match")
    public List<User> getUsersByMatch(@RequestParam int minMatches) {
        return statService.getUsersByMatch(minMatches);
    }
}
package org.example.web;

import org.example.domain.Job;
import org.example.service.MatchingService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/suggest")
public class SuggestController {
    private final MatchingService matchingService;

    public SuggestController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @GetMapping("/{userName}")
    public List<Job> suggest(@PathVariable String userName) {
        return matchingService.getSuggestions(userName);
    }
}
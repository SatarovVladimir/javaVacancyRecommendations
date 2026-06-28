package org.example;

import org.example.domain.Job;
import org.example.domain.User;
import org.example.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.*;
import java.util.stream.Collectors;

@SpringBootApplication
@EnableScheduling
public class Main implements CommandLineRunner {

    private final UserService userService;
    private final JobService jobService;
    private final StatService statService;
    private final FileService fileService;
    private final MatchingService matchingService;

    // Внедряем все сервисы через конструктор
    public Main(UserService userService,
                JobService jobService,
                StatService statService,
                FileService fileService,
                MatchingService matchingService) {
        this.userService = userService;
        this.jobService = jobService;
        this.statService = statService;
        this.fileService = fileService;
        this.matchingService = matchingService;
    }

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Override
    public void run(String... args) {
        loadInitialData();
        System.out.println("\n--- Job Matching System Started ---");
        System.out.println("Spring Boot is running. CLI is ready for commands.");

        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            System.out.print("> ");
            String line = scanner.nextLine();
            if (line == null || line.isBlank()) continue;
            if (line.equals("exit")) break;

            String[] parts = line.split("\\s+");
            String command = parts[0];

            try {
                switch (command) {
                    case "user" -> {
                        addUser(parts);
                        fileService.saveCommand(line);
                        System.out.println("User added.");
                    }
                    case "job" -> {
                        addJob(parts);
                        fileService.saveCommand(line);
                        System.out.println("Job added.");
                    }
                    case "user-list" -> userService.getAll().forEach(System.out::println);
                    case "job-list" -> jobService.getAll().forEach(System.out::println);
                    case "history" -> fileService.getHistory().forEach(System.out::println);
                    case "suggest" -> handleSuggestCommand(parts);
                    case "stat" -> handleStatCommand(parts);
                    default -> System.out.println("Unknown command.");
                }
            } catch (Exception e) {
                System.out.println("Error processing command: " + e.getMessage());
            }
        }
        System.out.println("Exiting application...");
        System.exit(0);
    }

    // Логика персональных рекомендаций вынесена в MatchingService
    private void handleSuggestCommand(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: suggest <username>");
            return;
        }
        List<Job> suggestions = matchingService.getSuggestions(parts[1]);
        if (suggestions.isEmpty()) {
            System.out.println("No matching jobs found for user: " + parts[1]);
        } else {
            System.out.println("Top suggestions for " + parts[1] + ":");
            suggestions.forEach(System.out::println);
        }
    }

    // Логика статистики вынесена в StatService
    private void handleStatCommand(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Usage: stat --exp <val> | stat --top-skills <val> | stat --match <val>");
            return;
        }
        String flag = parts[1];
        int val = Integer.parseInt(parts[2]);

        switch (flag) {
            case "--exp" -> statService.getJobsByExp(val).forEach(System.out::println);
            case "--top-skills" -> statService.getTopSkills(val).forEach(System.out::println);
            case "--match" -> statService.getUsersByMatch(val).forEach(System.out::println);
            default -> System.out.println("Unknown flag: " + flag);
        }
    }

    private void loadInitialData() {
        fileService.getHistory().forEach(line -> {
            String[] parts = line.split("\\s+");
            if (parts.length > 1) {
                if (parts[0].equals("user")) addUser(parts);
                else if (parts[0].equals("job")) addJob(parts);
            }
        });
    }

    private void addUser(String[] parts) {
        Map<String, String> args = parseArgs(parts);
        User user = new User(
                parts[1],
                parseTags(args.get("skills")),
                Integer.parseInt(args.getOrDefault("exp", "0"))
        );
        userService.create(user);
    }

    private void addJob(String[] parts) {
        Map<String, String> args = parseArgs(parts);
        Job job = new Job(
                parts[1],
                args.get("company"),
                parseTags(args.get("tags")),
                Integer.parseInt(args.getOrDefault("exp", "0"))
        );
        jobService.create(job);
    }

    private Map<String, String> parseArgs(String[] parts) {
        Map<String, String> map = new HashMap<>();
        for (String p : parts) if (p.startsWith("--")) {
            String[] kv = p.substring(2).split("=", 2);
            if (kv.length == 2) map.put(kv[0], kv[1]);
        }
        return map;
    }

    private Set<String> parseTags(String raw) {
        if (raw == null || raw.isEmpty()) return Collections.emptySet();
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());
    }
}
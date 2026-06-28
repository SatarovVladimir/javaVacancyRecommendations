package org.example.service;

import org.example.domain.Job;
import org.example.domain.User;
import org.example.repository.JobRepository;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
@Testcontainers // 1. Возвращаем аннотацию Testcontainers
public class SuggestServiceIntegrationTest {

    // 2. Возвращаем сам контейнер PostgreSQL
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // 3. Возвращаем оригинальные настройки подключения к Docker-контейнеру
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @Autowired
    private MatchingService matchingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Test
    void integrationSuggestTest() {
        // 1. Подготавливаем реальные данные и сохраняем их в БД через репозитории
        User user1 = new User("Alex", Set.of("Java", "Spring"), 5);
        User user2 = new User("Maria", Set.of("Python"), 2);

        userRepository.save(user1);
        userRepository.save(user2);

        Job job1 = new Job("Senior Java Developer", "Sber", Set.of("Java", "Spring"), 4);
        Job job2 = new Job("Python Analyst", "Yandex", Set.of("Python"), 1);
        Job job3 = new Job("C++ Engineer", "MailRu", Set.of("C++"), 5);

        jobRepository.save(job1);
        jobRepository.save(job2);
        jobRepository.save(job3);

        // 2. Вызываем метод сервиса для Алекса
        List<Job> alexSuggestions = matchingService.getSuggestions("Alex");

        // 3. Проверяем результаты
        assertFalse(alexSuggestions.isEmpty(), "Список рекомендаций для Алекса не должен быть пустым");
        assertEquals(1, alexSuggestions.size());
        assertEquals("Senior Java Developer", alexSuggestions.getFirst().title());
        assertEquals("Sber", alexSuggestions.getFirst().company());

        // 4. Вызываем метод для Марии
        List<Job> mariaSuggestions = matchingService.getSuggestions("Maria");
        assertEquals(1, mariaSuggestions.size());
        assertEquals("Python Analyst", mariaSuggestions.getFirst().title());
    }
}
package org.example.service;

import org.example.domain.Job;
import org.example.domain.User;
import org.example.repository.JobRepository;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SuggestServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JobRepository jobRepository;

    @InjectMocks
    private MatchingService matchingService;

    @Test
    void suggestTest() {
        // Обычный сценарий: 1 юзер, несколько вакансий (одна подходит, одна нет)
        User user = new User("Ivan", Set.of("Java", "SQL"), 3);
        Job matchingJob = new Job("Java Developer", "Sber", Set.of("Java"), 2);
        Job nonMatchingJob = new Job("Python Developer", "Yandex", Set.of("Python"), 2);

        when(userRepository.findByName("Ivan")).thenReturn(Optional.of(user));
        when(jobRepository.findAll()).thenReturn(List.of(matchingJob, nonMatchingJob));

        List<Job> result = matchingService.getSuggestions("Ivan");

        assertEquals(1, result.size());
        assertEquals("Java Developer", result.get(0).title());
        verify(userRepository, times(1)).findByName("Ivan");
        verify(jobRepository, times(1)).findAll();
    }

    @Test
    void emptyVacanciesTest() {
        // Сценарий: вакансий в системе нет вообще
        User user = new User("Ivan", Set.of("Java"), 3);

        when(userRepository.findByName("Ivan")).thenReturn(Optional.of(user));
        when(jobRepository.findAll()).thenReturn(Collections.emptyList());

        List<Job> result = matchingService.getSuggestions("Ivan");

        assertTrue(result.isEmpty());
    }

    @Test
    void singleVacancyTest() {
        // Сценарий: в системе ровно одна вакансия, и она подходит
        User user = new User("Ivan", Set.of("Java"), 3);
        Job singleJob = new Job("Java QA", "Tinkoff", Set.of("Java"), 1);

        when(userRepository.findByName("Ivan")).thenReturn(Optional.of(user));
        when(jobRepository.findAll()).thenReturn(List.of(singleJob));

        List<Job> result = matchingService.getSuggestions("Ivan");

        assertEquals(1, result.size());
        assertEquals("Java QA", result.get(0).title());
    }

    @Test
    void userNotFoundTest() {
        // Сценарий: пользователя с таким именем нет в базе данных
        when(userRepository.findByName("UnknownUser")).thenReturn(Optional.empty());

        List<Job> result = matchingService.getSuggestions("UnknownUser");

        assertTrue(result.isEmpty());
        // Так как юзер не найден, findAll() для вакансий вызываться не должен (оптимизация)
        verify(jobRepository, never()).findAll();
    }
}

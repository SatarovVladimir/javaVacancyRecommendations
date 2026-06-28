package org.example.service;

import org.example.domain.User;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Collection;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void create(User user) {
        userRepository.save(user);
    }

    public Collection<User> getAll() {
        return userRepository.findAll();
    }
}

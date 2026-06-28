package org.example.web;

import org.example.domain.User;
import org.example.service.UserService;
import org.springframework.web.bind.annotation.*;
import java.util.Collection;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public void addUser(@RequestBody User user) {
        userService.create(user);
    }

    @GetMapping
    public Collection<User> listUsers() {
        return userService.getAll();
    }
}

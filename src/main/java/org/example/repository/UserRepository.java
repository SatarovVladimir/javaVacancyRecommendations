package org.example.repository;

import org.example.domain.User;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Repository
public class UserRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public UserRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void save(User user) {
        // 1. Очищаем старые данные (чтобы избежать дубликатов в H2)
        jdbcTemplate.update("DELETE FROM user_skills WHERE user_name = :name", Map.of("name", user.name()));
        jdbcTemplate.update("DELETE FROM users WHERE name = :name", Map.of("name", user.name()));

        // 2. Вставляем основного пользователя
        String userSql = "INSERT INTO users (name, exp) VALUES (:name, :exp)";
        jdbcTemplate.update(userSql, Map.of("name", user.name(), "exp", user.exp()));

        // 3. Вставляем навыки
        if (user.skills() != null && !user.skills().isEmpty()) {
            String skillSql = "INSERT INTO user_skills (user_name, skill) VALUES (:name, :skill)";
            for (String skill : user.skills()) {
                jdbcTemplate.update(skillSql, Map.of("name", user.name(), "skill", skill));
            }
        }
    }

    public Collection<User> findAll() {
        String sql = "SELECT u.name, u.exp, s.skill FROM users u " +
                "LEFT JOIN user_skills s ON u.name = s.user_name";

        Map<String, User> userMap = new HashMap<>();
        jdbcTemplate.query(sql, rs -> {
            String name = rs.getString("name");
            int exp = rs.getInt("exp");
            String skill = rs.getString("skill");

            User user = userMap.computeIfAbsent(name, k -> new User(k, new HashSet<>(), exp));
            if (skill != null) {
                user.skills().add(skill);
            }
        });
        return userMap.values();
    }

    public Optional<User> findByName(String name) {
        return findAll().stream()
                .filter(u -> u.name().equalsIgnoreCase(name))
                .findFirst();
    }
}

package ru.yandex.practicum.filmorate.storage.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
import org.springframework.jdbc.support.GeneratedKeyHolder;


import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

@Slf4j
@Repository("userDbStorage")
@Primary
@RequiredArgsConstructor
public class UserDbStorage implements UserStorage {
    private final JdbcTemplate jdbc;
    private final UserRowMapper userRowMapper;
    private final LocalDate nowDateTime = LocalDate.now();

    @Override
    public Collection<User> findAll() {
        String QUERY_SELECT_ALL = "SELECT id, email, login, name, birthday FROM users";
        return jdbc.query(QUERY_SELECT_ALL, userRowMapper);
    }

    @Override
    public Optional<User> findById(Long id) {
        String QUERY_SELECT_ID = "SELECT id, email, login, name, birthday FROM users WHERE id = ?";
        if (jdbc.query(QUERY_SELECT_ID, userRowMapper, id).isEmpty())
            throw new NotFoundException("Такого id user не существует");
        return Optional.of(jdbc.query(QUERY_SELECT_ID, userRowMapper, id).getFirst());
    }

    @Override
    public void delete(Long userId) {
        findById(userId);
        String QUERY_DELETE_ID = "DELETE FROM users WHERE id = ?";
        if (jdbc.update(QUERY_DELETE_ID, userId) == 0)
            throw new NotFoundException("Такого id user не существует");
    }

    @Override
    public User create(User user) {
        String QUERY_INSERT = "INSERT INTO users (email, login, name, birthday) VALUES (?, ?, ?, ?)";
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        //Валидация
        validate(user);
        jdbc.update(connection -> {
            PreparedStatement ps = connection
                    .prepareStatement(QUERY_INSERT, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, user.getEmail());
            ps.setString(2, user.getLogin());
            ps.setString(3, user.getName());
            ps.setDate(4, Date.valueOf(user.getBirthday()));

            return ps;
        }, keyHolder);

        Number newUserId = keyHolder.getKey();
        if (newUserId != null)
            user.setId(newUserId.longValue());
        log.info("LOGGER Users: добавление данных SUCCESS {}", user);
        return user;
    }

    @Override
    public User update(User user) {
        String QUERY_UPDATE = "UPDATE users SET email = ?, login = ?, name = ?, birthday = ? WHERE id = ?";
        //Валидация
        validate(user);
        int rowsUpdated = jdbc.update(QUERY_UPDATE, user.getEmail(), user.getLogin(), user.getName(),
                Date.valueOf(user.getBirthday()), user.getId());
        if (rowsUpdated == 0)
            throw new NotFoundException("Такого id user не существует");
        return user;
    }

    @Override
    public void validate(User user) {
        log.info("LOGGER Users: валидация начало процесса");
        if (user.getEmail() == null || !user.getEmail().contains("@")) {
            log.error("LOGGER Users: некорректный ввод email: либо пусто, либо нет @");
            throw new ValidationException("Некорректный ввод email: либо пусто, либо нет @");
        }
        if (user.getLogin() == null || user.getLogin().isBlank() || user.getLogin().contains(" ")) {
            log.error("LOGGER Users: некорректный ввод логина: либо пусто, либо есть пробелы");
            throw new ValidationException("Некорректный ввод логина: либо пусто, либо есть пробелы");
        }
        if (user.getBirthday() == null || user.getBirthday().isAfter(nowDateTime)) {
            log.error("LOGGER Users: некорректная дата дня рождения!");
            throw new ValidationException("Некорректная дата дня рождения!");
        }
        log.info("LOGGER Users: валидация данных SUCCESS");
    }

    @Override
    public User validateId(long userId) {
        Optional<User> user = findById(userId);
        if (user.isEmpty()) {
            log.error("LOGGER Users: пользователь с id = {} не найден", userId);
            throw new NotFoundException("LOGGER Users: пользователь с id = {" + userId + "} не найден");
        }
        return user.get();
    }
}
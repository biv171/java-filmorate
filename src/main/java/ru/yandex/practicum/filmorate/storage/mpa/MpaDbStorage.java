package ru.yandex.practicum.filmorate.storage.mpa;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Mpa;
import ru.yandex.practicum.filmorate.exception.NotFoundException;

import java.util.Collection;
import java.util.Optional;


@Slf4j
@Repository("mpaDbStorage")
@Primary
@RequiredArgsConstructor
public class MpaDbStorage {
    private final JdbcTemplate jdbc;
    private final MpaRowMapper mpaRowMapper;

    public Collection<Mpa> findMpaAll() {
        String QUERY_FIND_ALL_MPA = "SELECT id, name FROM mpa ORDER BY name";
        return jdbc.query(QUERY_FIND_ALL_MPA, mpaRowMapper);
    }

    public Optional<Mpa> findMpaById(long id) {
        String QUERY_SELECT_ID = "SELECT id, name FROM mpa WHERE id = ?";
        if (jdbc.query(QUERY_SELECT_ID, mpaRowMapper, id).isEmpty())
            throw new NotFoundException("Такого id mpa не существует");
        return Optional.of(jdbc.query(QUERY_SELECT_ID, mpaRowMapper, id).getFirst());
    }
}
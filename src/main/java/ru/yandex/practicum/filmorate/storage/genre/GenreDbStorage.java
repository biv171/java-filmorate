package ru.yandex.practicum.filmorate.storage.genre;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Genre;
import java.util.Collection;
import java.util.Optional;


@Slf4j
@Repository("genreDbStorage")
@Primary
@RequiredArgsConstructor
public class GenreDbStorage {
    private final JdbcTemplate jdbc;
    private final GenreRowMapper genreRowMapper;

    public Collection<Genre> findAllGenre() {
        String QUERY_FIND_ALL_GENRE = "SELECT id, name FROM genres ORDER BY name";
        return jdbc.query(QUERY_FIND_ALL_GENRE, genreRowMapper);
    }

    public Optional<Genre> findGenreById(long id) {
        String QUERY_SELECT_ID = "SELECT id, name FROM genres WHERE id = ?";
        if (jdbc.query(QUERY_SELECT_ID, genreRowMapper, id).isEmpty())
            throw new NotFoundException("Такого id genre не существует");
        return Optional.of(jdbc.query(QUERY_SELECT_ID, genreRowMapper, id).getFirst());
    }
}
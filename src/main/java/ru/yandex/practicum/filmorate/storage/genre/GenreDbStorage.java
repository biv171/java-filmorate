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
public class GenreDbStorage implements GenreStorage {
    private final JdbcTemplate jdbc;
    private final GenreRowMapper genreRowMapper;

    public Collection<Genre> findAllGenre() {
        String queryFindAllGenre = "SELECT id, name FROM genres ORDER BY name";
        return jdbc.query(queryFindAllGenre, genreRowMapper);
    }

    public Optional<Genre> findGenreById(long id) {
        String querySelectId = "SELECT id, name FROM genres WHERE id = ?";
        if (jdbc.query(querySelectId, genreRowMapper, id).isEmpty())
            throw new NotFoundException("Такого id genre не существует");
        return Optional.of(jdbc.query(querySelectId, genreRowMapper, id).getFirst());
    }
}
package ru.yandex.practicum.filmorate.storage.film;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.*;


@Slf4j
@Repository("filmDbStorage")
@Primary
@RequiredArgsConstructor
public class FilmDbStorage implements FilmStorage {
    private final JdbcTemplate jdbc;
    private final FilmRowMapper filmRowMapper;
    private final LocalDate minDateTime = LocalDate.of(1895, 12, 28);

    @Override
    public Collection<Film> findAll() {
        String querySelectAll =
                "SELECT f.id, f.name, f.description, f.release_date, f.duration, f.mpa_id, m.name AS mpa_name " +
                "FROM films f " +
                "LEFT JOIN mpa m ON m.id = f.mpa_id";
        Collection<Film> films = jdbc.query(querySelectAll, filmRowMapper);
        //Добавляем жанры/лайки
        for (Film film: films) {
            film.setGenres(getGenres(film.getId()));
            film.setSmiles(getLikes(film.getId()));
        }
        return films;
    }

    @Override
    public Optional<Film> findById(long id) {
        Film film;
        String querySelectId =
                "SELECT f.id, f.name, f.description, f.release_date, f.duration, f.mpa_id, m.name as mpa_name " +
                "FROM films f " +
                "LEFT JOIN mpa m ON m.id = f.mpa_id " +
                "WHERE f.id = ?";
        try {
            film = jdbc.queryForObject(querySelectId, filmRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            throw new NotFoundException("Такого id film не существует");
        }

        //Добавляем жанры/лайки
        film.setGenres(getGenres(id));
        film.setSmiles(getLikes(id));

        return Optional.of(film);
    }

    private Set<Genre> getGenres(Long filmId) {
        String querySelectGenre = "SELECT g.id, g.name FROM film_genres fg " +
                "JOIN genres g ON g.id = fg.genre_id " +
                "WHERE fg.film_id = ? ORDER BY g.id";
        List<Genre> genresList = jdbc.query(
                querySelectGenre,
                (rs, rowNum) -> {
                    Genre genre = new Genre();
                    genre.setId(rs.getLong("id"));
                    genre.setName(rs.getString("name"));
                    return genre;
                },
                filmId
        );
        return new HashSet<>(genresList);
    }

    private Set<Long> getLikes(Long filmId) {
        String querySelectLikes = "SELECT user_id FROM film_likes WHERE film_id = ? ORDER BY user_id ";
        List<Long> userIds = jdbc.query(
                querySelectLikes,
                (rs, rowNum) -> rs.getLong("user_id"),
                filmId
        );
        return new HashSet<>(userIds);
    }

    @Override
    public Film create(Film film) {
        String queryInsertFilm = "INSERT INTO films (name, description, release_date, duration, mpa_id) " +
                "VALUES (?, ?, ?, ?, ?)";
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        validate(film);
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(queryInsertFilm, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, film.getName());
            ps.setString(2, film.getDescription());
            ps.setDate(3, Date.valueOf(film.getReleaseDate()));
            ps.setLong(4, film.getDuration());
            ps.setLong(5, film.getMpa().getId());
            return ps;
        }, keyHolder);

        Number filmId = keyHolder.getKey();
        if (filmId != null)
            film.setId(filmId.longValue());

        saveGenres(film.getId(), film.getGenres());
        saveSmiles(film.getId(), film.getSmiles());

        log.info("INFO Films: добавление данных SUCCESS {}", film);
        return film;
    }

    private void saveGenres(Long filmId, Set<Genre> genres) {
        jdbc.update("DELETE FROM film_genres WHERE film_id = ?", filmId);
        for (Genre genre : genres) {
            if (genre != null) {
                jdbc.update("INSERT INTO film_genres (film_id, genre_id) VALUES (?, ?)",
                        filmId, genre.getId());
            }
        }
    }

    private void saveSmiles(Long filmId, Set<Long> smiles) {
        jdbc.update("DELETE FROM film_likes WHERE film_id = ?", filmId);
        for (Long smile : smiles) {
            if (smile != null) {
                jdbc.update("INSERT INTO film_likes (film_id, user_id) VALUES (?, ?)", filmId, smile);
            }
        }
    }

    public Collection<Film> displayPopularFilms(int count) {
        String queryTopFilms =
            "SELECT f.id, f.name, f.description, f.release_date, f.duration, f.mpa_id, m.name AS mpa_name, " +
            "COUNT(l.user_id) AS likesCount " +
            "FROM films f " +
            "LEFT JOIN mpa m ON m.id = f.mpa_id LEFT JOIN film_likes l ON l.film_id = f.id " +
            "GROUP BY f.id, f.name, f.description, f.release_date, f.duration, f.mpa_id, m.name " +
            "ORDER BY likesCount DESC, f.id DESC " +
            "LIMIT ?";
        Collection<Film> films = jdbc.query(queryTopFilms, filmRowMapper, count);
        for (Film film: films) {
            film.setGenres(getGenres(film.getId()));
            film.setSmiles(getLikes(film.getId()));
        }
        return films;
    }

    @Override
    public Film update(Film film) {
        String queryUpdateFilm =
                "UPDATE films " +
                "SET name = ?, description = ?, release_date = ?, duration = ?, mpa_id = ? " +
                "WHERE id = ?";
        //Валидация
        validate(film);
        int rowsUpdated = jdbc.update(queryUpdateFilm, film.getName(), film.getDescription(),
                Date.valueOf(film.getReleaseDate()), film.getDuration(), film.getMpa().getId(), film.getId());
        if (rowsUpdated == 0)
            throw new NotFoundException("Такого id film не существует");

        saveGenres(film.getId(), film.getGenres());
        saveSmiles(film.getId(), film.getSmiles());

        return film;
    }

    @Override
    public void delete(Film film) {
        findById(film.getId());
        String queryDeleteIdFilm = "DELETE FROM films WHERE id = ?";
        if (jdbc.update(queryDeleteIdFilm, film.getId()) == 0)
            throw new NotFoundException("Такого id film не существует");
    }

    @Override
    public void validate(Film film) {
        log.info("LOGGER Films: валидация начало процесса");
        if (film.getName() == null || film.getName().isEmpty()) {
            log.error("LOGGER Films: имя фильма должно быть указано!!");
            throw new ValidationException("Имя фильма должно быть указано!");
        }
        if (film.getDescription() == null || film.getDescription().length() > 200) {
            log.error("LOGGER Films: длина описания не более 200 символов!!");
            throw new ValidationException("Длина описания не более 200 символов!");
        }
        if (film.getReleaseDate() == null || film.getReleaseDate().isBefore(minDateTime)) {
            log.error("LOGGER Films: дата релиза должна быть не раньше 28.12.1895!");
            throw new ValidationException("Дата релиза должна быть не раньше 28.12.1895!");
        }
        if (film.getDuration() == null || film.getDuration() <= 0) {
            log.error("LOGGER Films: продолжительность фильма должна быть положительным числом!");
            throw new ValidationException("Продолжительность фильма должна быть положительным числом!");
        }
        log.info("LOGGER Films: валидация данных SUCCESS");
    }

    @Override
    public Film validateId(long filmId) {
        Optional<Film> film = findById(filmId);
        if (film.isEmpty()) {
            log.error("LOGGER Films: фильм с id = {} не найден", filmId);
            throw new NotFoundException("LOGGER Films: фильм с id = {" + filmId + "} не найден");
        }
        return film.get();
    }
}
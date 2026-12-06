package ru.yandex.practicum.filmorate.storage.film;

import ru.yandex.practicum.filmorate.model.Film;
import java.util.Collection;
import java.util.Optional;

public interface FilmStorage {
    Collection<Film> findAll();

    Optional<Film> findById(long id);

    Film create(Film film);

    Film update(Film film);

    void delete(Film film);

    void validate(Film film);

    Film validateId(long filmId);

    Collection<Film> displayPopularFilms(int count);
}
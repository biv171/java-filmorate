package ru.yandex.practicum.filmorate.model;

import lombok.Data;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Data
public class Film implements Comparable<Film> {
    Long id;
    String name = "";
    String description = "";
    LocalDate releaseDate = LocalDate.of(1000,10,10);
    Long duration;
    Set<Long> smiles = new HashSet<>();
    Set<Genre> genres = new HashSet<>();
    Mpa mpa;

    public int countOfSmiles() {
        return getSmiles().size();
    }

    @Override
    public int compareTo(Film film) {
        return Integer.compare(film.countOfSmiles(), this.countOfSmiles());
    }
}
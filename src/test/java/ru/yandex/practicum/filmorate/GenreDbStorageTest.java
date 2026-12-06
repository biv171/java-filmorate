package ru.yandex.practicum.filmorate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.storage.genre.GenreDbStorage;
import ru.yandex.practicum.filmorate.storage.genre.GenreRowMapper;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.Collection;
import java.util.Optional;


@SpringBootTest
@AutoConfigureTestDatabase
@Import({GenreDbStorage.class, GenreRowMapper.class})
public class GenreDbStorageTest {

    @Autowired
    private GenreDbStorage  genreDbStorage;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void startStep() {
        jdbc.execute("DELETE FROM genres");
    }

    @Test
    void mustReturnAllGenre() {

        jdbc.update("INSERT INTO genres (id, name) VALUES (?, ?)",1L, "Комедия");
        jdbc.update("INSERT INTO genres (id, name) VALUES (?, ?)",2L, "Драма");
        jdbc.update("INSERT INTO genres (id, name) VALUES (?, ?)",3L, "Приключения");

        Collection<Genre> genres = genreDbStorage.findAllGenre();
        assertThat(genres).hasSize(3);

        assertThat(genres).extracting("name")
                .containsExactlyInAnyOrder("Комедия", "Драма", "Приключения");

        assertThat(genres).extracting("id")
                .containsExactlyInAnyOrder(1L, 2L, 3L);
    }

    @Test
    void testFindGenreById() {
        jdbc.update("INSERT INTO genres (id, name) VALUES (?, ?)",1L, "Комедия");

        Optional<Genre> foundGenre = genreDbStorage.findGenreById(1L);

        assertThat(foundGenre).isPresent();

        Genre retrievedGenre = foundGenre.get();
        assertThat(retrievedGenre.getId()).isEqualTo(1L);
        assertThat(retrievedGenre.getName()).isEqualTo("Комедия");
    }
}
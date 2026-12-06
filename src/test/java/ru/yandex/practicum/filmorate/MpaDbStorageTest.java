package ru.yandex.practicum.filmorate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.yandex.practicum.filmorate.model.Mpa;
import ru.yandex.practicum.filmorate.storage.mpa.MpaDbStorage;
import ru.yandex.practicum.filmorate.storage.mpa.MpaRowMapper;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.Collection;
import java.util.Optional;


@SpringBootTest
@AutoConfigureTestDatabase
@Import({MpaDbStorage.class, MpaRowMapper.class})
public class MpaDbStorageTest {
    @Autowired
    private MpaDbStorage  mpaDbStorage;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void startStep() {
        jdbc.execute("DELETE FROM mpa");
        jdbc.update("INSERT INTO mpa (id, name) VALUES (?, ?)",1L, "G");
        jdbc.update("INSERT INTO mpa (id, name) VALUES (?, ?)",2L, "PG");
        jdbc.update("INSERT INTO mpa (id, name) VALUES (?, ?)",3L, "R");
    }

    @Test
    void mustReturnAllMpa() {
        Collection<Mpa> mpa = mpaDbStorage.findMpaAll();
        assertThat(mpa).hasSize(3);

        assertThat(mpa).extracting("name")
                .containsExactlyInAnyOrder("G", "PG", "R");

        assertThat(mpa).extracting("id")
                .containsExactlyInAnyOrder(1L, 2L, 3L);
    }

    @Test
    void testFindMpaById() {
        Optional<Mpa> foundMpa = mpaDbStorage.findMpaById(1L);
        assertThat(foundMpa).isPresent();

        Mpa retrievedMpa = foundMpa.get();
        assertThat(retrievedMpa.getId()).isEqualTo(1L);
        assertThat(retrievedMpa.getName()).isEqualTo("G");
    }
}

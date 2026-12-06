package ru.yandex.practicum.filmorate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.model.Mpa;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.film.FilmDbStorage;
import ru.yandex.practicum.filmorate.storage.film.FilmRowMapper;
import ru.yandex.practicum.filmorate.storage.user.UserDbStorage;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;


@SpringBootTest
@AutoConfigureTestDatabase
@Import({FilmDbStorage.class, FilmRowMapper.class})
public class FilmDbStorageTest {
    @Autowired
    private FilmDbStorage filmStorage;

    @Autowired
    private UserDbStorage userStorage;

    @BeforeEach
    void startStep() {

        for (int i = 1; i <= 3; i++) {
            Film newFilm = new Film();
            newFilm.setName("filmName" + i + "@test.ru");
            newFilm.setDuration(Long.valueOf(i + 100));
            newFilm.setDescription("Test Film Descriptions " + i);
            newFilm.setReleaseDate(LocalDate.of(1990, 1, i));

            Mpa mpa = new Mpa();
            mpa.setId(1L);
            mpa.setName("G");
            newFilm.setMpa(mpa);

            Set<Genre> genres = new HashSet<>();
            Genre genre1 = new Genre();
            genre1.setId(1L);
            genre1.setName("Комедия");
            Genre genre2 = new Genre();
            genre2.setId(2L);
            genre2.setName("Драма");
            genres.add(genre1);
            genres.add(genre2);
            newFilm.setGenres(genres);

            filmStorage.create(newFilm);
        }
    }

    @AfterEach
    void endStep() {
        Collection<Film> films = filmStorage.findAll();
        for (Film film : films) {
            filmStorage.delete(film);
        }
    }

    @Test
    void mustReturnAllFilms() {
        assertEquals(3, filmStorage.findAll().size());
    }

    @Test
    public void mustReturnFilmId() {
        Film newFilm = new Film();
        newFilm.setName("Terminator");
        newFilm.setDuration(Long.valueOf(90));
        newFilm.setDescription("Test Film Descriptions Terminator ");
        newFilm.setReleaseDate(LocalDate.of(1991, 12, 1));
        Mpa mpa = new Mpa();
        mpa.setId(1L);
        mpa.setName("G");
        newFilm.setMpa(mpa);
        Long filmId = filmStorage.create(newFilm).getId();
        Optional<Film> filmOptional = filmStorage.findById(filmId);

        assertThat(filmOptional)
                .isPresent()
                .hasValueSatisfying(film ->
                        assertThat(film.getId()).isEqualTo(filmId)
                );
    }

    @Test
    public void mustDeleteFilmId() {
        Collection<Film> films = filmStorage.findAll();
        for (Film film : films) {
            filmStorage.delete(film);
        }
        assertEquals(0, filmStorage.findAll().size());
    }

    @Test
    public void mustUpdateFilmId() {
        Film newFilm = new Film();
        newFilm.setName("Terminator");
        newFilm.setDuration(Long.valueOf(90));
        newFilm.setDescription("Test Film Descriptions Terminator ");
        newFilm.setReleaseDate(LocalDate.of(1991, 12, 1));
        Mpa mpa = new Mpa();
        mpa.setId(1L);
        mpa.setName("G");
        newFilm.setMpa(mpa);
        filmStorage.create(newFilm);

        newFilm.setReleaseDate(LocalDate.of(1992, 03, 10));
        newFilm.setDescription("I'll be back Baby");
        newFilm.setName("Terminator2");

        filmStorage.update(newFilm);

        assertEquals("I'll be back Baby", newFilm.getDescription());
        assertEquals("Terminator2", newFilm.getName());
        assertEquals(LocalDate.of(1992, 03, 10), newFilm.getReleaseDate());
    }

    @Test
    public void mustGetGenres() {
        Film newFilm = new Film();
        newFilm.setName("Terminator");
        newFilm.setDescription("Описание фильма");
        newFilm.setReleaseDate(LocalDate.of(2023, 1, 1));
        newFilm.setDuration(120L);
        Mpa mpa = new Mpa();
        mpa.setId(1L);
        mpa.setName("G");
        newFilm.setMpa(mpa);
        Genre genre1 = new Genre();
        genre1.setId(1L);
        genre1.setName("Драма");

        Genre genre2 = new Genre();
        genre2.setId(2L);
        genre2.setName("Комедия");
        newFilm.getGenres().add(genre1);
        newFilm.getGenres().add(genre2);

        filmStorage.create(newFilm);

        Optional<Film> filmOptional = filmStorage.findById(newFilm.getId());
        assertThat(filmOptional).isPresent();

        Film savedFilm = filmOptional.get();
        assertThat(savedFilm.getGenres()).hasSize(2);
        Set<String> genreNames = savedFilm.getGenres().stream()
                .map(Genre::getName)
                .collect(Collectors.toSet());

        assertThat(genreNames).contains("Драма", "Комедия");
    }

    @Test
    public void mustGetEmptyLikes() {
        // Создаем фильм без лайков
        Film newFilm = new Film();
        newFilm.setName("Film without likes");
        newFilm.setDescription("Фильм без лайков");
        newFilm.setReleaseDate(LocalDate.of(2023, 1, 1));
        newFilm.setDuration(90L);
        Mpa mpa = new Mpa();
        mpa.setId(1L);
        mpa.setName("G");
        newFilm.setMpa(mpa);
        filmStorage.create(newFilm);

        Optional<Film> filmOptional = filmStorage.findById(newFilm.getId());
        assertThat(filmOptional).isPresent();

        assertThat(filmOptional.get().getSmiles()).isEmpty();
    }

    @Test
    public void mustSaveGenres() {
        Film newFilm = new Film();
        newFilm.setName("Test Film");
        newFilm.setDescription("Описание фильма");
        newFilm.setReleaseDate(LocalDate.of(2023, 1, 1));
        newFilm.setDuration(120L);
        Genre genre1 = new Genre();
        genre1.setId(1L);
        genre1.setName("Драма");
        Genre genre2 = new Genre();
        genre2.setId(2L);
        genre2.setName("Комедия");
        Mpa mpa = new Mpa();
        mpa.setId(1L);
        mpa.setName("G");
        newFilm.setMpa(mpa);
        newFilm.getGenres().add(genre1);
        newFilm.getGenres().add(genre2);
        filmStorage.create(newFilm);

        Optional<Film> filmOptional = filmStorage.findById(newFilm.getId());
        assertThat(filmOptional).isPresent();
        Film savedFilm = filmOptional.get();

        assertThat(savedFilm.getGenres()).hasSize(2);

        Set<String> genreNames = savedFilm.getGenres().stream()
                .map(Genre::getName)
                .collect(Collectors.toSet());
        assertThat(genreNames).contains("Драма", "Комедия");
    }

    @Test
    public void mustDisplayPopularFilms() {
        List<Film> films = new ArrayList<>();

        // Очищаем базу от предыдущих данных
        Collection<User> users = userStorage.findAll();
        for (User user : users) {
            userStorage.delete(user.getId());
        }

        Set<Long> userIds = createUsersForLikes();

        Film film1 = createTestFilm("Популярный фильм 1", 5, userIds);
        films.add(film1);
        Film film2 = createTestFilm("Популярный фильм 2", 3, userIds);
        films.add(film2);
        Film film3 = createTestFilm("Популярный фильм 3", 10, userIds);
        films.add(film3);
        Film film4 = createTestFilm("Непопулярный фильм", 0, userIds);
        films.add(film4);

        Collection<Film> popularFilms = filmStorage.displayPopularFilms(3);

        assertThat(popularFilms).hasSize(3);

        //правильный порядок
        List<Long> expectedIds = Arrays.asList(
                film3.getId(), // больше всего лайков
                film1.getId(), // среднее количество лайков
                film2.getId()  // меньше всего лайков
        );

        //сравниваем
        List<Long> actualIds = popularFilms.stream()
                .map(Film::getId)
                .collect(Collectors.toList());

        assertThat(actualIds).containsExactlyElementsOf(expectedIds);
    }

    private Set<Long> createUsersForLikes() {
        Set<Long> userIds = new HashSet<>();

        for (int i = 1; i <= 10; i++) {
            User user = new User();
            user.setEmail("like" + i + "@test.ru");
            user.setLogin("likeuser" + i);
            user.setName("Like User " + i);
            user.setBirthday(LocalDate.of(1990, 1, i));

            userIds.add(userStorage.create(user).getId());
        }

        return userIds;
    }

    private Film createTestFilm(String name, int likesCount, Set<Long> userIds) {
        Film newFilm = new Film();
        newFilm.setName(name);
        newFilm.setDescription("Описание фильма");
        newFilm.setReleaseDate(LocalDate.of(2023, 1, 1));
        newFilm.setDuration(120L);

        Mpa mpa = new Mpa();
        mpa.setId(1L);
        mpa.setName("G");
        newFilm.setMpa(mpa);

        if (likesCount > 0) {
            newFilm.getSmiles().addAll(
                    userIds.stream()
                            .limit(likesCount)
                            .collect(Collectors.toSet())
            );
        }
        filmStorage.create(newFilm);
        return newFilm;
    }

    @Test
    void mustBeExceptionWithEmptyFilmName() {
        Film newFilm = new Film();
        newFilm.setDescription("Описание фильма");
        newFilm.setReleaseDate(LocalDate.of(2023, 1, 1));
        newFilm.setDuration(120L);

        ValidationException e = Assertions.assertThrows(
                ValidationException.class,
                () -> filmStorage.validate(newFilm)
        );
        Assertions.assertEquals("Имя фильма должно быть указано!", e.getMessage());
    }

    @Test
    void mustBeExceptionWithLengthDescription201() {
        Film newFilm = new Film();
        newFilm.setName("Terminator");
        newFilm.setDescription("Описание фильма");
        newFilm.setReleaseDate(LocalDate.of(2023, 1, 1));
        newFilm.setDuration(120L);

        //Иммитируем описание в 201 символ
        StringBuilder string201 = new StringBuilder();
        for (int i = 0; i < 41; i++) {
            string201.append("ABCDE");
        }

        newFilm.setName("Marko Polo");
        newFilm.setDescription(string201.toString());

        ValidationException e = Assertions.assertThrows(
                ValidationException.class,
                () -> filmStorage.create(newFilm)
        );
        Assertions.assertEquals("Длина описания не более 200 символов!", e.getMessage());
    }

    @Test
    void mustBeExceptionWithDateRealeseBefore1895() {
        Film newFilm = new Film();
        newFilm.setName("Terminator");
        newFilm.setDescription("Описание фильма");
        newFilm.setReleaseDate(LocalDate.of(2023, 1, 1));
        newFilm.setDuration(120L);

        newFilm.setName("Marko Polo");
        newFilm.setDescription("Описание");
        newFilm.setReleaseDate(LocalDate.of(1895, 12, 27));

        ValidationException e = Assertions.assertThrows(
                ValidationException.class,
                () -> filmStorage.create(newFilm)
        );
        Assertions.assertEquals("Дата релиза должна быть не раньше 28.12.1895!", e.getMessage());
    }

    @Test
    void mustBeExceptionWithMinusValueDuration() {
        Film newFilm = new Film();
        newFilm.setName("Terminator");
        newFilm.setDescription("Описание фильма");
        newFilm.setReleaseDate(LocalDate.of(2023, 1, 1));
        newFilm.setDuration(120L);

        newFilm.setName("Marko Polo");
        newFilm.setReleaseDate(LocalDate.of(1895, 12, 28));
        newFilm.setDuration(Long.valueOf(-100));

        ValidationException e = Assertions.assertThrows(
                ValidationException.class,
                () -> filmStorage.create(newFilm)
        );
        Assertions.assertEquals("Продолжительность фильма должна быть положительным числом!",
                e.getMessage());
    }
}
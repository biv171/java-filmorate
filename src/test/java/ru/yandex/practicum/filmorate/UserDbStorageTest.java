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
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserDbStorage;
import ru.yandex.practicum.filmorate.storage.user.UserRowMapper;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;


@SpringBootTest
@AutoConfigureTestDatabase
@Import({UserDbStorage.class, UserRowMapper.class})
class UserDbStorageTest {

    @Autowired
    private UserDbStorage userStorage;

    @BeforeEach
    void startStep() {
        for (int i = 1; i <= 3; i++) {
            User newUser = new User();
            newUser.setEmail("test" + i + "@test.ru");
            newUser.setLogin("testuser" + i);
            newUser.setName("Test User " + i);
            newUser.setBirthday(LocalDate.of(1990, 1, i));
            userStorage.create(newUser);
        }
    }

    @AfterEach
    void endStep() {
        Collection<User> users = userStorage.findAll();
        for (User user : users) {
            userStorage.delete(user.getId());
        }
    }

    @Test
    void mustReturnAllUsers() {
        assertEquals(3, userStorage.findAll().size());
    }

    @Test
    public void mustReturnUserId() {
        User newUser = new User();
        newUser.setEmail("test1001@test.ru");
        newUser.setLogin("testuser1001");
        newUser.setName("Test User 10001");
        newUser.setBirthday(LocalDate.of(1960, 1, 9));
        Long userId = userStorage.create(newUser).getId();
        Optional<User> userOptional = userStorage.findById(userId);

        assertThat(userOptional)
                .isPresent()
                .hasValueSatisfying(user ->
                        assertThat(user.getId()).isEqualTo(userId)
                );
    }

    @Test
    public void mustDeleteUserId() {
        Collection<User> users = userStorage.findAll();
        for (User user : users) {
            userStorage.delete(user.getId());
        }
        assertEquals(0, userStorage.findAll().size());
    }

    @Test
    public void mustUpdateUserId() {
        User newUser = new User();
        newUser.setEmail("testupdate1001@test.ru");
        newUser.setLogin("testupdateuser1001");
        newUser.setName("Test User 10001update");
        newUser.setBirthday(LocalDate.of(1960, 1, 9));
        userStorage.create(newUser);

        newUser.setName("R2D2Name");
        newUser.setLogin("R2D2Login");

        userStorage.update(newUser);

        assertEquals("R2D2Name", newUser.getName());
        assertEquals("R2D2Login", newUser.getLogin());
    }

    @Test
    void mustBeExceptionWithEmptyEmail() {
        User newUser = new User();
        newUser.setLogin("testuser1001");
        newUser.setName("Test User 10001");
        newUser.setBirthday(LocalDate.of(1960, 1, 9));
        ValidationException e = Assertions.assertThrows(
                ValidationException.class,
                () -> userStorage.validate(newUser)
        );
        Assertions.assertEquals("Некорректный ввод email: либо пусто, либо нет @", e.getMessage());
    }

    @Test
    void mustBeExceptionWithIncorrectEmail() {
        User newUser = new User();
        newUser.setLogin("testuser1001");
        newUser.setName("Test User 10001");
        newUser.setEmail("xxx");
        newUser.setBirthday(LocalDate.of(1960, 1, 9));

        ValidationException e = Assertions.assertThrows(
                ValidationException.class,
                () -> userStorage.validate(newUser)
        );
        Assertions.assertEquals("Некорректный ввод email: либо пусто, либо нет @", e.getMessage());
    }

    @Test
    void mustBeExceptionWithEmptyLogin() {
        User newUser = new User();
        newUser.setName("Test User 10001");
        newUser.setEmail("xxx@xxx.ru");
        ValidationException e = Assertions.assertThrows(
                ValidationException.class,
                () -> userStorage.validate(newUser)
        );
        Assertions.assertEquals("Некорректный ввод логина: либо пусто, либо есть пробелы", e.getMessage());
    }

    @Test
    void mustBeExceptionWithBlankInLogin() {
        User newUser = new User();
        newUser.setName("TestUser");
        newUser.setEmail("xxx@xxx.ru");
        newUser.setLogin("Mark Tven");
        ValidationException e = Assertions.assertThrows(
                ValidationException.class,
                () -> userStorage.validate(newUser)
        );
        Assertions.assertEquals("Некорректный ввод логина: либо пусто, либо есть пробелы", e.getMessage());
    }
}
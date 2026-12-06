package ru.yandex.practicum.filmorate.storage.friendship;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserDbStorage;
import ru.yandex.practicum.filmorate.storage.user.UserRowMapper;
import java.util.Collection;
import java.util.Optional;


@Slf4j
@Repository("friendsShipDbStorage")
@RequiredArgsConstructor
public class FriendshipDbStorage {
    private final JdbcTemplate jdbc;
    private final UserRowMapper userRowMapper;
    private final UserDbStorage userDbStorage;

    public Collection<User> getFriendsList(long userId) {
        validateId(userId);
        String QUERY_SELECT_ALL_FRIENDS = "SELECT id, email, login, name, birthday " +
            "FROM users " +
            "WHERE id IN (SELECT friend_id FROM friendships WHERE user_id = ?)";
        return jdbc.query(QUERY_SELECT_ALL_FRIENDS, userRowMapper, userId);
    }

    public Collection<User> getCommonFriends(long firstUserId, long secondUserId) {
        validateId(firstUserId);
        validateId(secondUserId);
        String QUERY_SELECT_ALL_COMMOM_FRIENDS = "SELECT id, email, login, name, birthday " +
            "FROM users " +
            "WHERE id IN (SELECT friend_id FROM friendships WHERE user_id IN (? , ?) " +
            "GROUP BY friend_id HAVING COUNT(id) > 1);";
        return jdbc.query(QUERY_SELECT_ALL_COMMOM_FRIENDS, userRowMapper, firstUserId, secondUserId);
    }

    public User addFriend(long userId, long friendId) {
        //Валидация идентификатора пользователя
        User user = validateId(userId);
        User friend = validateId(friendId);
        String QUERY_AddFriend = "INSERT INTO friendships (user_id, friend_id) VALUES (?, ?);";
        jdbc.update(QUERY_AddFriend, userId, friendId);
        log.info("LOGGER Users: Пользователи {} и {} друзья!", user.getName(), friend.getName());
        return user;
    }

    public void deleteFriend(long userId, long friendId) {
        validateId(userId);
        validateId(friendId);
        String QUERY_DeleteFriend = "DELETE FROM friendships WHERE user_id = ? AND friend_id = ?";
        jdbc.update(QUERY_DeleteFriend, userId, friendId);
    }

    public User validateId(long userId) {
        Optional<User> user = userDbStorage.findById(userId);
        if (user.isEmpty()) {
            log.error("LOGGER Users: пользователь с id = {} не найден", userId);
            throw new NotFoundException("LOGGER Users: пользователь с id = {" + userId + "} не найден");
        }
        return user.get();
    }
}
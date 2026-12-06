package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.friendship.FriendshipDbStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;
import java.util.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserStorage userStorage;
    private final FriendshipDbStorage friendshipDbStorage;

    public Collection<User> findAll() {
        return userStorage.findAll();
    }

    public Optional<User> findById(Long id) {
        return userStorage.findById(id);
    }

    public User create(User user) {
        return userStorage.create(user);
    }

    public User update(User user) {
        return userStorage.update(user);
    }

    public void delete(Long userId) {
        userStorage.delete(userId);
    }

    public Collection<User> getFriendsList(long userId) {
        return friendshipDbStorage.getFriendsList(userId);
    }

    public Collection<User> getCommonFriends(long firstUserId, long secondUserId) {
        return friendshipDbStorage.getCommonFriends(firstUserId, secondUserId);
    }

    public User addFriend(long userId, long friendId) {
        return friendshipDbStorage.addFriend(userId, friendId);
    }

    public void deleteFriend(long userId, long friendId) {
        friendshipDbStorage.deleteFriend(userId, friendId);
    }
}
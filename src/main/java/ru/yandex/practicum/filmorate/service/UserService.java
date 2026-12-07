package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.friendship.FriendshipStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;
import java.util.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserStorage userStorage;
    private final FriendshipStorage friendshipStorage;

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
        return friendshipStorage.getFriendsList(userId);
    }

    public Collection<User> getCommonFriends(long firstUserId, long secondUserId) {
        return friendshipStorage.getCommonFriends(firstUserId, secondUserId);
    }

    public User addFriend(long userId, long friendId) {
        return friendshipStorage.addFriend(userId, friendId);
    }

    public void deleteFriend(long userId, long friendId) {
        friendshipStorage.deleteFriend(userId, friendId);
    }
}
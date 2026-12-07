package ru.yandex.practicum.filmorate.storage.friendship;

import ru.yandex.practicum.filmorate.model.User;
import java.util.Collection;


public interface FriendshipStorage {
    Collection<User> getFriendsList(long userId);

    Collection<User> getCommonFriends(long firstUserId, long secondUserId);

    User addFriend(long userId, long friendId);

    void deleteFriend(long userId, long friendId);

    User validateId(long userId);
}
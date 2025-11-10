package org.ezsocial.service;

import org.ezsocial.model.User;
import org.ezsocial.repository.UserRepository;

public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(String username, String email) {
        User user = new User(username, email);
        userRepository.save(user);
        return user;
    }

    public User getUserById(String username) {
        return userRepository.findById(username);
    }

    public void addFriend(String userId1, String userId2) {
        User user1 = userRepository.findById(userId1);
        User user2 = userRepository.findById(userId2);
        user1.addFriend(user2);
        user2.addFriend(user1);
    }

}

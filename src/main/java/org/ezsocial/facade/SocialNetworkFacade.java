package org.ezsocial.facade;

import org.ezsocial.model.Post;
import org.ezsocial.model.User;
import org.ezsocial.observer.UserNotifier;
import org.ezsocial.service.FeedService;
import org.ezsocial.service.PostService;
import org.ezsocial.service.UserService;

import java.util.List;

public class SocialNetworkFacade {
    private final UserService userService;
    private final PostService postService;
    private final FeedService feedService;

    public SocialNetworkFacade(UserService userService, PostService postService, FeedService feedService) {
        this.userService = userService;
        this.postService = postService;
        this.feedService = feedService;
        this.postService.addObserver(new UserNotifier());
    }

    public User createUser(String name, String email) {
        return userService.createUser(name, email);
    }

    public void addFriend(String userId1, String userId2) {
        userService.addFriend(userId1, userId2);
    }

    public Post createPost(String authorId, String content) {
        User author = userService.getUserById(authorId);
        return postService.createPost(author, content);
    }

    public void addComment(String userId, String postId, String content) {
        User user = userService.getUserById(userId);
        postService.commentPost(user, postId, content);
    }

    public void likePost(String userId, String postId) {
        User user = userService.getUserById(userId);
        postService.likePost(user, postId);
    }

    public List<Post> getNewsFeed(String userId) {
        User user = userService.getUserById(userId);
        return feedService.getFeed(user);
    }



}

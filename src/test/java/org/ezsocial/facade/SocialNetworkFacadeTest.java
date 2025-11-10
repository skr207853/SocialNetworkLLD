package org.ezsocial.facade;

import org.ezsocial.model.Post;
import org.ezsocial.model.User;
import org.ezsocial.repository.PostRepository;
import org.ezsocial.repository.UserRepository;
import org.ezsocial.service.FeedService;
import org.ezsocial.service.PostService;
import org.ezsocial.service.UserService;
import org.ezsocial.strategy.ChronologicalStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class SocialNetworkFacadeTest {

    private UserService userService;
    private PostService postService;
    private FeedService feedService;
    private SocialNetworkFacade facade;

    private User userA;
    private User userB;

    @BeforeEach
    void setUp() {
        // Ensure repositories are cleared between tests
        clearRepositories();

        userService = new UserService(UserRepository.getInstance());
        postService = new PostService(PostRepository.getInstance());
        feedService = new FeedService(new ChronologicalStrategy());
        facade = new SocialNetworkFacade(userService, postService, feedService);

        userA = facade.createUser("Alice", "alice@example.com");
        userB = facade.createUser("Bob", "bob@example.com");
    }

    private void clearRepositories() {
        try {
            // Clear UserRepository.users
            UserRepository ur = UserRepository.getInstance();
            Field usersField = UserRepository.class.getDeclaredField("users");
            usersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, User> users = (Map<String, User>) usersField.get(ur);
            users.clear();

            // Clear PostRepository.posts
            PostRepository pr = PostRepository.getInstance();
            Field postsField = PostRepository.class.getDeclaredField("posts");
            postsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Post> posts = (Map<String, Post>) postsField.get(pr);
            posts.clear();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to clear repositories for test isolation", e);
        }
    }

    @Test
    void createUser_persistsAndReturnsUser() {
        User created = facade.createUser("Carol", "carol@example.com");

        assertNotNull(created.getId());
        assertEquals("Carol", created.getName());
        // Ensure repository contains the created user
        User fromRepo = UserRepository.getInstance().findById(created.getId());
        assertSame(created, fromRepo);
    }

    @Test
    void addFriend_addsUsersToEachOthersFriendLists() {
        facade.addFriend(userA.getId(), userB.getId());

        assertTrue(userA.getFriends().contains(userB));
        assertTrue(userB.getFriends().contains(userA));
    }

    @Test
    void createPost_fetchesUserAndDelegatesToPostService_returnsPost() {
        Post created = facade.createPost(userA.getId(), "Hello world");

        assertNotNull(created.getId());
        assertEquals("Hello world", created.getContent());
        assertSame(userA, created.getAuthor());
        // Post is saved and linked to author
        assertTrue(userA.getPosts().contains(created));
        Post fromRepo = PostRepository.getInstance().findById(created.getId());
        assertSame(created, fromRepo);
    }

    @Test
    void addComment_fetchesUserAndDelegatesToPostService() {
        Post post = facade.createPost(userA.getId(), "Hello");

        facade.addComment(userB.getId(), post.getId(), "Nice post!");

        assertEquals(1, post.getComments().size());
        assertEquals("Nice post!", post.getComments().get(0).getContent());
        assertSame(userB, post.getComments().get(0).getAuthor());
    }

    @Test
    void likePost_fetchesUserAndDelegatesToPostService() {
        Post post = facade.createPost(userA.getId(), "Hello");

        facade.likePost(userB.getId(), post.getId());

        assertTrue(post.getLikes().contains(userB));
    }

    @Test
    void getNewsFeed_fetchesUserAndReturnsFeed() {
        // Make them friends
        facade.addFriend(userA.getId(), userB.getId());

        // Bob creates two posts at different times to test chronological order
        Post p1 = facade.createPost(userB.getId(), "First");
        try { Thread.sleep(5); } catch (InterruptedException ignored) {}
        Post p2 = facade.createPost(userB.getId(), "Second");

        List<Post> feed = facade.getNewsFeed(userA.getId());

        assertEquals(2, feed.size());
        // Chronological strategy sorts by timestamp descending
        assertEquals("Second", feed.get(0).getContent());
        assertEquals("First", feed.get(1).getContent());
    }
}

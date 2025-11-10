package org.ezsocial.facade;

import org.ezsocial.model.Comment;
import org.ezsocial.model.Post;
import org.ezsocial.model.User;
import org.ezsocial.observer.PostObserver;
import org.ezsocial.repository.PostRepository;
import org.ezsocial.repository.UserRepository;
import org.ezsocial.service.FeedService;
import org.ezsocial.service.PostService;
import org.ezsocial.service.UserService;
import org.ezsocial.strategy.ChronologicalStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SocialNetworkFacadeIntegrationTest {

    private UserRepository userRepository;
    private PostRepository postRepository;
    private SocialNetworkFacade facade;
    private CapturingObserver observer;

    @BeforeEach
    void setUp() {
        clearRepositories();

        userRepository = UserRepository.getInstance();
        postRepository = PostRepository.getInstance();

        UserService userService = new UserService(userRepository);
        PostService postService = new PostService(postRepository);
        observer = new CapturingObserver();
        postService.addObserver(observer);

        FeedService feedService = new FeedService(new ChronologicalStrategy());
        facade = new SocialNetworkFacade(userService, postService, feedService);
    }

    @Test
    void fullSocialFlowProducesExpectedState() throws InterruptedException {
        User alice = facade.createUser("Alice", "alice@example.com");
        User bob = facade.createUser("Bob", "bob@example.com");
        User carol = facade.createUser("Carol", "carol@example.com");

        facade.addFriend(alice.getId(), bob.getId());
        facade.addFriend(alice.getId(), carol.getId());

        Post bobUpdate = facade.createPost(bob.getId(), "Bob's status update");
        Thread.sleep(10);
        Post carolAnnouncement = facade.createPost(carol.getId(), "Carol's big announcement");

        facade.likePost(alice.getId(), bobUpdate.getId());
        facade.likePost(carol.getId(), bobUpdate.getId());
        facade.likePost(bob.getId(), carolAnnouncement.getId());

        facade.addComment(alice.getId(), carolAnnouncement.getId(), "Congratulations!");
        facade.addComment(bob.getId(), carolAnnouncement.getId(), "Well deserved!");

        List<Post> feedForAlice = facade.getNewsFeed(alice.getId());

        assertEquals(2, feedForAlice.size());
        assertSame(carolAnnouncement, feedForAlice.get(0));
        assertSame(bobUpdate, feedForAlice.get(1));

        assertEquals(2, bobUpdate.getLikes().size());
        assertTrue(bobUpdate.getLikes().contains(alice));
        assertTrue(bobUpdate.getLikes().contains(carol));

        assertEquals(2, carolAnnouncement.getComments().size());
        assertEquals("Congratulations!", carolAnnouncement.getComments().get(0).getContent());
        assertEquals("Well deserved!", carolAnnouncement.getComments().get(1).getContent());
        assertSame(alice, carolAnnouncement.getComments().get(0).getAuthor());
        assertSame(bob, carolAnnouncement.getComments().get(1).getAuthor());

        assertSame(alice, userRepository.findById(alice.getId()));
        assertSame(bob, userRepository.findById(bob.getId()));
        assertSame(carol, userRepository.findById(carol.getId()));
        assertSame(bobUpdate, postRepository.findById(bobUpdate.getId()));
        assertSame(carolAnnouncement, postRepository.findById(carolAnnouncement.getId()));

        assertEquals(List.of(bobUpdate, carolAnnouncement), observer.getPostsCreated());
        assertEquals(List.of(
                new CapturingObserver.LikeEvent(bobUpdate.getId(), alice.getId()),
                new CapturingObserver.LikeEvent(bobUpdate.getId(), carol.getId()),
                new CapturingObserver.LikeEvent(carolAnnouncement.getId(), bob.getId())
        ), observer.getLikeEvents());
        assertEquals(List.of(
                new CapturingObserver.CommentEvent(carolAnnouncement.getId(), "Congratulations!", alice.getId()),
                new CapturingObserver.CommentEvent(carolAnnouncement.getId(), "Well deserved!", bob.getId())
        ), observer.getCommentEvents());
    }

    private void clearRepositories() {
        try {
            UserRepository ur = UserRepository.getInstance();
            Field usersField = UserRepository.class.getDeclaredField("users");
            usersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, User> users = (Map<String, User>) usersField.get(ur);
            users.clear();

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

    private static class CapturingObserver implements PostObserver {
        private final List<Post> postsCreated = new ArrayList<>();
        private final List<LikeEvent> likeEvents = new ArrayList<>();
        private final List<CommentEvent> commentEvents = new ArrayList<>();

        @Override
        public void onPostCreated(Post post) {
            postsCreated.add(post);
        }

        @Override
        public void onLike(Post post, User user) {
            likeEvents.add(new LikeEvent(post.getId(), user.getId()));
        }

        @Override
        public void onComment(Post post, Comment comment) {
            commentEvents.add(new CommentEvent(post.getId(), comment.getContent(), comment.getAuthor().getId()));
        }

        List<Post> getPostsCreated() {
            return postsCreated;
        }

        List<LikeEvent> getLikeEvents() {
            return likeEvents;
        }

        List<CommentEvent> getCommentEvents() {
            return commentEvents;
        }

        private record LikeEvent(String postId, String likerId) {}

        private record CommentEvent(String postId, String commentContent, String commenterId) {}
    }
}

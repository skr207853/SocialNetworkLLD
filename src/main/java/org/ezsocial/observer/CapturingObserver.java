package org.ezsocial.observer;

import org.ezsocial.model.Comment;
import org.ezsocial.model.Post;
import org.ezsocial.model.User;

import java.util.ArrayList;
import java.util.List;

public class CapturingObserver implements PostObserver {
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

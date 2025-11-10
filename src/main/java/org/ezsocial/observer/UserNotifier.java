package org.ezsocial.observer;

import org.ezsocial.model.Comment;
import org.ezsocial.model.Post;
import org.ezsocial.model.User;

public class UserNotifier implements PostObserver {
    @Override
    public void onPostCreated(Post post) {
        User author = post.getAuthor();
        for (User friend : author.getFriends()) {
            System.out.println("Notification for " + friend.getName() + " : " + author.getName() + " has created a post " + post.getContent());
        }
    }

    @Override
    public void onLike(Post post, User user) {
        User author = post.getAuthor();
        System.out.println("Notification for " + author.getName() + " : " + user.getName() + " liked you post");
    }

    @Override
    public void onComment(Post post, Comment comment) {
        User author = post.getAuthor();
        System.out.println("Notification for " + author.getName() + " : " + comment.getAuthor().getName() + " commented on your post");
    }
}

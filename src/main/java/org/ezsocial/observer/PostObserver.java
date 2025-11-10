package org.ezsocial.observer;

import org.ezsocial.model.Comment;
import org.ezsocial.model.Post;
import org.ezsocial.model.User;

public interface PostObserver {
    void onPostCreated(Post post);
    void onLike(Post post, User user);
    void onComment(Post post, Comment comment);
}

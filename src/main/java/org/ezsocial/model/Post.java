package org.ezsocial.model;

public class Post extends CommentableEntity {
    public Post(User author, String content) {
        super(author, content);
    }
}

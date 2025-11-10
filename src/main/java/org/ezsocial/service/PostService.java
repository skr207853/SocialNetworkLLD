package org.ezsocial.service;

import org.ezsocial.model.Comment;
import org.ezsocial.model.Post;
import org.ezsocial.observer.PostObserver;
import org.ezsocial.repository.PostRepository;
import org.ezsocial.model.User;

import java.util.ArrayList;
import java.util.List;

public class PostService {
    private final PostRepository postRepository;
    private final List<PostObserver> observers = new ArrayList<>();

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public void addObserver(PostObserver observer) {
        observers.add(observer);
    }

    public Post createPost(User author, String content) {
        Post post = new Post(author, content);
        postRepository.save(post);
        author.addPost(post);
        observers.forEach(observer -> observer.onPostCreated(post));
        return post;
    }

    public void likePost(User user, String postId) {
        Post post=postRepository.findById(postId);
        post.addLike(user);
        observers.forEach(observer -> observer.onLike(post, user));
    }

    public void commentPost(User author, String commentableId, String content) {
        Comment comment = new Comment(author, content);
        Post post=postRepository.findById(commentableId);
        post.addComment(comment);
        observers.forEach(observer -> observer.onComment(post, comment));
    }

}


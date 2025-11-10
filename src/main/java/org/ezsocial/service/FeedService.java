package org.ezsocial.service;

import org.ezsocial.strategy.FeedGenerationStrategy;
import org.ezsocial.model.Post;
import org.ezsocial.model.User;

import java.util.List;

public class FeedService {
    private FeedGenerationStrategy strategy;

    public FeedService(FeedGenerationStrategy strategy) {
        this.strategy = strategy;
    }

    public List<Post> getFeed(User user) {
        return strategy.generateFeed(user);
    }
}

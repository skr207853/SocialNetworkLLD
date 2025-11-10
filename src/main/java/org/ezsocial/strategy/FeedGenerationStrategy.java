package org.ezsocial.strategy;

import org.ezsocial.model.Post;
import org.ezsocial.model.User;

import java.util.List;

public interface FeedGenerationStrategy {
    List<Post> generateFeed(User user);
}

package org.ezsocial.strategy;

import org.ezsocial.model.Post;
import org.ezsocial.model.User;

import java.util.List;

public class ChronologicalStrategy implements FeedGenerationStrategy {
    @Override
    public List<Post> generateFeed(User user) {
        return user.getFriends()
                .stream()
                .flatMap(friend -> friend.getPosts().stream())
                .sorted((p1, p2) -> p2.getTimestamp().compareTo(p1.getTimestamp()))
                .toList();
    }
}

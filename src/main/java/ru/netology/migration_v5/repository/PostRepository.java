package ru.netology.migration_v5.repository;


import ru.netology.migration_v5.exception.NotFoundException;
import ru.netology.migration_v5.model.Post;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class PostRepository {
    private final ConcurrentMap<Long, Post> posts = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    public List<Post> all() {
        return posts.values().stream().collect(Collectors.toList());
    }

    public Post getById(long id) {
        Post post = posts.get(id);
        if (post == null) {
            throw new NotFoundException("Post with id " + id + " not found");
        }
        return post;
    }

    public Post save(Post post) {
        if (post.getId() == 0) {
            long newId = idCounter.incrementAndGet();
            post.setId(newId);
            posts.put(newId, post);
            return post;
        }

        Long id = post.getId();
        if (!posts.containsKey(id)) {
            throw new NotFoundException("Post with id " + id + " not found for update");
        }

        posts.put(id, post);
        idCounter.updateAndGet(current -> Math.max(current, id));
        return post;
    }

    public void removeById(long id) {
        Post removed = posts.remove(id);
        if (removed == null) {
            throw new NotFoundException("Post with id " + id + " not found");
        }
    }
}
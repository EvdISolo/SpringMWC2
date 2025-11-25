package org.example.repository;

import org.example.model.Post;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PostRepository {
    // Хранилище постов в памяти
    private final ConcurrentHashMap<Long, Post> posts = new ConcurrentHashMap<>();


    private final AtomicLong currentId = new AtomicLong(1);


    public List<Post> all() {
        return new ArrayList<>(posts.values());
    }

    // Найти пост по ID
    public Optional<Post> getById(long id) {
        return Optional.ofNullable(posts.get(id));
    }


    public Post save(Post post) {
        if (post.getId() == 0) {
            // Создаем новый пост
            long newId = currentId.getAndIncrement();
            post.setId(newId);
            posts.put(newId, post);
        } else {
            // Обновляем существующий пост
            posts.put(post.getId(), post);
        }
        return post;
    }


    public void removeById(long id) {
        posts.remove(id);
    }
}
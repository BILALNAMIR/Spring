package com.miniblog.repository;

import com.miniblog.model.Post;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    @EntityGraph(attributePaths = "author")
    @Override
    List<Post> findAll();

    @EntityGraph(attributePaths = "author")
    @Override
    Optional<Post> findById(Long id);

    @EntityGraph(attributePaths = "author")
    List<Post> findByAuthorId(Long authorId);
}

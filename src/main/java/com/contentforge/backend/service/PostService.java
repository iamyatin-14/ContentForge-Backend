package com.contentforge.backend.service;

import com.contentforge.backend.model.Post;
import com.contentforge.backend.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PostService {
    @Autowired
    private PostRepository postRepository;

    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    public Optional<Post> getPostById(Long id) {
        return postRepository.findById(id);
    }

    public Post savePost(Post post) {
        return postRepository.save(post);
    }

    public List<Post> getPostsByPlatform(String platform) {
        return postRepository.findByPlatform(platform);
    }

    public List<Post> getPostsBySocialAccountId(Long socialAccountId) {
        return postRepository.findBySocialAccountId(socialAccountId);
    }

    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }
}

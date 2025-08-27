package com.contentforge.backend.controller;

import com.contentforge.backend.model.Post;
import com.contentforge.backend.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    @Autowired
    private PostService postService;

    @GetMapping
    public List<Post> getAllPosts() {
        return postService.getAllPosts();
    }

    @GetMapping("/{id}")
    public Optional<Post> getPostById(@PathVariable Long id) {
        return postService.getPostById(id);
    }

    @PostMapping
    public Post createPost(@RequestBody Post post) {
        return postService.savePost(post);
    }

    @GetMapping("/platform/{platform}")
    public List<Post> getPostsByPlatform(@PathVariable String platform) {
        return postService.getPostsByPlatform(platform);
    }

    @GetMapping("/social-account/{accountId}")
    public List<Post> getPostsBySocialAccount(@PathVariable Long accountId) {
        return postService.getPostsBySocialAccountId(accountId);
    }

    @DeleteMapping("/{id}")
    public void deletePost(@PathVariable Long id) {
        postService.deletePost(id);
    }
}

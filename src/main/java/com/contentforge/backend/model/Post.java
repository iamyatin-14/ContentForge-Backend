package com.contentforge.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;

@Entity
@Table(name = "post")
@Data
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String postId;
    private String caption;
    private String type;
    private Instant createdAt;
    private String url;
    private String platform;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "social_account_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private SocialAccount socialAccount;
}

package com.contentforge.backend.controller;

import com.contentforge.backend.model.SocialAccount;
import com.contentforge.backend.repository.SocialAccountRepository;
import com.contentforge.backend.service.InsightService;
import com.contentforge.backend.service.PostService;
import com.contentforge.backend.service.YouTubeApiService;
import com.google.api.services.youtube.model.ChannelListResponse;
import com.google.api.services.youtube.model.Video;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/youtube")
public class YouTubeController {

    private final YouTubeApiService youTubeApiService;
    private final SocialAccountRepository socialAccountRepository;
    private final PostService postService;
    private final InsightService insightService;

    public YouTubeController(YouTubeApiService youTubeApiService,
                             SocialAccountRepository socialAccountRepository,
                             PostService postService,
                             InsightService insightService) {
        this.youTubeApiService = youTubeApiService;
        this.socialAccountRepository = socialAccountRepository;
        this.postService = postService;
        this.insightService = insightService;
    }

    @GetMapping("/insights")
    public ResponseEntity<?> getYoutubeInsights(@AuthenticationPrincipal OAuth2User principal) {
        try {
            String email = principal.getAttribute("email");
            SocialAccount socialAccount = socialAccountRepository.findByUserEmailAndPlatform(email, "google")
                    .orElseThrow(() -> new RuntimeException("Social account not found"));

            // Get channel statistics
            ChannelListResponse channelResponse = youTubeApiService.getMyChannels(socialAccount.getAccessToken());
            if (channelResponse.getItems().isEmpty()) {
                return ResponseEntity.ok(Map.of("error", "No channels found"));
            }

            var channel = channelResponse.getItems().get(0);
            var stats = channel.getStatistics();
            
            return ResponseEntity.ok(Map.of(
                "channelId", channel.getId(),
                "channelTitle", channel.getSnippet().getTitle(),
                "subscriberCount", stats.getSubscriberCount(),
                "videoCount", stats.getVideoCount(),
                "viewCount", stats.getViewCount()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/videos")
    public ResponseEntity<?> getYoutubeVideos(@AuthenticationPrincipal OAuth2User principal) {
        try {
            String email = principal.getAttribute("email");
            SocialAccount socialAccount = socialAccountRepository.findByUserEmailAndPlatform(email, "google")
                    .orElseThrow(() -> new RuntimeException("Social account not found"));

            // Get uploads playlist ID
            ChannelListResponse channelResponse = youTubeApiService.getMyChannels(socialAccount.getAccessToken());
            String uploadsPlaylistId = channelResponse.getItems().get(0).getContentDetails().getRelatedPlaylists().getUploads();

            // Fetch recent videos
            List<Video> videos = youTubeApiService.getRecentVideos(socialAccount.getAccessToken(), uploadsPlaylistId);

            return ResponseEntity.ok(Map.of("items", videos));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/video-insights/{videoId}")
    public ResponseEntity<?> getYoutubeVideoInsights(
            @AuthenticationPrincipal OAuth2User principal,
            @PathVariable String videoId
    ) {
        try {
            String email = principal.getAttribute("email");
            SocialAccount socialAccount = socialAccountRepository.findByUserEmailAndPlatform(email, "google")
                    .orElseThrow(() -> new RuntimeException("Social account not found"));

            // For now, return a placeholder - you can implement specific video insights later
            return ResponseEntity.ok(Map.of(
                "videoId", videoId,
                "message", "Video insights endpoint - implement specific video analysis here"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/fetch-video-insights")
    public ResponseEntity<?> fetchAndSaveVideoInsights(
            @AuthenticationPrincipal OAuth2User principal,
            @RequestParam(name = "limit", defaultValue = "5") int limit
    ) {
        try {
            String email = principal.getAttribute("email");
            SocialAccount socialAccount = socialAccountRepository.findByUserEmailAndPlatform(email, "google")
                    .orElseThrow(() -> new RuntimeException("Social account not found"));

            // Get uploads playlist ID
            ChannelListResponse channelResponse = youTubeApiService.getMyChannels(socialAccount.getAccessToken());
            String uploadsPlaylistId = channelResponse.getItems().get(0).getContentDetails().getRelatedPlaylists().getUploads();

            // Fetch recent videos
            List<Video> videos = youTubeApiService.getRecentVideos(socialAccount.getAccessToken(), uploadsPlaylistId);
            if (limit > 0 && videos.size() > limit) {
                videos = videos.subList(0, limit);
            }

            // Save videos and insights
            youTubeApiService.saveVideosAndInsights(videos, postService, insightService, socialAccount);

            // Build lightweight response payload
            record VideoInsightPayload(String id, String title, Long views, Long likes, Long comments, String thumbnailUrl) {}
            List<VideoInsightPayload> payload = videos.stream().map(v -> new VideoInsightPayload(
                    v.getId(),
                    v.getSnippet() != null ? v.getSnippet().getTitle() : null,
                    v.getStatistics() != null && v.getStatistics().getViewCount() != null ? v.getStatistics().getViewCount().longValue() : null,
                    v.getStatistics() != null && v.getStatistics().getLikeCount() != null ? v.getStatistics().getLikeCount().longValue() : null,
                    v.getStatistics() != null && v.getStatistics().getCommentCount() != null ? v.getStatistics().getCommentCount().longValue() : null,
                    v.getSnippet() != null && v.getSnippet().getThumbnails() != null && v.getSnippet().getThumbnails().getMedium() != null ? v.getSnippet().getThumbnails().getMedium().getUrl() : null
            )).toList();

            return ResponseEntity.ok(payload);
        } catch (GeneralSecurityException | RuntimeException | java.io.IOException e) {
            return ResponseEntity.status(500).body("Failed to fetch/save video insights: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete-data")
    public ResponseEntity<?> deleteYoutubeData(@AuthenticationPrincipal OAuth2User principal) {
        try {
            String email = principal.getAttribute("email");
            SocialAccount socialAccount = socialAccountRepository.findByUserEmailAndPlatform(email, "google")
                    .orElseThrow(() -> new RuntimeException("Social account not found"));

            // Delete all posts and insights for this social account
            List<com.contentforge.backend.model.Post> posts = postService.getPostsBySocialAccountId(socialAccount.getId());
            for (com.contentforge.backend.model.Post post : posts) {
                insightService.deleteInsightsByPostId(post.getId());
                postService.deletePost(post.getId());
            }

            return ResponseEntity.ok(Map.of("message", "YouTube data deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to delete YouTube data: " + e.getMessage()));
        }
    }
}

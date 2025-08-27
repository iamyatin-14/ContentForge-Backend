package com.contentforge.backend.service;

import com.contentforge.backend.model.Post;
import com.contentforge.backend.model.Insight;
import com.contentforge.backend.model.SocialAccount;
import org.springframework.stereotype.Service;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.youtube.YouTube;
import com.google.api.services.youtube.model.ChannelListResponse;
import com.google.api.services.youtube.model.PlaylistItem;
import com.google.api.services.youtube.model.PlaylistItemListResponse;
import com.google.api.services.youtube.model.Video;
import com.google.api.services.youtube.model.VideoListResponse;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class YouTubeApiService {

    private static final String APPLICATION_NAME = "ContentForge";

    public YouTube getYouTubeClient(String accessTokenString) throws GeneralSecurityException, IOException {
        AccessToken token = new AccessToken(accessTokenString, null);
        GoogleCredentials credentials = GoogleCredentials.create(token)
                .createScoped(Collections.singletonList("https://www.googleapis.com/auth/youtube.readonly"));

        return new YouTube.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    public ChannelListResponse getMyChannels(String accessToken) throws GeneralSecurityException, IOException {
        YouTube youtube = getYouTubeClient(accessToken);

        YouTube.Channels.List request = youtube.channels()
                .list("snippet,contentDetails,statistics")
                .setMine(true);

        return request.execute();
    }

    public List<Video> getRecentVideos(String accessToken, String uploadsPlaylistId) throws GeneralSecurityException, IOException {
        YouTube youtube = getYouTubeClient(accessToken);

        YouTube.PlaylistItems.List playlistRequest = youtube.playlistItems()
                .list("contentDetails")
                .setMaxResults(20L)
                .setPlaylistId(uploadsPlaylistId);

        PlaylistItemListResponse playlistResponse = playlistRequest.execute();

        List<String> videoIds = new ArrayList<>();
        for (PlaylistItem item : playlistResponse.getItems()) {
            videoIds.add(item.getContentDetails().getVideoId());
        }

        if (videoIds.isEmpty()) {
            return List.of();
        }

        YouTube.Videos.List videoRequest = youtube.videos()
                .list("snippet,statistics")
                .setId(String.join(",", videoIds));

        VideoListResponse videoResponse = videoRequest.execute();

        return videoResponse.getItems();
    }

    public void saveVideosAndInsights(List<Video> videos, PostService postService, InsightService insightService, SocialAccount socialAccount) {
        for (Video video : videos) {
            Post post = new Post();
            post.setPostId(video.getId());
            post.setCaption(video.getSnippet().getTitle());
            post.setType("video");
            post.setCreatedAt(Instant.parse(video.getSnippet().getPublishedAt().toStringRfc3339()));
            post.setUrl("https://www.youtube.com/watch?v=" + video.getId());
            post.setPlatform("youtube");
            post.setSocialAccount(socialAccount);

            Post savedPost = postService.savePost(post);

            Insight insight = new Insight();
            insight.setLikes(video.getStatistics().getLikeCount() != null ? video.getStatistics().getLikeCount().intValue() : 0);
            insight.setComments(video.getStatistics().getCommentCount() != null ? video.getStatistics().getCommentCount().intValue() : 0);
            insight.setViews(video.getStatistics().getViewCount() != null ? video.getStatistics().getViewCount().intValue() : 0);
            insight.setReach(null);
            insight.setImpressions(null);
            insight.setEngagementRate(null);
            insight.setFetchedAt(Instant.now());
            insight.setPost(savedPost);

            insightService.saveInsight(insight);
        }
    }
}

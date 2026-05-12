package com.YoutubeTools.Service;

import com.YoutubeTools.Model.SearchVideo;
import com.YoutubeTools.Model.Video;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class YouTubeService {
    private final WebClient.Builder webClientBuilder;

    @Value("${youtube.api.key}")
    private String apiKey;

    @Value("${youtube.api.base.url}")
    private String baseUrl;

    @Value("${youtube.api.max.related.videos}")
    private int maxRelatedVideos;

    public SearchVideo searchVideo(String videoTitle){
        List<String> videoIds = searchForVideosIds(videoTitle);
        if(videoIds.isEmpty()){
            return SearchVideo.builder()
                    .primaryVideo(null)
                    .relatedVideos(Collections.emptyList())
                    .build();
        }

        String primaryVideoId = videoIds.get(0);
        List<String> relatedVideoIds = videoIds.subList(1, Math.min(videoIds.size(), maxRelatedVideos));
        Video primaryVideo = getVideoById(primaryVideoId);

        List<Video> relatedVideos = new ArrayList<>();
        for (String id : relatedVideoIds){
            Video video = getVideoById(id);
            if(video != null){
                relatedVideos.add(video);
            }
        }

        return SearchVideo.builder()
                .primaryVideo(primaryVideo)
                .relatedVideos(relatedVideos)
                .build();
    }

    private List<String> searchForVideosIds(String videoTitle){
        SearchApiResponse response = webClientBuilder.baseUrl(baseUrl).build()
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search")
                        .queryParam("part", "snippet")
                        .queryParam("q", videoTitle)
                        .queryParam("type", "video")
                        .queryParam("maxResults", maxRelatedVideos)  // fixed: was maxResult
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(SearchApiResponse.class)
                .block();

        if (response == null || response.items == null){
            return Collections.emptyList();
        }

        List<String> videoIds = new ArrayList<>();
        for(SearchItem item : response.items){
            videoIds.add(item.id.videoId);
        }
        return videoIds;
    }
    public Video getVideoByIdPublic(String videoId) {
        return getVideoById(videoId);
    }

    private Video getVideoById(String videoId){
        VideoApiResponse response = webClientBuilder.baseUrl(baseUrl).build()
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/videos")
                        .queryParam("part", "snippet")
                        .queryParam("id", videoId)
                        .queryParam("key", apiKey)
                        .build())
                .retrieve()
                .bodyToMono(VideoApiResponse.class)
                .block();

        if (response == null || response.items == null || response.items.isEmpty()){
            return null;
        }

        VideoItem videoItem = response.items.get(0);

        if (videoItem.snippet == null){
            return null;
        }

        Snippet snippet = videoItem.snippet;
        return Video.builder()
                .id(videoId)
                .title(snippet.title)
                .channelTitle(snippet.channelTitle)
                .description(snippet.description)
                .publishedAt(snippet.publishedAt)
                .thumbnailUrl(snippet.thumbnails != null ? snippet.thumbnails.getBestThumbnail() : "")
                .tags(snippet.tags == null ? Collections.emptyList() : snippet.tags)
                .build();
    }

    @Data
    static class SearchApiResponse {
        List<SearchItem> items;
    }

    @Data
    static class SearchItem {
        Id id;
    }

    @Data
    static class Id {
        String videoId;
    }

    @Data
    static class VideoApiResponse {
        List<VideoItem> items;
    }

    @Data                          // fixed: was missing
    static class VideoItem {
        Snippet snippet;
    }

    @Data
    static class Snippet {
        String title;
        String description;
        String channelTitle;
        String publishedAt;
        List<String> tags;
        Thumbnails thumbnails;     // fixed: was String
    }

    @Data
    static class Thumbnails {
        Thumbnail maxres;          // fixed: was Thumbnails (self-referential)
        Thumbnail high;
        Thumbnail medium;
        Thumbnail _default;

        String getBestThumbnail(){
            if (maxres != null) return maxres.url;
            if (high != null) return high.url;
            if (medium != null) return medium.url;
            return _default != null ? _default.url : "";
        }
    }

    @Data
    static class Thumbnail {
        String url;
    }
}
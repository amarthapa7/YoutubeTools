package com.YoutubeTools.Controller;

import com.YoutubeTools.Model.Video;
import com.YoutubeTools.Service.YouTubeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/youtube")
@RequiredArgsConstructor
public class YoutubeVideoController {

    private final YouTubeService youTubeService;

    @GetMapping("/video-details")
    public String videoDetailsPage() {
        return "youtube/video-details";
    }

    @PostMapping("/video-details")
    public String getVideoDetails(@RequestParam("videoUrlOrId") String videoUrlOrId, Model model) {

        if (videoUrlOrId == null || videoUrlOrId.isEmpty()) {
            model.addAttribute("error", "Video ID or URL is required");
            return "youtube/video-details";
        }

        model.addAttribute("videoUrlOrId", videoUrlOrId); // preserve input in form

        String extractedId = extractVideoId(videoUrlOrId);

        try {
            Video video = youTubeService.getVideoByIdPublic(extractedId);
            if (video == null) {
                model.addAttribute("error", "No video found for that ID");
            } else {
                model.addAttribute("videoDetails", video); // template uses "videoDetails"
            }
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        return "youtube/video-details";
    }

    private String extractVideoId(String input) {
        // Handle https://youtu.be/VIDEO_ID?si=...
        if (input.contains("youtu.be/")) {
            String id = input.split("youtu.be/")[1];
            return id.contains("?") ? id.split("\\?")[0] : id;
        }
        // Handle https://www.youtube.com/watch?v=VIDEO_ID
        if (input.contains("v=")) {
            String id = input.split("v=")[1];
            return id.contains("&") ? id.split("&")[0] : id;
        }
        // Already a plain ID
        return input;
    }
}
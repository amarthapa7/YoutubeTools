package com.YoutubeTools.Controller;


import com.YoutubeTools.Model.SearchVideo;
import com.YoutubeTools.Model.SearchVideo;
import com.YoutubeTools.Service.YouTubeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/youtube")
public class YoutubeTagsController {

    @Autowired
    private YouTubeService youTubeService;

    @Value("${youtube.api.key}")
    private String apiKey;

    private boolean isApiKeyConfiguried(){
        return apiKey!=null && !apiKey.isEmpty();
    }
    @PostMapping("/search")
    public String videoTags(@RequestParam ("videoTitle") String videoTitle, Model model) {

        if (!isApiKeyConfiguried()) {
            model.addAttribute("error", "Api key is not configuried");
            return "home";
        }

        if (videoTitle == null || videoTitle.isEmpty()) {
            model.addAttribute("error", "Video Title is Required");
            return "home";
        }

        try {
            SearchVideo results = youTubeService.searchVideo(videoTitle);
            model.addAttribute("primaryVideo", results.getPrimaryVideo());
            model.addAttribute("relatedVideos", results.getRelatedVideos());
            return "home";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "home";
        }
    }
}

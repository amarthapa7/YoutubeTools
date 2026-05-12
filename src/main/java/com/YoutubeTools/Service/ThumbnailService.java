package com.YoutubeTools.Service;

import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ThumbnailService {

    public String extractVideoId(String videoUrlOrId) {
        if (videoUrlOrId == null || videoUrlOrId.isEmpty()) {
            return null;
        }

        if (videoUrlOrId.matches("[a-zA-Z0-9_-]{11}")) {
            return videoUrlOrId;
        }

        String pattern =
                "(?:https?://)?(?:www\\.)??" +
                        "(?:youtube\\.com/(?:watch\\?v=|shorts/|embed/)" +
                        "|youtu\\.be/)" +
                        "([a-zA-Z0-9_-]{11})";
        Pattern compiledPattern = Pattern.compile(pattern);
        Matcher matcher = compiledPattern.matcher(videoUrlOrId);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return null;
    }
}
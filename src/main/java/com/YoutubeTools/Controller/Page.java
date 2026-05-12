package com.YoutubeTools.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class Page {
    @GetMapping({"/","home"})
    public String home(){
        return "home";
    }
}

package com.example.scraperweb.controller;

import com.example.scraperweb.service.ImageScraperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//@Controller
//public class MainController {
//
//    @GetMapping("/")
//    public String home(Model model) {
//        model.addAttribute("title", "Головна сторінка");
//        return "home";
//    }
//}

@RestController
@RequestMapping("/api")
public class MainController {

    @Autowired
    ImageScraperService imageScraperService;

    @GetMapping("/scraper")
    public List<String> scraperImages(@RequestParam String url){
        return imageScraperService.scraperImagesFromUrl(url);
    }


}
package com.example.scraperweb.controller;

import com.example.scraperweb.service.ImageDownloadService;
import com.example.scraperweb.service.ImageScraperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ScrapingController {

    @Autowired
    ImageScraperService imageScraperService;

    @Autowired
    ImageDownloadService imageDownloadService;

    @GetMapping("/scraper")
    public List<String> scraperImages(@RequestParam String url){
        return imageScraperService.scraperImagesFromUrl(url);
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadImages(@RequestParam String url) {
        return imageDownloadService.downloadImageByUrl(url);
    }
}
package com.example.scraperweb.controller;

import com.example.scraperweb.service.ImageScraperService;
import com.example.scraperweb.service.ImageStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
public class HashController {

    @Autowired
    ImageStorageService imageStorageService;

    @GetMapping("/hashes")
    public Set<String> getHashes() {
        return imageStorageService.getHashCache();
    }
}

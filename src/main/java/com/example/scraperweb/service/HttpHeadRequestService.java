package com.example.scraperweb.service;

import org.springframework.stereotype.Service;

import java.net.HttpURLConnection;
import java.net.URL;

@Service
public class HttpHeadRequestService {
    private static final int MAX_SIZE_IMAGE = 100 * 1024;

    protected  boolean isImageLargerThan(String imgAdd) {
        try{
            URL url = new URL(imgAdd);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.connect();

            int connectionLength = connection.getContentLength();
            connection.disconnect();

            return connectionLength != -1 && connectionLength > MAX_SIZE_IMAGE;
        }
        catch (Exception e){
            return false;
        }
    }
}

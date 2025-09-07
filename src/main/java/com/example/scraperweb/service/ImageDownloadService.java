package com.example.scraperweb.service;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.UUID;

@Service
public class ImageDownloadService {
    public ResponseEntity<byte[]> downloadImageByUrl (String url){
        try {
            URL urlImg = new URL(url);
            String fileName = UUID.randomUUID() + ".jpg";
            byte[] imageBytes;
            try (InputStream is = urlImg.openStream()) {
                imageBytes = is.readAllBytes();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(imageBytes);

        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest()
                    .body(("Неправильний URL: " + e.getMessage()).getBytes());
        } catch (IOException e) {
            return ResponseEntity.status(500)
                    .body(("Не вдалося завантажити зображення: " + e.getMessage()).getBytes());
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(("Сталася помилка: " + e.getMessage()).getBytes());
        }
    }
}

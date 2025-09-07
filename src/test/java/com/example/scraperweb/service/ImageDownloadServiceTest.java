package com.example.scraperweb.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class ImageDownloadServiceTest {

    private final ImageDownloadService imageDownloadService = new ImageDownloadService();

    @Test
    void testDownloadImageByUrl_success(){
        String url = "https://www.diamondpet.com/wp-content/uploads/2023/07/brown-chihuahua-standing-in-grass-071723.jpg";

        ResponseEntity<byte[]> response = imageDownloadService.downloadImageByUrl(url);

        assertEquals(HttpStatus.OK,response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length > 0);
        assertTrue(response.getHeaders().getFirst("Content-Disposition").contains(".jpg"));
    }

    @Test
    void testDownloadImageByUrl_invalidURL(){
        String url = "htp://wrong-url";

        ResponseEntity<byte[]> response = imageDownloadService.downloadImageByUrl(url);
        assertEquals(HttpStatus.BAD_REQUEST,response.getStatusCode());
        assertNotNull(response.getBody());
        String bodyStr = new String(response.getBody());
        assertTrue(bodyStr.contains("Неправильний URL"));
    }

    @Test
    void testDownloadImageByUrl_ioException() {
        String badUrl = "https://example.com/nonexistent.jpg";

        ResponseEntity<byte[]> response = imageDownloadService.downloadImageByUrl(badUrl);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,response.getStatusCode());
        assertNotNull(response.getBody());
        String bodyStr = new String(response.getBody());
        assertTrue(bodyStr.contains("Не вдалося завантажити зображення")
                || bodyStr.contains("Сталася помилка"));
    }
}
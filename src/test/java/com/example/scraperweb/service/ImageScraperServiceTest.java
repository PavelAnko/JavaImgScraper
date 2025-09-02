package com.example.scraperweb.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import javax.lang.model.util.Elements;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ImageScraperServiceTest {
    @Mock
    private HttpHeadRequestService httpHeadRequestService;

    @InjectMocks
    private ImageScraperService imageScraperService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testOnlyValidImagesReturned_byHtmlSrc() throws Exception {
        String html = "<html><body>" +
                "<img src='https://example.com/image1.jpg'/>" +
                "<img src='https://example.com/image2.jpg'/>" +
                "</body></html>";
        Document document = Jsoup.parse(html);

        when(httpHeadRequestService.isImageLargerThan("https://example.com/image1.jpg")).thenReturn(true);
        when(httpHeadRequestService.isImageLargerThan("https://example.com/image2.jpg")).thenReturn(false);

        List<String> result = imageScraperService.collectImagesByHtmlSrc(document);

        assertEquals(1, result.size());
        assertTrue(result.contains("https://example.com/image1.jpg"));
    }

    @Test
    void testOnlyValidImagesReturned_byCssStyle() throws Exception {
        // Створюємо локальний HTML документ
        String html = "<html><body>" +
                "<div style=\"background-image: url('https://example.com/bg1.jpg');\"></div>" +
                "<div style=\"background-image: url('https://example.com/bg2.jpg');\"></div>" +
                "</body></html>";
        Document document = Jsoup.parse(html);

        when(httpHeadRequestService.isImageLargerThan("https://example.com/bg1.jpg")).thenReturn(true);
        when(httpHeadRequestService.isImageLargerThan("https://example.com/bg2.jpg")).thenReturn(false);

        List<String> result = imageScraperService.collectImagesByCssUrl(document);

        assertEquals(1, result.size());
        assertTrue(result.contains("https://example.com/bg1.jpg"));

        assertEquals(1, result.size());
        assertFalse(result.contains("https://example.com/bg2.jpg"));
    }

    @Test
    void testExtractBackgroundImages_multipleUrls() {
        String style = "background-image: url('https://example.com/1.jpg'), url(\"https://example.com/2.jpg\")";
        List<String> urls = imageScraperService.extractBackgroundImages(style);

        assertEquals(2, urls.size());
        assertTrue(urls.contains("https://example.com/1.jpg"));
        assertTrue(urls.contains("https://example.com/2.jpg"));
    }

    @Test
    void testCollectImagesByCssUrl_emptyDocument() throws Exception {
        Document doc = Jsoup.parse("<html><body></body></html>");
        List<String> result = imageScraperService.collectImagesByCssUrl(doc);
        assertTrue(result.isEmpty());
    }
}
package com.example.scraperweb.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ImageScraperService {

    private final HttpHeadRequestService httpHeadRequestService;
    private final ImageStorageService imageStorageService;

    private final ExecutorService executorService = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

    public ImageScraperService(HttpHeadRequestService httpHeadRequestService, ImageStorageService imageStorageService) {
        this.httpHeadRequestService = httpHeadRequestService;
        this.imageStorageService = imageStorageService;
    }

    public List<String> scraperImagesFromUrl(String url){
        try {
            Document doc = Jsoup.connect(url).get();

            Future<List<String>> htmlImagesFuture = executorService.submit(() -> collectImagesByHtmlSrc(doc));
            Future<List<String>> cssImagesFuture = executorService.submit(() -> collectImagesByCssUrl(doc));

            List<String> allImages = new ArrayList<>();
            allImages.addAll(htmlImagesFuture.get());
            allImages.addAll(cssImagesFuture.get());

            for (String imgUrl : allImages) {
                try (InputStream in = new URL(imgUrl).openStream()) {
                    byte[] imageBytes = in.readAllBytes();
                    String fileName = Paths.get(new URI(imgUrl).getPath()).getFileName().toString();

                    String result = imageStorageService.saveImageToBucket(fileName, imageBytes);
                    System.out.println(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                } catch (NoSuchAlgorithmException e) {
                    throw new RuntimeException(e);
                }
            }

            return allImages;

        } catch (RuntimeException | IOException | ExecutionException | InterruptedException e) {
            throw new RuntimeException("Failed to scrape images", e);
        }
    }

    protected List<String> collectImagesByHtmlSrc(Document doc){
        List<Future<String>> futureImagesUrls = new ArrayList<>();
        Elements images = doc.select("img[src]");
        for (Element img : images) {
            String imgAdd = img.absUrl("src");
            futureImagesUrls.add(executorService.submit(() -> httpHeadRequestService.isImageLargerThan(imgAdd) ? imgAdd : null));
        }
        return collectValidUrls(futureImagesUrls);
    }

    protected List<String> collectImagesByCssUrl(Document doc) {
        List<Future<String>> futureImagesUrls = new ArrayList<>();
        Elements elementsWithStyle = doc.select("[style]");
        for (Element element : elementsWithStyle) {
            String style = element.attr("style");
            List<String> bgImages = extractBackgroundImages(style);
            for (String bhImg : bgImages){
                futureImagesUrls.add(executorService.submit(() -> httpHeadRequestService.isImageLargerThan(bhImg) ? bhImg : null));
            }
        }
        return collectValidUrls(futureImagesUrls);
    }

    protected List<String> collectValidUrls(List<Future<String>> futureImagesUrls) {
        List<String> validUrls = new ArrayList<>();
        for (Future<String> future : futureImagesUrls) {
            try{
                String result = future.get();
                if (result != null) {
                    validUrls.add(result);
                }
            } catch (ExecutionException | InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        return validUrls;
    }

    protected List<String> extractBackgroundImages(String style) {
        List<String> urls = new ArrayList<>();

        if (style == null || style.isEmpty()) {
            return urls;
        }

        Pattern pattern = Pattern.compile("url\\(['\"]?(.*?)['\"]?\\)");
        Matcher matcher = pattern.matcher(style);

        while (matcher.find()) {
            String url = matcher.group(1).trim();
            urls.add(url);
        }

        return urls;
    }
}



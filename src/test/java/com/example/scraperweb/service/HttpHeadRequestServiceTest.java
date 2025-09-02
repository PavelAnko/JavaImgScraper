package com.example.scraperweb.service;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HttpHeadRequestServiceTest {

    @Test
    void TestIsImageLargerThan_maxSize() throws IOException {
        HttpURLConnection httpURLConnection = mock(HttpURLConnection.class);
        URL urlMock = mock(URL.class);

        when(urlMock.openConnection()).thenReturn(httpURLConnection);
        when(httpURLConnection.getContentLength()).thenReturn(200*1024);

        HttpHeadRequestService service = new HttpHeadRequestService(){
            protected boolean isImageLargerThan(String imgAdd){
                try{
                    HttpURLConnection connection = (HttpURLConnection) urlMock.openConnection();
                    connection.setRequestMethod("HEAD");
                    connection.connect();
                    int connectionLength = connection.getContentLength();
                    connection.disconnect();
                    return connectionLength != -1 && connectionLength > 100 * 1024;
                }
                catch(Exception e){
                    return false;
                }
            }
        };
        assertTrue(service.isImageLargerThan("any-url"));
    }

    @Test
    void TestIsImageLargerThan_smallSize() throws IOException {
        HttpURLConnection httpURLConnection = mock(HttpURLConnection.class);
        URL urlMock = mock(URL.class);

        when(urlMock.openConnection()).thenReturn(httpURLConnection);
        when(httpURLConnection.getContentLength()).thenReturn(50 * 1024);

        HttpHeadRequestService service = new HttpHeadRequestService() {
            protected boolean isImageLargerThan(String imgAdd) {
                try {
                    HttpURLConnection connection = (HttpURLConnection) urlMock.openConnection();
                    connection.setRequestMethod("HEAD");
                    connection.connect();

                    int connectionLength = connection.getContentLength();
                    connection.disconnect();

                    return connectionLength != -1 && connectionLength > 100 * 1024;
                } catch (Exception e) {
                    return false;
                }
            }
        };
        assertFalse(service.isImageLargerThan("any-url"));
    }
}
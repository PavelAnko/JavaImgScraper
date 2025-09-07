package com.example.scraperweb.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ImageStorageService {
    private S3Client s3Client;

    @Value("${minio.bucket}")
    private String bucketName;

    private final Set<String> hashCache = ConcurrentHashMap.newKeySet();

    public ImageStorageService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    @PostConstruct
    public void init() {
        loadHashesFromBucket();
    }

    public String saveImageToBucket(String fileName, byte[] content) throws NoSuchAlgorithmException {
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        String hashSHA = bytesTo32(messageDigest.digest(content)).toLowerCase(Locale.ROOT);

        if(hashCache.contains(hashSHA)){
            return "Image already exists in cache:" + fileName;
        }

        try{
            s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key("hashes/" + hashSHA)
                    .build());
            hashCache.add(hashSHA);
            return "Image already exists in MinIO:" + fileName;
        }
        catch (S3Exception e){
        }

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .contentType("image/jpeg")
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(content));

        s3Client.putObject(PutObjectRequest.builder()
                .bucket(bucketName)
                .key("hashes/" + hashSHA)
                .contentType("text/plain")
                .build(),
            RequestBody.fromBytes(new byte[0]));
        hashCache.add(hashSHA);

        return "Image '" + fileName + "' uploaded successfully";
    }

    public void loadHashesFromBucket(){
        String сontinuationToken = null;
        do{
            ListObjectsV2Request.Builder requestBuilder = ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .prefix("hashes/");

            if(сontinuationToken != null){
                requestBuilder.continuationToken(сontinuationToken);
            }

            ListObjectsV2Response response = s3Client.listObjectsV2(requestBuilder.build());

            response.contents().forEach(s3Object -> {
                String hashKey = s3Object.key().replace("hashes/", "");
                if (!hashKey.isEmpty()) {
                    hashCache.add(hashKey);
                }
            });

            сontinuationToken = response.nextContinuationToken();
        }
        while (сontinuationToken != null);
    }

    public static String bytesTo32 (byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public Set<String> getHashCache() {
        return hashCache;
    }
}

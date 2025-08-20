package com.nuMoni.utils;

import ch.qos.logback.core.util.FileUtil;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.UUID;


@Component
public class S3Utill {

    @Value("${aws.s3.bucketName}")
    private String bucketName;

    @Value("${aws.s3.baseUrl}")
    private String baseUrl;


    private final S3Presigner presigner;


    public S3Utill(@Value("${aws.s3.region}") String region) {

        this.presigner = S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }


    public String getImageUrl(String key) {
        if (key != null && !key.isEmpty()) {
            var getReq = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            var presignReq = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(15))
                    .getObjectRequest(getReq)
                    .build();

            String url = presigner.presignGetObject(presignReq)
                    .url()
                    .toString();
            return url;
        } else {
            return null;
        }
    }


    public String uploadtoS3(File file) {

        Region yourRegion = Region.EU_WEST_1;

        S3Client s3Client = S3Client.builder()
                .region(yourRegion)
                .build();

        String uniqueIdentifier = UUID.randomUUID().toString();

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(uniqueIdentifier + "_" + file.getName())
                .build();

        RequestBody requestBody;
        try {
            requestBody = RequestBody.fromInputStream(FileUtils.openInputStream(file), file.length());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        PutObjectResponse response = s3Client.putObject(putObjectRequest, requestBody);
        if (response != null && response.eTag() != null) {
            System.out.println(" s3 Path == ");
            return uniqueIdentifier + "_" + file.getName();
        } else {
            return null;
        }
    }
}

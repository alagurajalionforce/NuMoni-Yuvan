package com.nuMoni.utils;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ConvertPdfToJpg {

    @Value("${aws.s3.bucketName}")
    private String bucketName;

    Region yourRegion = Region.EU_WEST_1;


    public List<String> convertPdfToJpgAndUpload(MultipartFile file) throws IOException {
        List<String> fileNames = new ArrayList<>();

        // Convert PDF to JPG
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);

            for (int page = 0; page < document.getNumberOfPages(); ++page) {
                BufferedImage image = pdfRenderer.renderImageWithDPI(page, 300, ImageType.RGB);

                // Convert BufferedImage to ByteArray
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(image, "jpg", baos);
                byte[] imageBytes = baos.toByteArray();


                // Upload to S3
                S3Client s3Client = S3Client.builder()
                        .region(yourRegion)
                        .build();

                String fileName = UUID.randomUUID() + "_page_" + (page + 1) + ".jpg";

                PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(fileName)
                        .build();

                try {
                    PutObjectResponse response = s3Client.putObject(putObjectRequest, RequestBody.fromBytes(imageBytes));

                    if(response!=null && response.eTag() != null) {
                        fileNames.add(fileName);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                    return null;
                }
            }
            return fileNames;
        }
    }
}
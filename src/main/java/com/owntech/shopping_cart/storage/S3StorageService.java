package com.owntech.shopping_cart.storage;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class S3StorageService {

    private final S3Client s3Client;

    @Value("${AWS_S3_BUCKET_NAME}")
    private String bucketName;

    @Value("${AWS_REGION}")
    private String awsRegion;

    public S3StorageService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public String uploadFile(MultipartFile file, String folder) throws Exception {
        String originalName = file.getOriginalFilename();
        String safeName = originalName == null ? UUID.randomUUID().toString()
                : originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String fileName = UUID.randomUUID().toString() + "_" + safeName;
        String key = (folder == null || folder.isBlank()) ? fileName : folder + "/" + fileName;

        PutObjectRequest por = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(por, RequestBody.fromBytes(file.getBytes()));

        // Return public URL (virtual-hosted style)
        String encodedKey = URLEncoder.encode(key, StandardCharsets.UTF_8.toString()).replace("+", "%20");
        return "https://" + bucketName + ".s3." + awsRegion + ".amazonaws.com/" + encodedKey;
    }

    public String deleteFile(String fileUrl, String folder) {
        try {
            // fileUrl expected to end with key; if full URL provided, extract key
            String key = fileUrl;
            if (fileUrl.startsWith("http")) {
                int idx = fileUrl.indexOf(bucketName);
                if (idx >= 0) {
                    key = fileUrl.substring(idx + bucketName.length() + 1); // after bucketName/
                } else {
                    // fallback: take last segment
                    key = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
                }
            }
            if (folder != null && !folder.isBlank() && !key.startsWith(folder + "/")) {
                key = folder + "/" + key;
            }

            DeleteObjectRequest dor = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.deleteObject(dor);
            return "Deleted: " + key;
        } catch (Exception e) {
            e.printStackTrace();
            return "Error deleting file: " + e.getMessage();
        }
    }
}

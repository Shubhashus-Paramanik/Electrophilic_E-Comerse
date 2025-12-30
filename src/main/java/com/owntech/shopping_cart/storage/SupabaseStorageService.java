package com.owntech.shopping_cart.storage;

import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;



@Service
public class SupabaseStorageService {
     @Value("${SUPABASE_URL}")
    private String supabaseUrl;

    @Value("${SUPABASE_KEY}")
    private String supabaseKey;

    // 👇 Uploads file to given bucket and returns PUBLIC URL
    public String uploadFile(MultipartFile file, String bucketName) throws Exception {

        // 💡 Sanitize file name to avoid errors (spaces, special chars, etc)
        String originalName = file.getOriginalFilename();
        String safeName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_"); // convert illegal characters
        String fileName = UUID.randomUUID().toString() + "_" + safeName;


        String uploadUrl = supabaseUrl + "/storage/v1/object/" + bucketName + "/" + fileName;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uploadUrl))
                .header("apikey", supabaseKey)
                .header("Authorization", "Bearer " + supabaseKey)
                .header("Content-Type", file.getContentType())
                .PUT(BodyPublishers.ofByteArray(file.getBytes()))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            // 📌 return PUBLIC URL to store in DB
            return supabaseUrl + "/storage/v1/object/public/" + bucketName + "/" + fileName;
        }
        
 //Failed
        throw new RuntimeException("Upload failed! Status: " + response.statusCode() + " -> " + response.body());
    }


    // delete image from the buckets
    public String deleteFile(String fileUrl, String bucket) {
       try {
        // Extract only the file name from full URL
        String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);

        String deleteUrl = supabaseUrl + "/storage/v1/object/" + bucket + "/" + fileName;

        HttpURLConnection conn = (HttpURLConnection) new URL(deleteUrl).openConnection();
        conn.setRequestMethod("DELETE");
        conn.setRequestProperty("Authorization", "Bearer " + supabaseKey);
        conn.setRequestProperty("apikey", supabaseKey);

        int responseCode = conn.getResponseCode();
        return "Supabase delete status: " + responseCode;

    } catch (Exception e) {
        e.printStackTrace();
        return "Error deleting file: " + e.getMessage();
    }
}



}

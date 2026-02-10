package com.carrental.service;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.firebase.FirebaseApp;
import com.google.firebase.cloud.StorageClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * Service for Firebase Storage operations
 * Handles image uploads and URL generation
 * 
 * Gracefully handles case when Firebase is not configured
 */
@Service
public class FirebaseStorageService {

    @Value("${firebase.storage.bucket:}")
    private String bucketName;

    @Value("${firebase.enabled:false}")
    private boolean firebaseEnabled;

    /**
     * Check if Firebase is available
     */
    private boolean isFirebaseAvailable() {
        if (!firebaseEnabled) {
            return false;
        }
        if (bucketName == null || bucketName.isEmpty()) {
            return false;
        }
        try {
            // Check if Firebase is initialized
            return !FirebaseApp.getApps().isEmpty() && 
                   StorageClient.getInstance() != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Upload image to Firebase Storage and return public download URL
     * 
     * @param file MultipartFile to upload
     * @param folder Folder path in storage (e.g., "cars")
     * @return Public download URL
     * @throws IOException if upload fails or Firebase is not configured
     */
    public String uploadImage(MultipartFile file, String folder) throws IOException {
        // Check if Firebase is available
        if (!isFirebaseAvailable()) {
            throw new IOException("Firebase Storage is not configured. Please configure Firebase to upload images.");
        }

        // Validate file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty or null");
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("File must be an image");
        }

        // Validate file size (max 5MB)
        long maxSize = 5 * 1024 * 1024; // 5MB
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("File size exceeds 5MB limit");
        }

        try {
            // Get Firebase Storage instance
            Storage storage = StorageClient.getInstance().bucket().getStorage();

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = folder + "/" + UUID.randomUUID().toString() + extension;

            // Create blob info with public read access
            BlobId blobId = BlobId.of(bucketName, fileName);
            BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                    .setContentType(contentType)
                    .setContentDisposition("inline")
                    .build();

            // Upload file
            Blob blob = storage.create(blobInfo, file.getBytes());

            // Return public download URL
            // Firebase Storage public URL format: https://firebasestorage.googleapis.com/v0/b/{bucket}/o/{path}?alt=media
            String encodedPath = java.net.URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
            return String.format("https://firebasestorage.googleapis.com/v0/b/%s/o/%s?alt=media", 
                    bucketName, encodedPath);
        } catch (Exception e) {
            throw new IOException("Failed to upload image to Firebase Storage: " + e.getMessage(), e);
        }
    }

    /**
     * Delete image from Firebase Storage
     * 
     * @param imageUrl Full URL of the image to delete
     * @return true if deleted successfully, false otherwise
     */
    public boolean deleteImage(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return false;
        }

        // Check if Firebase is available
        if (!isFirebaseAvailable()) {
            System.out.println("⚠️ Firebase not configured - skipping image deletion");
            return false;
        }

        try {
            // Extract file path from URL
            // Firebase Storage URLs format: https://firebasestorage.googleapis.com/v0/b/{bucket}/o/{path}?alt=media
            String filePath = extractFilePathFromUrl(imageUrl);
            if (filePath == null) {
                return false;
            }

            // Get Firebase Storage instance
            Storage storage = StorageClient.getInstance().bucket().getStorage();

            // Delete blob
            BlobId blobId = BlobId.of(bucketName, filePath);
            boolean deleted = storage.delete(blobId);

            return deleted;
        } catch (Exception e) {
            System.err.println("Error deleting image from Firebase Storage: " + e.getMessage());
            return false;
        }
    }

    /**
     * Extract file path from Firebase Storage URL
     * 
     * @param url Firebase Storage URL
     * @return File path or null if extraction fails
     */
    private String extractFilePathFromUrl(String url) {
        try {
            // Handle different URL formats
            if (url.contains("/o/")) {
                // Format: https://firebasestorage.googleapis.com/v0/b/{bucket}/o/{path}?alt=media
                int startIndex = url.indexOf("/o/") + 3;
                int endIndex = url.indexOf("?");
                if (endIndex == -1) {
                    endIndex = url.length();
                }
                String encodedPath = url.substring(startIndex, endIndex);
                // Decode URL encoding
                return java.net.URLDecoder.decode(encodedPath, "UTF-8");
            } else if (url.contains("gs://")) {
                // Format: gs://bucket/path
                return url.substring(url.indexOf("/", 5) + 1);
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}

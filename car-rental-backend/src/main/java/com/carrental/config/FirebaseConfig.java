package com.carrental.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Firebase Configuration
 * Initializes Firebase Admin SDK for Storage operations (OPTIONAL)
 * 
 * Backend will start normally even if Firebase is disabled or misconfigured.
 * Image upload will return error if Firebase is not available.
 * 
 * Configuration:
 * - firebase.enabled: Set to true to enable Firebase (default: false)
 * - firebase.service-account.path: Path to service account JSON file
 * - firebase.storage.bucket: Firebase Storage bucket name
 */
@Configuration
public class FirebaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseConfig.class);

    @Value("${firebase.enabled:false}")
    private boolean firebaseEnabled;

    @Value("${firebase.service-account.path:firebase-service-account.json}")
    private String serviceAccountPath;

    @Value("${firebase.storage.bucket:}")
    private String storageBucket;

    private static boolean isInitialized = false;

    /**
     * Initialize Firebase App on startup (OPTIONAL)
     * Does not throw exception if Firebase is disabled or misconfigured
     */
    @PostConstruct
    public void initialize() {
        // Check if Firebase is enabled
        if (!firebaseEnabled) {
            logger.info("Firebase is disabled. Image upload functionality will not be available.");
            isInitialized = false;
            return;
        }

        logger.info("Firebase is enabled. Attempting to initialize...");

        try {
            // Check if bucket name is configured
            if (storageBucket == null || storageBucket.trim().isEmpty()) {
                logger.error("Firebase Storage bucket not configured. Please set 'firebase.storage.bucket' in application.properties. Image upload will be disabled.");
                isInitialized = false;
                return;
            }

            // Check if Firebase is already initialized
            if (!FirebaseApp.getApps().isEmpty()) {
                logger.info("Firebase already initialized");
                isInitialized = true;
                return;
            }

            // Try to load service account file
            InputStream serviceAccount = null;
            boolean fileFound = false;

            try {
                // Try to load from classpath first (for JAR deployment)
                try {
                    ClassPathResource resource = new ClassPathResource(serviceAccountPath);
                    if (resource.exists()) {
                        serviceAccount = resource.getInputStream();
                        fileFound = true;
                        logger.debug("Found Firebase service account file in classpath: {}", serviceAccountPath);
                    }
                } catch (Exception e) {
                    logger.debug("Service account file not found in classpath: {}", serviceAccountPath);
                }

                // If not found in classpath, try file system (for development)
                if (!fileFound) {
                    try {
                        serviceAccount = new FileInputStream(serviceAccountPath);
                        fileFound = true;
                        logger.debug("Found Firebase service account file in filesystem: {}", serviceAccountPath);
                    } catch (Exception e) {
                        logger.debug("Service account file not found in filesystem: {}", serviceAccountPath);
                    }
                }

                // If file not found, log error but don't crash
                if (!fileFound || serviceAccount == null) {
                    logger.error("Firebase service account file not found: {}. " +
                            "Please ensure the file exists in classpath (src/main/resources) or provide absolute path. " +
                            "Image upload will be disabled. Backend will continue to run normally.", serviceAccountPath);
                    isInitialized = false;
                    return;
                }

                // Initialize Firebase with credentials
                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .setStorageBucket(storageBucket)
                        .build();

                FirebaseApp.initializeApp(options);
                isInitialized = true;
                logger.info("Firebase initialized successfully. Storage bucket: {}", storageBucket);

            } finally {
                // Always close the input stream
                if (serviceAccount != null) {
                    try {
                        serviceAccount.close();
                    } catch (IOException e) {
                        logger.warn("Failed to close service account input stream: {}", e.getMessage());
                    }
                }
            }

        } catch (IOException e) {
            logger.error("Failed to initialize Firebase due to IO error: {}. Image upload will be disabled. Backend will continue to run normally.", e.getMessage());
            isInitialized = false;
        } catch (Exception e) {
            logger.error("Failed to initialize Firebase: {}. Image upload will be disabled. Backend will continue to run normally.", e.getMessage(), e);
            isInitialized = false;
        }
    }

    /**
     * Check if Firebase is initialized and available
     * @return true if Firebase is ready to use
     */
    public static boolean isFirebaseAvailable() {
        return isInitialized && !FirebaseApp.getApps().isEmpty();
    }
}

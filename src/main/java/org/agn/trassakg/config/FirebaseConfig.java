package org.agn.trassakg.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;
import java.io.InputStream;

@Configuration
@Slf4j
public class FirebaseConfig {

    @Value("${app.firebase-service-account-path}")
    private String serviceAccountPath;

    private final ResourceLoader resourceLoader;

    public FirebaseConfig(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @PostConstruct
    public void initializeFirebase() {
        if (FirebaseApp.getApps().isEmpty()) {
            try {
                Resource resource = resourceLoader.getResource("classpath:" + serviceAccountPath);
                // Fallback if not found in classpath (e.g., from external file path)
                if (!resource.exists()) {
                    resource = resourceLoader.getResource("file:" + serviceAccountPath);
                }

                InputStream serviceAccount = resource.getInputStream();

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();

                FirebaseApp.initializeApp(options);
                log.info("Firebase application has been initialized.");
            } catch (IOException e) {
                log.error("Error initializing Firebase: {}", e.getMessage());
                // Depending on requirements, you might want to re-throw or handle more gracefully
                throw new RuntimeException("Failed to initialize Firebase Admin SDK", e);
            }
        }
    }
}

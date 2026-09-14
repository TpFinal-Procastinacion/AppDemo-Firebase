package com.ipm.firebase.demo.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

@Configuration
public class FirebaseAdminConfig {

    private static final Logger log = LoggerFactory.getLogger(FirebaseAdminConfig.class);

    @Value("${firebase.service-account-path:}")
    private String serviceAccountPath;

    @PostConstruct
    public void init() throws IOException {
        if (!FirebaseApp.getApps().isEmpty()) {
            return;
        }

        if (StringUtils.hasText(serviceAccountPath)) {
            FirebaseOptions.Builder optionsBuilder = FirebaseOptions.builder();
            try (InputStream serviceAccount = new FileInputStream(serviceAccountPath)) {
                optionsBuilder.setCredentials(GoogleCredentials.fromStream(serviceAccount));
            }
            FirebaseApp.initializeApp(optionsBuilder.build());
            return;
        }

        String adcPath = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
        if (StringUtils.hasText(adcPath)) {
            FirebaseOptions.Builder optionsBuilder = FirebaseOptions.builder();
            optionsBuilder.setCredentials(GoogleCredentials.getApplicationDefault());
            FirebaseApp.initializeApp(optionsBuilder.build());
            return;
        } else {
            log.warn("Firebase Admin no se inicializó: faltan credenciales. Definí FIREBASE_SERVICE_ACCOUNT_PATH o GOOGLE_APPLICATION_CREDENTIALS.");
        }
    }
}

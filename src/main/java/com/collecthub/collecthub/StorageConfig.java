package com.collecthub.collecthub;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import java.io.IOException;
import java.io.InputStream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

@Slf4j
@Configuration
public class StorageConfig {

    @Value("${firebase.json.path}")
    private String jsonPath;

    @Value("${firebase.json.file}")
    private String jsonFile;

    // En Render la llave se sube como "Secret File" y queda en /etc/secrets/
    @Value("${firebase.json.externo:/etc/secrets/firebase-credentials.json}")
    private String jsonExterno;

    @Bean
    public Storage storage() throws IOException {
        Resource resource = new FileSystemResource(jsonExterno);
        if (!resource.exists()) {
            resource = new ClassPathResource(jsonPath + "/" + jsonFile);
        }
        if (!resource.exists()) {

            log.warn("No se encontró {}/{} en resources. La subida de imágenes a Firebase no funcionará.",
                    jsonPath, jsonFile);
            return StorageOptions.getUnauthenticatedInstance().getService();
        }
        try (InputStream inputStream = resource.getInputStream()) {
            GoogleCredentials credentials = GoogleCredentials.fromStream(inputStream);
            return StorageOptions.newBuilder().setCredentials(credentials).build().getService();
        }
    }

}

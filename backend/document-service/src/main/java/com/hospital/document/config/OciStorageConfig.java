package com.hospital.document.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;

/**
 * Client pour l'API compatible S3 d'OCI Object Storage.
 * Authentification par "Customer Secret Key" (access key + secret key), fournie par variables d'environnement.
 * Remplace le SDK OCI natif, dont le client HTTP (Jersey) entrait en conflit avec le client Eureka.
 */
@Configuration
@ConditionalOnProperty(name = "app.storage.oci.enabled", havingValue = "true")
public class OciStorageConfig {

    @Bean
    public S3Client s3Client(
            @Value("${app.storage.oci.region}") String region,
            @Value("${app.storage.oci.namespace}") String namespace,
            @Value("${app.storage.oci.endpoint:}") String endpoint,
            @Value("${app.storage.oci.access-key}") String accessKey,
            @Value("${app.storage.oci.secret-key}") String secretKey) {
        String url = endpoint.isBlank()
                ? "https://" + namespace + ".compat.objectstorage." + region + ".oraclecloud.com"
                : endpoint;
        return S3Client.builder()
                .httpClient(UrlConnectionHttpClient.create())
                .region(Region.of(region))
                .endpointOverride(URI.create(url))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true)
                        .chunkedEncodingEnabled(false)
                        .build())
                .build();
    }
}

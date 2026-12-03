package com.hospital.document.config;

import com.oracle.bmc.auth.ConfigFileAuthenticationDetailsProvider;
import com.oracle.bmc.auth.InstancePrincipalsAuthenticationDetailsProvider;
import com.oracle.bmc.objectstorage.ObjectStorageClient;
import com.oracle.bmc.Region;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "app.storage.oci.enabled", havingValue = "true")
public class OciStorageConfig {
    @Bean
    public ObjectStorageClient objectStorageClient(
            @Value("${app.storage.oci.auth-mode:instance}") String authMode,
            @Value("${app.storage.oci.region}") String region,
            @Value("${app.storage.oci.profile:DEFAULT}") String profile) throws Exception {
        if ("config".equalsIgnoreCase(authMode)) {
            return ObjectStorageClient.builder().region(Region.fromRegionId(region))
                    .build(new ConfigFileAuthenticationDetailsProvider(profile));
        }
        return ObjectStorageClient.builder().region(Region.fromRegionId(region))
                .build(InstancePrincipalsAuthenticationDetailsProvider.builder().build());
    }
}

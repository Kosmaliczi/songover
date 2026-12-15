package io.github.kosmaliczi.songover.media.upload.application;

import jakarta.servlet.MultipartConfigElement;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;

@Configuration
@EnableConfigurationProperties(UploadProperties.class)
class UploadConfig {

    private static final DataSize MULTIPART_OVERHEAD = DataSize.ofMegabytes(1);

    @Bean
    MultipartConfigElement multipartConfigElement(UploadProperties properties) {
        long maxFileSize = properties.maxSize().toBytes();
        return new MultipartConfigElement("", maxFileSize, maxFileSize + MULTIPART_OVERHEAD.toBytes(), 0);
    }
}

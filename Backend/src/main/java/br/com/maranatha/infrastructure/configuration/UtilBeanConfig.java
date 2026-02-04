package br.com.maranatha.infrastructure.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.maranatha.application.utils.FileStorageUtil;

@Configuration
public class UtilBeanConfig {

    @Bean
    public FileStorageUtil fileStorageUtil() {
        return new FileStorageUtil();
    }
}

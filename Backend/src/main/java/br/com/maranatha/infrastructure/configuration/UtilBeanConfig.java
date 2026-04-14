package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.utils.CryptoUtil;
import br.com.maranatha.application.utils.QRCodeGeneratorUtil;
import br.com.maranatha.application.utils.SlugGeneratorUtil;
import br.com.maranatha.infrastructure.configuration.properties.SecurityProperties;
import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.maranatha.application.utils.FileStorageUtil;

@Configuration
public class UtilBeanConfig {

    @Bean
    public FileStorageUtil fileStorageUtil(StorageProperties storageProperties) {
        return new FileStorageUtil(storageProperties);
    }

    @Bean
    public SlugGeneratorUtil slugGeneratorUtil(){
        return new SlugGeneratorUtil();
    }

    @Bean
    public QRCodeGeneratorUtil qrCodeGeneratorUtil(){
        return new QRCodeGeneratorUtil();
    }

    @Bean
    public CryptoUtil cryptoUtil(SecurityProperties securityProperties){
        return new CryptoUtil(securityProperties);
    }

}

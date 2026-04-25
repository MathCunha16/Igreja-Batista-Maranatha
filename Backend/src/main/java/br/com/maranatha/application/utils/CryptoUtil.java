package br.com.maranatha.application.utils;

import br.com.maranatha.infrastructure.configuration.properties.SecurityProperties;
import br.com.maranatha.infrastructure.exception.CryptoInfrastructureException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class CryptoUtil {

    private final SecurityProperties securityProperties;

    private static final String HMAC_SHA256 = "HmacSHA256";

    public CryptoUtil(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    public String generateSignature(String data){
        try {
            SecretKeySpec secretKey = new SecretKeySpec(
                    securityProperties.getQrCodeSecret().getBytes(StandardCharsets.UTF_8),
                    HMAC_SHA256
            );
            Mac hmac = Mac.getInstance(HMAC_SHA256);
            hmac.init(secretKey);

            byte[] hash = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));

            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            throw new CryptoInfrastructureException("Error generating signature", e);
        }
    }

    public boolean isValid(String data, String signature) {
        if (signature == null || signature.isBlank()) {
            return false;
        }

        String expected = generateSignature(data);
        byte[] expectedBytes = Base64.getUrlDecoder().decode(expected);
        byte[] providedBytes;

        try {
            providedBytes = Base64.getUrlDecoder().decode(signature);
        } catch (IllegalArgumentException ex) {
            return false;
        }

        return MessageDigest.isEqual(expectedBytes, providedBytes);
    }
}

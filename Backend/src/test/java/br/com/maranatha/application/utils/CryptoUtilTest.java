package br.com.maranatha.application.utils;

import br.com.maranatha.infrastructure.configuration.properties.SecurityProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CryptoUtilTest {

    @Test
    @DisplayName("Should validate signature using constant-time-safe comparator")
    void shouldValidateSignature() {
        SecurityProperties properties = new SecurityProperties();
        properties.setQrCodeSecret("test-secret");
        CryptoUtil cryptoUtil = new CryptoUtil(properties);

        String data = "my-data";
        String signature = cryptoUtil.generateSignature(data);

        assertTrue(cryptoUtil.isValid(data, signature));
        assertFalse(cryptoUtil.isValid(data, signature + "tampered"));
        assertFalse(cryptoUtil.isValid(data, "not-base64"));
        assertFalse(cryptoUtil.isValid(data, null));
    }
}

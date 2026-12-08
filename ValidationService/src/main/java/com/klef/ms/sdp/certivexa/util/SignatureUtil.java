package com.klef.ms.sdp.certivexa.util;

	import java.nio.charset.StandardCharsets;
import java.security.Signature;
import java.security.PublicKey;
import java.security.KeyFactory;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SignatureUtil {

    private static final Logger logger =
            LoggerFactory.getLogger(SignatureUtil.class);

    @Value("${certivexa.security.public-key}")
    private String publicKeyString;

    private PublicKey getPublicKey() throws Exception {

        // Remove PEM headers and whitespace, if present
        String cleanedKey = publicKeyString
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        // Decode Base64 public key
        byte[] keyBytes = Base64.getDecoder().decode(cleanedKey);

        // Convert to RSA public key
        X509EncodedKeySpec keySpec =
                new X509EncodedKeySpec(keyBytes);

        KeyFactory keyFactory = KeyFactory.getInstance("RSA");

        return keyFactory.generatePublic(keySpec);
    }

    public boolean verifySignature(String data, String digitalSignature) {

        try {
            PublicKey publicKey = getPublicKey();

            Signature signature =
                    Signature.getInstance("SHA256withRSA");

            signature.initVerify(publicKey);

            signature.update(data.getBytes(StandardCharsets.UTF_8));

            // Remove accidental whitespace from signature
            String cleanedSignature = digitalSignature
                    .replaceAll("\\s", "");

            byte[] signatureBytes =
                    Base64.getDecoder().decode(cleanedSignature);

            return signature.verify(signatureBytes);

        } catch (Exception e) {

            // Log the error without exposing any key material
            logger.error("RSA signature verification error: {}",
                    e.getMessage());

            return false;
        }
    }
}
package com.klef.ms.sdp.certivexa.util;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;

public class DigitalSignatureUtil {

    private DigitalSignatureUtil() {
    }

    public static String generateSignature(
            String data,
            PrivateKey privateKey) {

        try {

            Signature signature =
                    Signature.getInstance("SHA256withRSA");

            signature.initSign(privateKey);

            signature.update(
                    data.getBytes(StandardCharsets.UTF_8)
            );

            byte[] signedData = signature.sign();

            return Base64.getEncoder()
                    .encodeToString(signedData);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to generate digital signature", e);
        }
    }
}
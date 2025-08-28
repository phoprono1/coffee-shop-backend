package com.cafemanagement.cafemanagementbackend.security;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.util.Base64;
import javax.crypto.SecretKey;

public class SecretKeyGenerator {
    public static void main(String[] args) {
        // Tạo một SecretKey ngẫu nhiên phù hợp với HS256
        SecretKey secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);

        // Mã hóa nó sang Base64 để lưu vào application.properties/yml
        String base64EncodedSecretKey = Base64.getEncoder().encodeToString(secretKey.getEncoded());
        System.out.println("Your new JWT Secret Key (Base64): " + base64EncodedSecretKey);

        // Xác nhận độ dài byte (HS256 cần 32 bytes)
        System.out.println("Decoded key length: " + Base64.getDecoder().decode(base64EncodedSecretKey).length + " bytes");
    }
}

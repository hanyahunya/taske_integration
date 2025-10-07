package com.hanyahunya.integration.infra.crypto;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class CryptoService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12; // 96 bits
    private static final int GCM_TAG_LENGTH = 16; // 128 bits

    private final SecretKey secretKey;

    public CryptoService(@Value("${crypto.secret-key}") String key) {
        if (key.length() != 32) {
            throw new IllegalArgumentException("암호화 키는 반드시 32바이트여야 합니다.");
        }
        this.secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
    }

    public String encrypt(String plainText) {
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            // IV(Initialization Vector)는 매번 새로 생성해야 보안에 안전
            byte[] iv = new byte[GCM_IV_LENGTH];
            new java.security.SecureRandom().nextBytes(iv);
            GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH * 8, iv);

            cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmParameterSpec);
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // IV와 암호문을 합쳐서 Base64로 인코딩하여 저장
            byte[] ivAndEncrypted = new byte[GCM_IV_LENGTH + encryptedBytes.length];
            System.arraycopy(iv, 0, ivAndEncrypted, 0, GCM_IV_LENGTH);
            System.arraycopy(encryptedBytes, 0, ivAndEncrypted, GCM_IV_LENGTH, encryptedBytes.length);

            return Base64.getEncoder().encodeToString(ivAndEncrypted);
        } catch (Exception e) {
            throw new RuntimeException("데이터 암호화에 실패했습니다.", e);
        }
    }

    public String decrypt(String encryptedText) {
        try {
            byte[] ivAndEncrypted = Base64.getDecoder().decode(encryptedText);

            // 저장된 값에서 IV와 순수 암호문을 분리
            byte[] iv = new byte[GCM_IV_LENGTH];
            System.arraycopy(ivAndEncrypted, 0, iv, 0, GCM_IV_LENGTH);

            byte[] encryptedBytes = new byte[ivAndEncrypted.length - GCM_IV_LENGTH];
            System.arraycopy(ivAndEncrypted, GCM_IV_LENGTH, encryptedBytes, 0, encryptedBytes.length);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH * 8, iv);

            cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmParameterSpec);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("데이터 복호화에 실패했습니다.", e);
        }
    }
}
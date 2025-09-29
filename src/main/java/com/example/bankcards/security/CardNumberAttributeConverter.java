package com.example.bankcards.security;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Converter
public class CardNumberAttributeConverter implements AttributeConverter<String, String> {

    private static final String ENV_KEY = "CARD_ENCRIPTION_KEY";
    private static final String ALGO = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private static final byte[] IV = "0123456789AB".getBytes();

    private final SecretKeySpec keySpec;

    public  CardNumberAttributeConverter() {
        String secretKey = System.getenv(ENV_KEY);
        if (secretKey == null || secretKey.length() < 16 ){
            secretKey = "0123456789abcdef";
        }
        keySpec = new SecretKeySpec(secretKey.substring(0, 16).getBytes(), "AES");
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        try {
            Cipher cipher = Cipher.getInstance(ALGO);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, IV);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, spec);
            byte[] encrypted = cipher.doFinal(attribute.getBytes());
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("Error encrypting card number: " + e);
        }
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        try{
            if(dbData == null) return null;
            Cipher cipher = Cipher.getInstance(ALGO);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, IV);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, spec);
            byte[] decoded = Base64.getDecoder().decode(dbData);
            byte[] decrypted = cipher.doFinal(decoded);
            return new String(decrypted);
        } catch (Exception e){
            throw new RuntimeException("Error decrypting card number: " + e);
        }
    }
}

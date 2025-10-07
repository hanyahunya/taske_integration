package com.hanyahunya.integration.infra.crypto;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.RequiredArgsConstructor;

@Converter
@RequiredArgsConstructor
public class CryptoConverter implements AttributeConverter<String, String> {

    private final CryptoService cryptoService;

    @Override
    public String convertToDatabaseColumn(String attribute) {
        // 엔티티의 필드 값(평문)을 암호화하여 DB 컬럼에 저장
        if (attribute == null || attribute.isEmpty()) {
            return null;
        }
        return cryptoService.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        // DB의 값(암호문)을 복호화하여 엔티티 필드로 변환
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        return cryptoService.decrypt(dbData);
    }
}
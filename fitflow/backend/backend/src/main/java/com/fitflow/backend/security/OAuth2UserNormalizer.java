package com.fitflow.backend.security;

import com.fitflow.backend.entity.AuthProvider;
import com.fitflow.backend.exception.CustomException;

import java.util.HashMap;
import java.util.Map;

public final class OAuth2UserNormalizer {

    private OAuth2UserNormalizer() {
    }

    public static Map<String, Object> normalize(String registrationId, Map<String, Object> attributes) {
        OAuth2Provider provider;
        try {
            provider = OAuth2Provider.valueOf(registrationId.toUpperCase());
        } catch (Exception e) {
            throw new CustomException("지원하지 않는 소셜 로그인입니다.");
        }

        return switch (provider) {
            case GOOGLE -> normalizeGoogle(provider.toAuthProvider(), attributes);
            case KAKAO -> normalizeKakao(provider.toAuthProvider(), attributes);
            case NAVER -> normalizeNaver(provider.toAuthProvider(), attributes);
        };
    }

    private static Map<String, Object> normalizeGoogle(AuthProvider provider, Map<String, Object> attributes) {
        String providerId = stringValue(attributes.get("sub"));
        String email = stringValue(attributes.get("email"));
        return normalized(provider, providerId, email, attributes);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> normalizeKakao(AuthProvider provider, Map<String, Object> attributes) {
        String providerId = stringValue(attributes.get("id"));

        Object accountObj = attributes.get("kakao_account");
        if (!(accountObj instanceof Map<?, ?> kakaoAccount)) {
            throw new CustomException("카카오 계정 정보를 가져오지 못했습니다.");
        }
        String email = stringValue(((Map<String, Object>) kakaoAccount).get("email"));

        return normalized(provider, providerId, email, attributes);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> normalizeNaver(AuthProvider provider, Map<String, Object> attributes) {
        Object responseObj = attributes.get("response");
        if (!(responseObj instanceof Map<?, ?> response)) {
            throw new CustomException("네이버 계정 정보를 가져오지 못했습니다.");
        }

        Map<String, Object> responseMap = (Map<String, Object>) response;
        String providerId = stringValue(responseMap.get("id"));
        String email = stringValue(responseMap.get("email"));
        return normalized(provider, providerId, email, responseMap);
    }

    private static Map<String, Object> normalized(AuthProvider provider,
                                                  String providerId,
                                                  String email,
                                                  Map<String, Object> rawAttributes) {
        if (providerId == null || providerId.isBlank()) {
            throw new CustomException("소셜 로그인 식별자를 가져오지 못했습니다.");
        }
        if (email == null || email.isBlank()) {
            throw new CustomException("이메일 제공 동의가 필요합니다.");
        }

        Map<String, Object> map = new HashMap<>();
        map.put("provider", provider.name());
        map.put("providerId", providerId);
        map.put("email", email);
        map.put("raw", rawAttributes);
        return map;
    }

    private static String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}

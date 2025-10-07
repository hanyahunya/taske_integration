package com.hanyahunya.integration.adapter.out.oauth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.hanyahunya.integration.application.port.out.LoadSocialCredentialPort;
import com.hanyahunya.integration.domain.Provider;
import com.hanyahunya.integration.domain.SocialCredential;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.text.ParseException;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class GoogleAuthAdapter implements LoadSocialCredentialPort {

    private final WebClient webClient;

    @Value("${oauth2.google.client-id}")
    private String clientId;
    @Value("${oauth2.google.client-secret}")
    private String clientSecret;
    @Value("${oauth2.google.redirect-uri}")
    private String redirectUri;
    @Value("${oauth2.google.grant-type}")
    private String grantType;

    // Google API 응답을 받기 위한 DTO
    private record GoogleTokenResponseDTO(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("id_token") String idToken,
            @JsonProperty("refresh_token") String refreshToken,
            @JsonProperty("expires_in") Long expiresIn,
            @JsonProperty("scope") String scope
    ) {}

    @Override
    public SocialCredential loadCredential(String authorizationCode) {
        try {
            GoogleTokenResponseDTO responseDTO = webClient.post()
                    .uri("https://oauth2.googleapis.com/token")
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .bodyValue(buildTokenRequestBody(authorizationCode))
                    .retrieve()
                    .bodyToMono(GoogleTokenResponseDTO.class)
                    .block();

            if (responseDTO == null) {
                throw new RuntimeException("Failed to load token from Google: response is null");
            }

            return toDomain(responseDTO);
        } catch (WebClientResponseException e) {
            log.error("Failed to load token from Google. Body: {}", e.getResponseBodyAsString(), e);
            throw new RuntimeException("Failed to load token from Google.", e);
        } catch (Exception e) {
            log.error("An unexpected error occurred while loading token from Google", e);
            throw new RuntimeException("An unexpected error occurred while loading token.", e);
        }
    }

    @Override
    public Provider getProvider() {
        return Provider.GOOGLE;
    }

    private SocialCredential toDomain(GoogleTokenResponseDTO dto) {
        String sub = parseSubFromIdToken(dto.idToken());

        String encryptedAccessToken = dto.accessToken();
        String encryptedRefreshToken = dto.refreshToken();

        return SocialCredential.builder()
                .provider(Provider.GOOGLE)
                .providerSub(sub)
                .encryptedAccessToken(encryptedAccessToken)
                .encryptedRefreshToken(encryptedRefreshToken)
                .scopes(dto.scope())
                .expiresAt(LocalDateTime.now().plusSeconds(dto.expiresIn()))
                .build();
    }

    private String parseSubFromIdToken(String idToken) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(idToken);
            JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
            return claimsSet.getSubject();
        } catch (ParseException e) {
            log.error("Invalid ID Token format.", e);
            throw new RuntimeException("Invalid ID Token format.", e);
        }
    }

    private String buildTokenRequestBody(String code) {
        return "code=" + code +
                "&client_id=" + clientId +
                "&client_secret=" + clientSecret +
                "&redirect_uri=" + redirectUri +
                "&grant_type=" + grantType;
    }
}
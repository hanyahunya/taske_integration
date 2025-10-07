package com.hanyahunya.integration.domain;

import com.hanyahunya.integration.infra.crypto.CryptoConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "social_credentials", uniqueConstraints = {
        @UniqueConstraint(name = "uk_provider_sub", columnNames = {"provider", "provider_sub"})
})
public class SocialCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 50)
    private Provider provider;

    @Column(name = "provider_sub", nullable = false)
    private String providerSub;

    @Convert(converter = CryptoConverter.class)
    @Lob
    @Column(name = "encrypted_access_token", columnDefinition = "TEXT", nullable = false)
    private String encryptedAccessToken;

    @Convert(converter = CryptoConverter.class)
    @Lob
    @Column(name = "encrypted_refresh_token", columnDefinition = "TEXT")
    private String encryptedRefreshToken;

    @Column(name = "scopes", columnDefinition = "TEXT")
    private String scopes;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    public SocialCredential(Provider provider, String providerSub, String encryptedAccessToken, String encryptedRefreshToken, String scopes, LocalDateTime expiresAt) {
        this.provider = provider;
        this.providerSub = providerSub;
        this.encryptedAccessToken = encryptedAccessToken;
        this.encryptedRefreshToken = encryptedRefreshToken;
        this.scopes = scopes;
        this.expiresAt = expiresAt;
    }
}
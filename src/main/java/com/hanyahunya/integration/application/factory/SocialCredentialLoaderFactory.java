package com.hanyahunya.integration.application.factory;

import com.hanyahunya.integration.application.port.out.LoadSocialCredentialPort;
import com.hanyahunya.integration.domain.Provider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SocialCredentialLoaderFactory {

    private final Map<Provider, LoadSocialCredentialPort> adapters;

    public SocialCredentialLoaderFactory(List<LoadSocialCredentialPort> adapters) {
        this.adapters = adapters.stream()
                .collect(Collectors.toMap(
                        LoadSocialCredentialPort::getProvider,
                        adapter -> adapter
                ));
    }

    public LoadSocialCredentialPort getSocialCredential(Provider provider) {
        LoadSocialCredentialPort adapter = adapters.get(provider);
        if (adapter == null) {
            throw new IllegalArgumentException("unsupported provider type: " + provider);
        }
        return adapter;
    }
}

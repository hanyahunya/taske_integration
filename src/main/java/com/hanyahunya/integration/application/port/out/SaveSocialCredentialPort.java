package com.hanyahunya.integration.application.port.out;

import com.hanyahunya.integration.domain.SocialCredential;

public interface SaveSocialCredentialPort {
    void saveOrUpdate(SocialCredential credential);
}
package com.hanyahunya.integration.adapter.in.kafka;

import com.hanyahunya.integration.application.port.in.HandleSocialAuthCodeUseCase;
import com.hanyahunya.integration.domain.Provider;
import com.hanyahunya.kafkaDto.SocialAuthCodeEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@KafkaListener(topicPattern = "social-auth.*", groupId = "integration-group") // 추후 필요시 변경
public class SocialAuthKafkaAdapter {

    private final HandleSocialAuthCodeUseCase handleSocialAuthCodeUseCase;

    @KafkaHandler
    public void handleSocialAuthCode(SocialAuthCodeEvent event) {
        handleSocialAuthCodeUseCase.process(Provider.valueOf(event.getProvider()), event.getAuthorizationCode());
    }
}

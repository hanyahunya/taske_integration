package com.hanyahunya.integration.adapter.in.grpc;

import com.google.protobuf.Empty;
import com.hanyahunya.integration.application.port.in.HandleSocialAuthCodeUseCase;
import com.hanyahunya.integration.domain.Provider;
import social_login.SocialLoginServiceGrpc;
import social_login.LoginRequest;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
//@GrpcService
@RequiredArgsConstructor
public class SocialAuthGrpcAdapter extends SocialLoginServiceGrpc.SocialLoginServiceImplBase {

    private final HandleSocialAuthCodeUseCase handleSocialAuthCodeUseCase;

    @Override
    public void socialLogin(LoginRequest request, StreamObserver<Empty> responseObserver) {
        try {
            handleSocialAuthCodeUseCase.process(Provider.valueOf(request.getProvider()), request.getAuthorizationCode());

            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("Failed to process social login via gRPC", e);
            responseObserver.onError(e); // 클라이언트에게 에러 전파
        }
    }
}
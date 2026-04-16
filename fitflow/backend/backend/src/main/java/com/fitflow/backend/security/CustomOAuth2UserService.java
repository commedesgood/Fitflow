package com.fitflow.backend.security;

import com.fitflow.backend.entity.AuthProvider;
import com.fitflow.backend.entity.User;
import com.fitflow.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> normalized = OAuth2UserNormalizer.normalize(registrationId, oAuth2User.getAttributes());

        AuthProvider provider = AuthProvider.valueOf((String) normalized.get("provider"));
        String providerId = (String) normalized.get("providerId");
        String email = (String) normalized.get("email");

        upsertUser(provider, providerId, email);

        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of(
                        "email", email,
                        "provider", provider.name(),
                        "providerId", providerId
                ),
                "email"
        );
    }

    private void upsertUser(AuthProvider provider, String providerId, String email) {
        if (userRepository.findByProviderAndProviderId(provider, providerId).isPresent()) {
            return;
        }

        userRepository.findByEmail(email).ifPresentOrElse(
                user -> {
                    AuthProvider current = user.getProvider() == null ? AuthProvider.LOCAL : user.getProvider();
                    if (current == AuthProvider.LOCAL) {
                        User updated = User.builder()
                                .id(user.getId())
                                .email(email)
                                .password(user.getPassword())
                                .provider(provider)
                                .providerId(providerId)
                                .build();
                        userRepository.save(updated);
                    }
                },
                () -> userRepository.save(User.builder()
                        .email(email)
                        .password("") // 소셜 계정은 비밀번호 미사용
                        .provider(provider)
                        .providerId(providerId)
                        .build())
        );
    }
}

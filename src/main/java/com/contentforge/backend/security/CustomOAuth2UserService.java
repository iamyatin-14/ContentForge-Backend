package com.contentforge.backend.security;

import com.contentforge.backend.model.SocialAccount;
import com.contentforge.backend.model.User;
import com.contentforge.backend.service.OAuthUserService;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;


@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final OAuthUserService oAuthUserService;

    public CustomOAuth2UserService(OAuthUserService oAuthUserService) {
        this.oAuthUserService = oAuthUserService;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        System.out.println("CustomOAuth2UserService.loadUser called for platform: " + userRequest.getClientRegistration().getRegistrationId());
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String platform = userRequest.getClientRegistration().getRegistrationId();
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        if (name == null) {
            name = oAuth2User.getName();
        }
        if (email == null) {
            // Fallback if email scope wasn't granted; persist using a synthetic identifier
            email = platform + ":" + oAuth2User.getName();
        }

        User user = oAuthUserService.findOrCreateUser(email, name);
        SocialAccount socialAccount = oAuthUserService.findOrCreateSocialAccount(user, platform, name);

        // Save tokens directly from the user request (authorized client may not be stored yet at this point)
        String accessToken = userRequest.getAccessToken() != null ? userRequest.getAccessToken().getTokenValue() : null;
        Long expiresAt = userRequest.getAccessToken() != null && userRequest.getAccessToken().getExpiresAt() != null
                ? userRequest.getAccessToken().getExpiresAt().toEpochMilli()
                : null;
        oAuthUserService.updateTokens(socialAccount, accessToken, null, expiresAt);

        return oAuth2User;
    }
}

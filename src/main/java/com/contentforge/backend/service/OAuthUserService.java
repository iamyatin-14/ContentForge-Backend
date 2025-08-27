package com.contentforge.backend.service;

import com.contentforge.backend.model.SocialAccount;
import com.contentforge.backend.model.User;
import com.contentforge.backend.repository.SocialAccountRepository;
import com.contentforge.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;


@Service
public class OAuthUserService {

    private static final Logger logger = LoggerFactory.getLogger(OAuthUserService.class);

    private final UserRepository userRepository;
    private final SocialAccountRepository socialAccountRepository;

    public OAuthUserService(UserRepository userRepository,
                            SocialAccountRepository socialAccountRepository) {
        this.userRepository = userRepository;
        this.socialAccountRepository = socialAccountRepository;
    }

    public User findOrCreateUser(String email, String username) {
        logger.info("Looking for user with email: {}", email);
        return userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setUsername(username != null ? username : email);
            User savedUser = userRepository.save(newUser);
            logger.info("Created new user: {}", savedUser.getEmail());
            return savedUser;
        });
    }

    public SocialAccount findOrCreateSocialAccount(User user, String platform, String accountName) {
        logger.info("Looking for social account for userId: {} and platform: {}", user.getId(), platform);
        return socialAccountRepository.findByUserIdAndPlatform(user.getId(), platform).orElseGet(() -> {
            SocialAccount sa = new SocialAccount();
            sa.setUser(user);
            sa.setPlatform(platform);
            sa.setAccountName(accountName != null ? accountName : user.getEmail());
            SocialAccount savedSa = socialAccountRepository.save(sa);
            logger.info("Created new social account for platform: {}", platform);
            return savedSa;
        });
    }

    public void updateTokens(SocialAccount socialAccount, String accessToken, String refreshToken, Long expiresAt) {
        logger.info("Updating tokens for social account id: {}", socialAccount.getId());
        socialAccount.setAccessToken(accessToken);
        socialAccount.setRefreshToken(refreshToken);
        socialAccount.setExpiresAt(expiresAt);
        socialAccountRepository.save(socialAccount);
        logger.info("Tokens updated for social account id: {}", socialAccount.getId());
    }
}

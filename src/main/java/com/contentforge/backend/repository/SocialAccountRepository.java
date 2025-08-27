package com.contentforge.backend.repository;

import com.contentforge.backend.model.SocialAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SocialAccountRepository extends JpaRepository<SocialAccount, Long> {

    Optional<SocialAccount> findByUserIdAndPlatform(Long userId, String platform);

    // Add this if you want to find by user email and platform, as shown before:
    @Query("SELECT sa FROM SocialAccount sa JOIN sa.user u WHERE u.email = :email AND sa.platform = :platform")
    Optional<SocialAccount> findByUserEmailAndPlatform(@Param("email") String email, @Param("platform") String platform);
    
    // Find all social accounts for a user
    List<SocialAccount> findByUser(com.contentforge.backend.model.User user);
}


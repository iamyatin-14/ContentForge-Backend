package com.contentforge.backend.controller;

import com.contentforge.backend.model.SocialAccount;
import com.contentforge.backend.repository.SocialAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/social-accounts")
public class SocialAccountController {
    @Autowired
    private SocialAccountRepository socialAccountRepository;

    @GetMapping
    public List<SocialAccount> getAllSocialAccounts() {
        return socialAccountRepository.findAll();
    }

    @PostMapping
    public SocialAccount createSocialAccount(@RequestBody SocialAccount socialAccount) {
        return socialAccountRepository.save(socialAccount);
    }
}

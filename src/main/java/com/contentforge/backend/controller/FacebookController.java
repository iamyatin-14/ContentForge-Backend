package com.contentforge.backend.controller;

import com.contentforge.backend.model.SocialAccount;
import com.contentforge.backend.repository.SocialAccountRepository;
import com.contentforge.backend.service.FacebookApiService;
import com.contentforge.backend.service.InsightService;
import com.contentforge.backend.service.PostService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/facebook")
public class FacebookController {
    
}

package com.repospec.github.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal")
public class InternalController {

    @GetMapping("/health")
    public ResponseEntity<String> getAuthServicePulse()
    {
        return ResponseEntity.ok("Auth Service is Awake");
    }
}
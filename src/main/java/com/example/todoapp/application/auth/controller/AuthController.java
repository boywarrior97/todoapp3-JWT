
package com.example.todoapp.application.auth.controller;

import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.todoapp.application.auth.service.JwtService;
import com.example.todoapp.application.auth.dto.LoginRequest;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )//username and password packaged into an auth request
        );//checks submitted username and password against configured users
//successful authentication returns an authentication object containing user claims and other info
        String role = authentication.getAuthorities() // returns roles
                .stream() // instant by instant processing
                .map(GrantedAuthority::getAuthority) // pulling out string version with method reference of getAuthority()
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5)) // removes "ROLE_"
                .findFirst() // first matching role
                .orElse("USER"); // "USER" acts as a default

        String token = jwtService.generateToken(
                authentication.getName(),
                role
        );//username and role passed to jwtService to generate JWT

        return Map.of(
                "token", token,
                "tokenType", "Bearer"
        );//Returns token and token type as JSON response
    }
}

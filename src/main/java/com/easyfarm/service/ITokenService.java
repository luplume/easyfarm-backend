package com.easyfarm.service;

public interface ITokenService {

    boolean isTokenInBlacklist(String token);

    void addToBlacklist(String token, long expirationMs);
}

package com.easyfarm.entity;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/**
 * 登录用户信息
 * 用于存储在SecurityContext中的用户信息
 */
@Data
public class LoginUser implements UserDetails {

    private Integer userId;
    private String username;
    private String password;
    private String token;
    private Collection<? extends GrantedAuthority> authorities;

    public LoginUser(Integer userId, String username, String token, Collection<? extends GrantedAuthority> authorities) {
        this.userId = userId;
        this.username = username;
        this.token = token;
        this.authorities = authorities;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

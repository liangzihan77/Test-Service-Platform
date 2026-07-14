package com.zkzx.platform.security;

public record AuthUser(Long id, String username, String role) {
    public boolean isAdmin() {
        return "admin".equals(role);
    }
}

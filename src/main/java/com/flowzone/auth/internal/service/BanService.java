package com.flowzone.auth.internal.service;

public interface BanService {
    void ban(String token);
    void unBan(String token);
}

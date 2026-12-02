package com.telefonbakim.merkezi;

interface ICacheService {
    String clearCache(String packageName);
    void destroy() = 16777114;
}

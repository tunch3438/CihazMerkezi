package com.telefonbakim.merkezi;

interface ICacheService {
    String clearCache(String packageName) = 1;
    void destroy() = 16777114;
}

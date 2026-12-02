package com.telefonbakim.merkezi;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.regex.Pattern;

/** This service is launched by Shizuku under the shell identity. */
public final class CacheUserService extends ICacheService.Stub {
    private static final Pattern PACKAGE_NAME = Pattern.compile("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+");

    @Override
    public String clearCache(String packageName) {
        if (packageName == null || !PACKAGE_NAME.matcher(packageName).matches()) {
            return "ERR:Geçersiz paket adı";
        }
        Process process = null;
        try {
            process = new ProcessBuilder("pm", "clear", "--cache-only", packageName)
                    .redirectErrorStream(true).start();
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (output.length() > 0) output.append('\n');
                    output.append(line);
                }
            }
            int exitCode = process.waitFor();
            if (exitCode == 0) return "OK:" + output;
            return "ERR:" + output;
        } catch (Exception e) {
            return "ERR:" + e.getClass().getSimpleName() + ":" + e.getMessage();
        } finally {
            if (process != null) process.destroy();
        }
    }
}

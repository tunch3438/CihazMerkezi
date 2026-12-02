package com.telefonbakim.merkezi;

import java.util.regex.Pattern;
import java.util.concurrent.TimeUnit;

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
            // Only the exit status is needed. Close the pipes to avoid a full stdout buffer blocking waitFor.
            process.getInputStream().close();
            process.getErrorStream().close();
            if (!process.waitFor(60, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return "ERR:İşlem zaman aşımına uğradı";
            }
            int exitCode = process.exitValue();
            if (exitCode == 0) return "OK:Komut başarıyla tamamlandı";
            return "ERR:Komut çıkış kodu " + exitCode;
        } catch (Exception e) {
            return "ERR:" + e.getClass().getSimpleName() + ":" + e.getMessage();
        } finally {
            if (process != null) process.destroy();
        }
    }

    @Override
    public void destroy() {
        System.exit(0);
    }
}

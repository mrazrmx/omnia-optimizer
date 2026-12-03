package com.omnia.optimizer;

import android.content.Context;
import android.os.Build;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Captura global de crashes (UncaughtExceptionHandler), historico de acoes/falhas
 * e gerador de pacote estruturado para "Reportar Problema" (v7.0).
 */
public final class OmniaLogger {

    private static final int MAX_LOG_BYTES = 64 * 1024;
    private static volatile boolean installed = false;

    private OmniaLogger() {}

    public static void installCrashHandler(final Context context) {
        if (installed) return;
        installed = true;
        final Context appCtx = context.getApplicationContext();
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable e) {
                try {
                    recordCrash(appCtx, t != null ? t.getName() : "unknown", e);
                } catch (Throwable ignored) {}
                if (prev != null) {
                    prev.uncaughtException(t, e);
                }
            }
        });
    }

    private static File getLogDir(Context ctx) {
        File dir = new File(ctx.getFilesDir(), "omnia_logs");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static File getEventsFile(Context ctx) {
        return new File(getLogDir(ctx), "events.log");
    }

    public static File getCrashFile(Context ctx) {
        return new File(getLogDir(ctx), "crashes.log");
    }

    public static synchronized void logEvent(Context ctx, String tag, String msg) {
        if (ctx == null) return;
        try {
            File f = getEventsFile(ctx);
            trimIfTooBig(f);
            String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
            FileWriter fw = new FileWriter(f, true);
            fw.write("[" + ts + "] [" + tag + "] " + msg + "\n");
            fw.close();
        } catch (Throwable ignored) {}
    }

    public static synchronized void recordCrash(Context ctx, String threadName, Throwable e) {
        if (ctx == null || e == null) return;
        try {
            File f = getCrashFile(ctx);
            trimIfTooBig(f);
            String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            FileWriter fw = new FileWriter(f, true);
            fw.write("=== CRASH " + ts + " (thread=" + threadName + ") ===\n");
            fw.write(sw.toString());
            fw.write("\n");
            fw.close();
        } catch (Throwable ignored) {}
    }

    public static String readRecentLogs(Context ctx) {
        StringBuilder sb = new StringBuilder();
        String crashes = readFileTail(getCrashFile(ctx), 16000);
        String events = readFileTail(getEventsFile(ctx), 16000);
        if (!crashes.isEmpty()) {
            sb.append("--- ULTIMOS CRASHES ---\n").append(crashes).append("\n");
        } else {
            sb.append("--- ULTIMOS CRASHES ---\nNenhum crash registrado.\n\n");
        }
        if (!events.isEmpty()) {
            sb.append("--- HISTORICO DE ACOES ---\n").append(events);
        } else {
            sb.append("--- HISTORICO DE ACOES ---\nNenhum evento registrado ainda.\n");
        }
        return sb.toString();
    }

    public static void clearLogs(Context ctx) {
        try { getCrashFile(ctx).delete(); } catch (Throwable ignored) {}
        try { getEventsFile(ctx).delete(); } catch (Throwable ignored) {}
    }

    /**
     * Gera pacote .zip estruturado para envio de Bug Report ou exportacao de diagnostico.
     */
    public static File buildBugReportZip(Context ctx, String userDescription) throws Exception {
        File outDir = new File(ctx.getCacheDir(), "bugreports");
        if (!outDir.exists()) outDir.mkdirs();
        String ts = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
        File zipFile = new File(outDir, "omnia-bugreport-" + ts + ".zip");

        StringBuilder summary = new StringBuilder();
        summary.append("=== OMNIA OPTIMIZER BUG REPORT ===\n");
        summary.append("Data: ").append(ts).append("\n");
        summary.append("Versao App: 7.0 (code 13)\n");
        summary.append("Aparelho: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL)
                .append(" (").append(Build.DEVICE).append(")\n");
        summary.append("Android: ").append(Build.VERSION.RELEASE).append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        summary.append("Build: ").append(Build.DISPLAY).append("\n");
        summary.append("Shizuku Permissao: ").append(ShizukuBridge.hasPermission(ctx)).append("\n");
        TweakBridgeController.TweakStatus tw = TweakBridgeController.inspect(ctx);
        summary.append("Port Tweak: ").append(tw.installed ? ("ATIVO v" + tw.version) : "Nao detectado").append("\n\n");
        summary.append("--- DESCRICAO DO USUARIO ---\n");
        summary.append(userDescription != null && !userDescription.trim().isEmpty()
                ? userDescription.trim() : "(sem descricao)").append("\n");

        ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(zipFile)));
        try {
            writeZipText(zos, "resumo.txt", summary.toString());
            writeZipText(zos, "config.json", OmniaPrefs.exportSummaryJson(ctx));
            writeZipText(zos, "crashes.log", readFileTail(getCrashFile(ctx), 32000));
            writeZipText(zos, "events.log", readFileTail(getEventsFile(ctx), 32000));
        } finally {
            zos.close();
        }
        return zipFile;
    }

    private static void writeZipText(ZipOutputStream zos, String name, String text) throws Exception {
        zos.putNextEntry(new ZipEntry(name));
        byte[] data = (text != null ? text : "").getBytes(StandardCharsets.UTF_8);
        zos.write(data);
        zos.closeEntry();
    }

    private static void trimIfTooBig(File f) {
        if (f.exists() && f.length() > MAX_LOG_BYTES) {
            String tail = readFileTail(f, MAX_LOG_BYTES / 2);
            try {
                FileWriter fw = new FileWriter(f, false);
                fw.write(tail);
                fw.close();
            } catch (Throwable ignored) {}
        }
    }

    private static String readFileTail(File f, int maxChars) {
        if (f == null || !f.exists()) return "";
        try {
            byte[] all = new byte[(int) Math.min(f.length(), 128 * 1024)];
            java.io.FileInputStream fis = new java.io.FileInputStream(f);
            int read = fis.read(all);
            fis.close();
            if (read <= 0) return "";
            String s = new String(all, 0, read, StandardCharsets.UTF_8);
            if (s.length() > maxChars) {
                return s.substring(s.length() - maxChars);
            }
            return s;
        } catch (Throwable ignored) {
            return "";
        }
    }
}

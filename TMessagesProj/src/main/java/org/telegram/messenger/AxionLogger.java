package org.telegram.messenger;

import android.os.Build;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedList;
import java.util.Locale;

public class AxionLogger {
    private static final int MAX_MEMORY_LINES = 300;
    private static final long MAX_FILE_BYTES = 128 * 1024;
    private static final LinkedList<String> memoryLines = new LinkedList<>();
    private static boolean initialized = false;
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault());

    public static synchronized void init() {
        if (initialized) return;
        initialized = true;
        try {
            final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
                try {
                    StringWriter sw = new StringWriter();
                    throwable.printStackTrace(new PrintWriter(sw));
                    String header = "=== CRASH [" + formatNow() + "] Axion " + AxionConfig.VERSION + " Thread: " + thread.getName() +
                            " | Device: " + Build.MANUFACTURER + " " + Build.MODEL +
                            " (SDK " + Build.VERSION.SDK_INT + ") ===\n";
                    appendToFileSync(header + sw.toString() + "\n");
                } catch (Throwable ignored) {}
                if (prev != null) {
                    prev.uncaughtException(thread, throwable);
                }
            });
            i("SYS", "AxionLogger initialized | " + Build.MANUFACTURER + " " + Build.MODEL + " SDK " + Build.VERSION.SDK_INT);
        } catch (Throwable ignored) {}
    }

    private static String formatNow() {
        synchronized (TIME_FMT) {
            return TIME_FMT.format(new Date());
        }
    }

    public static void i(String tag, String msg) {
        log("I", tag, msg, null, false);
    }

    public static void w(String tag, String msg) {
        log("W", tag, msg, null, true);
    }

    public static void e(String tag, String msg, Throwable t) {
        log("E", tag, msg, t, true);
    }

    private static synchronized void log(String level, String tag, String msg, Throwable t, boolean persist) {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(formatNow()).append("] [").append(level).append("/").append(tag).append("] ").append(msg);
        if (t != null) {
            StringWriter sw = new StringWriter();
            t.printStackTrace(new PrintWriter(sw));
            sb.append("\n").append(sw.toString().trim());
        }
        String line = sb.toString();
        memoryLines.add(line);
        if (memoryLines.size() > MAX_MEMORY_LINES) {
            memoryLines.removeFirst();
        }
        if (persist) {
            final String toWrite = line + "\n";
            try {
                if (Utilities.globalQueue != null) {
                    Utilities.globalQueue.postRunnable(() -> appendToFileSync(toWrite));
                } else {
                    appendToFileSync(toWrite);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static File getLogFile() {
        if (ApplicationLoader.applicationContext == null) return null;
        return new File(ApplicationLoader.applicationContext.getFilesDir(), "axion_logs.txt");
    }

    private static synchronized void appendToFileSync(String text) {
        try {
            File f = getLogFile();
            if (f == null) return;
            if (f.exists() && f.length() > MAX_FILE_BYTES) {
                File old = new File(f.getParentFile(), "axion_logs_old.txt");
                if (old.exists()) old.delete();
                f.renameTo(old);
            }
            FileOutputStream fos = new FileOutputStream(f, true);
            fos.write(text.getBytes("UTF-8"));
            fos.flush();
            fos.close();
        } catch (Throwable ignored) {}
    }

    public static synchronized String getFullLogs() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== AxionGram Diagnostics ===\n");
        sb.append("Device: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL)
                .append(" | Android SDK ").append(Build.VERSION.SDK_INT).append("\n");
        try {
            if (ApplicationLoader.applicationContext != null) {
                sb.append("Package: ").append(ApplicationLoader.applicationContext.getPackageName()).append("\n");
            }
        } catch (Throwable ignored) {}
        sb.append("AxionGram ").append(AxionConfig.VERSION).append(" / Telegram ").append(BuildVars.BUILD_VERSION_STRING).append("\n\n");

        File f = getLogFile();
        if (f != null && f.exists()) {
            sb.append("--- Saved Errors & Crashes ---\n");
            try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append("\n");
                }
            } catch (Throwable ignored) {}
            sb.append("\n");
        }

        sb.append("--- Recent Session Events ---\n");
        for (String line : memoryLines) {
            sb.append(line).append("\n");
        }
        return sb.toString();
    }

    // Export only exception classes and stack positions. RPC errors are not crashes.
    public static synchronized String getLastCrash() {
        File current = getLogFile();
        if (current == null) return "";
        for (File file : new File[] {current, new File(current.getParentFile(), "axion_logs_old.txt")}) {
            if (!file.isFile()) continue;
            try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
                String report = extractCrash(in);
                if (!report.isEmpty()) return report;
            } catch (java.io.IOException ignored) {}
        }
        return "";
    }

    static String extractCrash(BufferedReader in) throws java.io.IOException {
        StringBuilder report = new StringBuilder();
        boolean reading = false;
        String line;
        while ((line = in.readLine()) != null) {
            if (line.startsWith("=== CRASH [")) {
                report.setLength(0);
                int end = line.indexOf("] ");
                if (end < 0) continue;
                report.append(line, 0, end + 1);
                int thread = line.indexOf(" Thread: ");
                if (thread > end && line.substring(end + 1, thread).matches(" Axion [0-9.]+")) {
                    report.append(line, end + 1, thread);
                }
                report.append(" | SDK ").append(Build.VERSION.SDK_INT).append('\n');
                reading = true;
            } else if (line.startsWith("[") || line.trim().isEmpty()) {
                reading = false;
            } else if (reading && report.length() < 16000) {
                String part = line.trim();
                if (part.startsWith("at ") && part.length() < 500 && part.endsWith(")")) {
                    report.append(part).append('\n');
                } else {
                    if (part.startsWith("Caused by: ")) part = part.substring(11);
                    int colon = part.indexOf(':');
                    String type = colon < 0 ? part : part.substring(0, colon);
                    if (type.length() < 256 && type.matches("[\\w.$]+(Exception|Error|Throwable)")) {
                        report.append(type).append('\n');
                    }
                }
            }
        }
        return report.toString();
    }

    public static synchronized void clearLogs() {
        memoryLines.clear();
        try {
            File f = getLogFile();
            if (f != null && f.exists()) f.delete();
            File old = getLogFile() != null ? new File(getLogFile().getParentFile(), "axion_logs_old.txt") : null;
            if (old != null && old.exists()) old.delete();
        } catch (Throwable ignored) {}
        i("SYS", "Logs cleared by user");
    }
}

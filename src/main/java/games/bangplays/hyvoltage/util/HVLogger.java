package games.bangplays.hyvoltage.util;

/**
 * Logging utility for HyVoltage.
 *
 * <p>Provides consistent logging formatting with support for debug mode toggling via configuration.</p>
 *
 * <p>This logger will automatically detect and use Hytale's logging system when available,
 * otherwise falls back to standard console output.</p>
 */
public class HVLogger {

    private static final String PREFIX = "[HyVoltage] ";
    private static boolean debugMode = false;
    private static boolean hytaleLoggerAvailable = true;

    /**
     * Set debug mode.
     *
     * @param debug true to enable debug logging
     */
    public static void setDebugMode(boolean debug) {
        debugMode = debug;
    }

    /**
     * Check if debug mode is enabled.
     *
     * @return true if debug mode is enabled
     */
    public static boolean isDebugMode() {
        return debugMode;
    }

    /**
     * Log an info message.
     *
     * @param message the message to log
     */
    public static void info(String message) {
        logInfo(message);
    }

    /**
     * Log a warning message.
     *
     * @param message the warning message to log
     */
    public static void warn(String message) {
        logWarning(message);
    }

    /**
     * Log an error message.
     *
     * @param message the error message to log
     */
    public static void error(String message) {
        logSevere(message);
    }

    /**
     * Log an error message with exception.
     *
     * @param message the error message to log
     * @param throwable the exception that occurred
     */
    public static void error(String message, Throwable throwable) {
        logSevereWithCause(message, throwable);
    }

    /**
     * Log a debug message.
     *
     * <p>Debug messages are only logged when debug mode is enabled.</p>
     *
     * @param message the debug message to log
     */
    public static void debug(String message) {
        if (debugMode) {
            logFine(message);
        }
    }

    // ===== Internal logging methods with fallback =====

    private static void logInfo(String message) {
        if (hytaleLoggerAvailable) {
            try {
                // Use Hytale logger if available
                Class<?> loggerClass = Class.forName("com.hypixel.hytale.logger.HytaleLogger");
                Object logger = loggerClass.getMethod("of", String.class).invoke(null, "HyVoltage");
                Object api = logger.getClass().getMethod("atInfo").invoke(logger);
                api.getClass().getMethod("log", String.class, Object[].class).invoke(api, "%s%s", new Object[]{PREFIX, message});
                return;
            } catch (Exception e) {
                // Hytale logger not available, fall back to console
                hytaleLoggerAvailable = false;
            }
        }
        // Fallback to console
        System.out.println(PREFIX + message);
    }

    private static void logWarning(String message) {
        if (hytaleLoggerAvailable) {
            try {
                Class<?> loggerClass = Class.forName("com.hypixel.hytale.logger.HytaleLogger");
                Object logger = loggerClass.getMethod("of", String.class).invoke(null, "HyVoltage");
                Object api = logger.getClass().getMethod("atWarning").invoke(logger);
                api.getClass().getMethod("log", String.class, Object[].class).invoke(api, "%sWARNING: %s", new Object[]{PREFIX, message});
                return;
            } catch (Exception e) {
                hytaleLoggerAvailable = false;
            }
        }
        System.out.println(PREFIX + "WARNING: " + message);
    }

    private static void logSevere(String message) {
        if (hytaleLoggerAvailable) {
            try {
                Class<?> loggerClass = Class.forName("com.hypixel.hytale.logger.HytaleLogger");
                Object logger = loggerClass.getMethod("of", String.class).invoke(null, "HyVoltage");
                Object api = logger.getClass().getMethod("atSevere").invoke(logger);
                api.getClass().getMethod("log", String.class, Object[].class).invoke(api, "%sERROR: %s", new Object[]{PREFIX, message});
                return;
            } catch (Exception e) {
                hytaleLoggerAvailable = false;
            }
        }
        System.err.println(PREFIX + "ERROR: " + message);
    }

    private static void logSevereWithCause(String message, Throwable throwable) {
        if (hytaleLoggerAvailable) {
            try {
                Class<?> loggerClass = Class.forName("com.hypixel.hytale.logger.HytaleLogger");
                Object logger = loggerClass.getMethod("of", String.class).invoke(null, "HyVoltage");
                Object api = logger.getClass().getMethod("atSevere").invoke(logger);
                Object apiWithCause = api.getClass().getMethod("withCause", Throwable.class).invoke(api, throwable);
                apiWithCause.getClass().getMethod("log", String.class, Object[].class).invoke(apiWithCause, "%sERROR: %s", new Object[]{PREFIX, message});
                return;
            } catch (Exception e) {
                hytaleLoggerAvailable = false;
            }
        }
        System.err.println(PREFIX + "ERROR: " + message);
        if (throwable != null) {
            throwable.printStackTrace(System.err);
        }
    }

    private static void logFine(String message) {
        if (hytaleLoggerAvailable) {
            try {
                Class<?> loggerClass = Class.forName("com.hypixel.hytale.logger.HytaleLogger");
                Object logger = loggerClass.getMethod("of", String.class).invoke(null, "HyVoltage");
                Object api = logger.getClass().getMethod("atFine").invoke(logger);
                api.getClass().getMethod("log", String.class, Object[].class).invoke(api, "%sDEBUG: %s", new Object[]{PREFIX, message});
                return;
            } catch (Exception e) {
                hytaleLoggerAvailable = false;
            }
        }
        System.out.println(PREFIX + "DEBUG: " + message);
    }
}

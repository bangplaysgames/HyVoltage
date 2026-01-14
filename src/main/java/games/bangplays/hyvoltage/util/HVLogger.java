package games.bangplays.hyvoltage.util;

import com.hypixel.hytale.logger.HytaleLogger;

/**
 * Logging utility for HyVoltage.
 *
 * <p>Provides consistent logging formatting with support for debug mode toggling via configuration.</p>
 *
 * <p>This logger uses Hytale's built-in logging system for proper integration with the server.</p>
 */
public class HVLogger {

    private static final String PREFIX = "[HyVoltage] ";
    private static boolean debugMode = false;
    private static HytaleLogger logger;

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
     * Initialize the logger with the Hytale logger instance.
     *
     * <p>This must be called before any logging methods are used.</p>
     *
     * @param hytaleLogger the Hytale logger instance from the plugin
     */
    public static void init(HytaleLogger hytaleLogger) {
        logger = hytaleLogger;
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

    // ===== Internal logging methods =====

    private static void logInfo(String message) {
        if (logger != null) {
            logger.atInfo().log("%s%s", PREFIX, message);
        } else {
            System.out.println(PREFIX + message);
        }
    }

    private static void logWarning(String message) {
        if (logger != null) {
            logger.atWarning().log("%sWARNING: %s", PREFIX, message);
        } else {
            System.out.println(PREFIX + "WARNING: " + message);
        }
    }

    private static void logSevere(String message) {
        if (logger != null) {
            logger.atSevere().log("%sERROR: %s", PREFIX, message);
        } else {
            System.err.println(PREFIX + "ERROR: " + message);
        }
    }

    private static void logSevereWithCause(String message, Throwable throwable) {
        if (logger != null) {
            logger.atSevere().withCause(throwable).log("%sERROR: %s", PREFIX, message);
        } else {
            System.err.println(PREFIX + "ERROR: " + message);
            if (throwable != null) {
                throwable.printStackTrace(System.err);
            }
        }
    }

    private static void logFine(String message) {
        if (logger != null) {
            logger.atFine().log("%sDEBUG: %s", PREFIX, message);
        } else {
            System.out.println(PREFIX + "DEBUG: " + message);
        }
    }
}

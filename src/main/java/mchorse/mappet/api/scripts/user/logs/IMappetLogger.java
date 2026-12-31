package mchorse.mappet.api.scripts.user.logs;

import mchorse.mappet.api.scripts.user.factory.IScriptFactory;
import mchorse.mappet.api.scripts.user.util.IScriptFile;

import java.io.File;

/**
 * This interface represents Mappet logger.
 *
 * <p>Use {@link IScriptFactory#getLogger()} to get Mappet logger instance.</p>
 *
 * <pre>{@code
 *    var logger = mappet.getLogger();
 *
 *    logger.info("Hello world!");
 *    logger.info("Player {} has {} coins", player.getName(), 42);
 * }</pre>
 */
public interface IMappetLogger
{
    /**
     * Logging a message with <b>ERROR</b> level.
     */
    public void error(String message);

    /**
     * Logging a formatted message with <b>ERROR</b> level.
     * Supports both {@code {}} and {@code %s} style placeholders.
     */
    public void error(String format, Object... args);

    /**
     * Logging a message with <b>WARNING</b> level.
     */
    public void warning(String message);

    /**
     * Logging a formatted message with <b>WARNING</b> level.
     */
    public void warning(String format, Object... args);

    /**
     * Logging a message with <b>INFO</b> level.
     */
    public void info(String message);

    /**
     * Logging a formatted message with <b>INFO</b> level.
     */
    public void info(String format, Object... args);

    /**
     * Logging a message with <b>DEBUG</b> level.
     */
    public void debug(String message);

    /**
     * Logging a formatted message with <b>DEBUG</b> level.
     */
    public void debug(String format, Object... args);

    /**
     * Log a message with an explicit level name ({@code "debug"},
     * {@code "info"}, {@code "warning"} or {@code "error"}).
     */
    public void log(String level, String message);

    /** Log a formatted message with an explicit level name. */
    public void log(String level, String format, Object... args);

    /**
     * Set minimal logging level ({@code "debug"}, {@code "info"},
     * {@code "warning"} or {@code "error"}).
     */
    public void setLevel(String level);

    /** Get current minimal logging level name. */
    public String getLevel();

    /** Get the underlying log file, or null when logging isn't available. */
    public File getFile();

    /** Get the underlying log file wrapped as a script file. */
    public IScriptFile getLogFile();
}

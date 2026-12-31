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
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.error("Failed to process the event!");
     * }
     * }</pre>
     */
    public void error(String message);

    /**
     * Logging a formatted message with <b>ERROR</b> level.
     * Supports both {@code {}} and {@code %s} style placeholders.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.error("Failed to give {} coins to {}", 100, c.getPlayer().getName());
     * }
     * }</pre>
     */
    public void error(String format, Object... args);

    /**
     * Logging a message with <b>WARNING</b> level.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.warning("Configuration file is missing, using defaults");
     * }
     * }</pre>
     */
    public void warning(String message);

    /**
     * Logging a formatted message with <b>WARNING</b> level.
     * Supports both {@code {}} and {@code %s} style placeholders.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.warning("Player {} has low health: {}", c.getPlayer().getName(), 2);
     * }
     * }</pre>
     */
    public void warning(String format, Object... args);

    /**
     * Logging a message with <b>INFO</b> level.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.info("Server started processing daily rewards");
     * }
     * }</pre>
     */
    public void info(String message);

    /**
     * Logging a formatted message with <b>INFO</b> level.
     * Supports both {@code {}} and {@code %s} style placeholders.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.info("Player {} joined the server with {} coins", c.getPlayer().getName(), 50);
     * }
     * }</pre>
     */
    public void info(String format, Object... args);

    /**
     * Logging a message with <b>DEBUG</b> level.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.debug("World time is " + c.getWorld().getTime());
     * }
     * }</pre>
     */
    public void debug(String message);

    /**
     * Logging a formatted message with <b>DEBUG</b> level.
     * Supports both {@code {}} and {@code %s} style placeholders.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.debug("Block at {}, {}, {} is {}", 10, 64, -5, "minecraft:stone");
     * }
     * }</pre>
     */
    public void debug(String format, Object... args);

    /**
     * Log a message with an explicit level name ({@code "debug"},
     * {@code "info"}, {@code "warning"} or {@code "error"}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.log("warning", "Scheduled restart is near");
     * }
     * }</pre>
     */
    public void log(String level, String message);

    /**
     * Log a formatted message with an explicit level name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.log("info", "Teleported {} to {}", c.getPlayer().getName(), "spawn");
     * }
     * }</pre>
     */
    public void log(String level, String format, Object... args);

    /**
     * Set minimal logging level ({@code "debug"}, {@code "info"},
     * {@code "warning"} or {@code "error"}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.setLevel("warning");
     *     c.send("Log level set to " + logger.getLevel());
     * }
     * }</pre>
     */
    public void setLevel(String level);

    /**
     * Get current minimal logging level name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Current log level: " + mappet.getLogger().getLevel());
     * }
     * }</pre>
     */
    public String getLevel();

    /**
     * Get the underlying log file, or null when logging isn't available.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var file = mappet.getLogger().getFile();
     *
     *     if (file !== null)
     *     {
     *         c.send("Log file: " + file.getAbsolutePath());
     *     }
     * }
     * }</pre>
     */
    public File getFile();

    /**
     * Get the underlying log file wrapped as a script file.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logFile = mappet.getLogger().getLogFile();
     *
     *     if (logFile !== null && logFile.exists())
     *     {
     *         c.send("Log file size: " + logFile.getSize() + " bytes");
     *     }
     * }
     * }</pre>
     */
    public IScriptFile getLogFile();
}

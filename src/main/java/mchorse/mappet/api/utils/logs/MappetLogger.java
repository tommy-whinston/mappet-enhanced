package mchorse.mappet.api.utils.logs;

import mchorse.mappet.api.scripts.code.ScriptFile;
import mchorse.mappet.api.scripts.user.logs.IMappetLogger;
import mchorse.mappet.api.scripts.user.util.IScriptFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class MappetLogger implements IMappetLogger
{
    public static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy_MM_dd HH:mm:ss");

    private static final String[] LEVEL_NAMES = {"debug", "info", "warning", "error"};

    private File file;

    private final Logger logger;

    private String level = "debug";

    public MappetLogger(String name, File worldFile)
    {
        this.logger = new InnerLogger(name);
        FileHandler handler = null;

        try
        {
            File logsFolder = new File(worldFile, "logs");

            logsFolder.mkdirs();

            File file = new File(logsFolder, "latest.log");

            this.file = file;

            if (file.exists())
            {
                DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                String date = LocalDate.now().format(dateFormat);
                File[] todayFiles = logsFolder.listFiles(fileToFilter -> fileToFilter.getName().startsWith(date));

                int lastIndex = 0;

                if (todayFiles != null && todayFiles.length > 0)
                {
                    for (File todayFile : todayFiles)
                    {
                        String fileName = todayFile.getName();

                        if (!fileName.endsWith(".log"))
                        {
                            continue;
                        }

                        try
                        {
                            int dash = fileName.lastIndexOf('-');
                            int index = Integer.parseInt(fileName.substring(dash + 1, fileName.length() - 4));

                            if (index > lastIndex)
                            {
                                lastIndex = index;
                            }
                        }
                        catch (RuntimeException ignored)
                        {}
                    }
                }

                Files.move(file.toPath(), new File(logsFolder, LocalDateTime.now().format(dateFormat) + "-" + (lastIndex + 1) + ".log").toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            handler = new FileHandler(file.getPath(), true);

            handler.setEncoding("UTF-8");
            handler.setFormatter(new Formatter()
            {
                @Override
                public String format(LogRecord record)
                {
                    return "[" + LocalDateTime.now().format(dtf) + "] " + "[" + record.getLevel().getName() + "] " + this.formatMessage(record) + "\n";
                }
            });
            this.logger.addHandler(handler);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        this.logger.setUseParentHandlers(false);
        this.logger.setLevel(Level.ALL);
    }

    private static class InnerLogger extends Logger
    {
        protected InnerLogger(String name)
        {
            super(name, null);
        }
    }

    /** Compatibility accessor used by Mappet's logger shutdown routine. */
    public Handler[] getHandlers()
    {
        return this.logger.getHandlers();
    }

    /** Compatibility accessor used by Mappet's logger shutdown routine. */
    public void removeHandler(Handler handler)
    {
        this.logger.removeHandler(handler);
    }

    private int threshold()
    {
        return switch (this.level)
        {
            case "error" -> 3;
            case "warning" -> 2;
            case "info" -> 1;
            default -> 0;
        };
    }

    private static int severity(LoggerLevel level)
    {
        return switch (level)
        {
            case ERROR -> 3;
            case WARNING -> 2;
            case INFO -> 1;
            default -> 0;
        };
    }

    private static String canonicalLevel(String level)
    {
        if (level == null)
        {
            return null;
        }

        String value = level.trim().toLowerCase(Locale.ROOT);

        if (value.equals("warn"))
        {
            return "warning";
        }

        return switch (value)
        {
            case "debug", "info", "warning", "error" -> value;
            default -> null;
        };
    }

    private static LoggerLevel toLoggerLevel(String level)
    {
        String value = canonicalLevel(level);

        if (value == null)
        {
            return LoggerLevel.INFO;
        }

        return switch (value)
        {
            case "debug" -> LoggerLevel.DEBUG;
            case "warning" -> LoggerLevel.WARNING;
            case "error" -> LoggerLevel.ERROR;
            default -> LoggerLevel.INFO;
        };
    }

    private String format(String format, Object... args)
    {
        if (format == null)
        {
            return "null";
        }

        if (args == null || args.length == 0)
        {
            return format;
        }

        if (format.contains("{}"))
        {
            StringBuilder builder = new StringBuilder();
            int start = 0;
            int arg = 0;

            while (arg < args.length)
            {
                int index = format.indexOf("{}", start);

                if (index < 0)
                {
                    break;
                }

                builder.append(format, start, index).append(String.valueOf(args[arg++]));
                start = index + 2;
            }

            builder.append(format.substring(start));

            return builder.toString();
        }

        if (format.contains("%"))
        {
            try
            {
                return String.format(Locale.ROOT, format, args);
            }
            catch (RuntimeException ignored)
            {}
        }

        try
        {
            return MessageFormat.format(format, args);
        }
        catch (RuntimeException ignored)
        {
            return format + " " + Arrays.toString(args);
        }
    }

    private void write(LoggerLevel level, String message)
    {
        if (severity(level) < this.threshold())
        {
            return;
        }

        this.logger.log(level.value, message == null ? "null" : message);
    }

    @Override
    public void error(String message)
    {
        this.write(LoggerLevel.ERROR, message);
    }

    @Override
    public void error(String format, Object... args)
    {
        this.write(LoggerLevel.ERROR, this.format(format, args));
    }

    @Override
    public void warning(String message)
    {
        this.write(LoggerLevel.WARNING, message);
    }

    @Override
    public void warning(String format, Object... args)
    {
        this.write(LoggerLevel.WARNING, this.format(format, args));
    }

    @Override
    public void info(String message)
    {
        this.write(LoggerLevel.INFO, message);
    }

    @Override
    public void info(String format, Object... args)
    {
        this.write(LoggerLevel.INFO, this.format(format, args));
    }

    @Override
    public void debug(String message)
    {
        this.write(LoggerLevel.DEBUG, message);
    }

    @Override
    public void debug(String format, Object... args)
    {
        this.write(LoggerLevel.DEBUG, this.format(format, args));
    }

    @Override
    public void log(String level, String message)
    {
        this.write(toLoggerLevel(level), message);
    }

    @Override
    public void log(String level, String format, Object... args)
    {
        this.write(toLoggerLevel(level), this.format(format, args));
    }

    @Override
    public void setLevel(String level)
    {
        String canonical = canonicalLevel(level);

        if (canonical == null)
        {
            throw new IllegalArgumentException("Unknown log level: " + level);
        }

        this.level = canonical;
    }

    @Override
    public String getLevel()
    {
        return this.level;
    }

    @Override
    public File getFile()
    {
        return this.file;
    }

    @Override
    public IScriptFile getLogFile()
    {
        return this.file == null ? null : new ScriptFile(this.file.toPath());
    }

    /**
     * Whether the given log line happened after the supplied timestamp.
     * Multi-line messages are kept with the line that started them.
     */
    public static boolean isNewLine(LocalDateTime date, String line, boolean isPreviousLineNew)
    {
        if (date.equals(LocalDateTime.of(1, 1, 1, 0, 0, 0)))
        {
            return true;
        }

        int bracketIndex = line.indexOf("]");

        if (bracketIndex == -1)
        {
            return isPreviousLineNew;
        }

        String logDateString = line.substring(1, bracketIndex);
        LocalDateTime logDate = LocalDateTime.parse(logDateString, dtf);

        return logDate.isAfter(date);
    }
}

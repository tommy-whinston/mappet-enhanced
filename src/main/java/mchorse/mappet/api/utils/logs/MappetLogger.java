package mchorse.mappet.api.utils.logs;

import com.google.common.io.Files;
import mchorse.mappet.api.scripts.user.logs.IMappetLogger;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class MappetLogger extends Logger implements IMappetLogger
{
    public static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy_MM_dd HH:mm:ss");

    private File file;

    public MappetLogger(String name, File worldFile)
    {
        super(name, null);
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

                int lastIndex = todayFiles.length == 0 ? 0 : Arrays.stream(todayFiles).map(element ->
                {
                    String fileName = element.getName();
                    return Integer.parseInt(fileName.substring(fileName.lastIndexOf("-") + 1, fileName.lastIndexOf(".")));
                }).max(Comparator.naturalOrder()).orElse(0);

                Files.move(file, new File(logsFolder, LocalDateTime.now().format(dateFormat) + "-" + (lastIndex + 1) + ".log"));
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
            this.addHandler(handler);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        this.setUseParentHandlers(false);
        this.setLevel(Level.ALL);
    }

    @Override
    public void error(String message)
    {
        log(LoggerLevel.ERROR.value, message);
    }

    @Override
    public void debug(String message)
    {
        log(LoggerLevel.DEBUG.value, message);
    }

    public File getFile()
    {
        return this.file;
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



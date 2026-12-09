package mchorse.mappet.client.gui.panels;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.logs.LoggerLevel;
import mchorse.mappet.api.utils.logs.MappetLogger;
import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.client.gui.utils.GuiLoggingLevelList;
import mchorse.mappet.client.gui.utils.GuiScrollLogsElement;
import mchorse.mappet.client.gui.utils.GuiTextLabeledElement;
import mchorse.mappet.client.gui.utils.text.GuiText;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.logs.PacketRequestLogs;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.context.GuiSimpleContextMenu;
import mchorse.mclib.client.gui.mclib.GuiDashboardPanel;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class GuiLogPanel extends GuiDashboardPanel<GuiMappetDashboard>
{
    String lastLogTime = LocalDateTime.of(1, 1, 1, 0, 0, 0).format(MappetLogger.dtf);
    List<String> logLines = new ArrayList<>();
    String search = "";

    GuiScrollLogsElement text;
    GuiLoggingLevelList levelFlags;
    GuiTextLabeledElement searchBar;
    GuiToggleElement toggleClient;

    boolean clientLogs = false;
    boolean searchIgnoreCase = false;
    boolean searchRegex = false;
    boolean searchOnlyMessage = false;
    GuiToggleElement toggleIgnoreCase;
    GuiToggleElement toggleRegex;
    GuiToggleElement toggleOnlyMessage;

    private static final Pattern replacePattern = Pattern.compile("\\r(?=[^\\[\\n])");
    private static final Pattern repeatPattern = Pattern.compile(" \\((\\d+)\\)$");

    public GuiLogPanel(MinecraftClient mc, GuiMappetDashboard dashboard)
    {
        super(mc, dashboard);

        this.context(() ->
        {
            GuiSimpleContextMenu menu = new GuiSimpleContextMenu(mc);

            menu.action(Icons.REFRESH, IKey.lang("mappet.gui.logs.context.update"), this::refresh);

            return menu.shadow();
        });

        /* Source */

        this.toggleClient = new GuiToggleElement(mc, IKey.lang("mappet.gui.logs.client"), (b) -> this.switchSource(b.isToggled()));
        this.toggleClient.flex().relative(this).xy(10, 10).w(0.75F, -10).h(20);

        /* Lines */

        this.text = new GuiScrollLogsElement(mc);
        this.text.background().flex().relative(this).xy(10, 35).w(0.75F, -10).h(1F, -75).column(5).vertical().stretch().scroll().padding(10);

        /* Search */

        this.searchBar = new GuiTextLabeledElement(mc, (s) ->
        {
            this.search = s;

            this.createTextElements();
        }).label(IKey.lang("mappet.gui.search"));

        this.searchBar.flex().relative(this).anchorY(1F).w(0.75F, -10).x(10).h(20).y(1F, -10);
        this.searchBar.field.setMaxStringLength(Integer.MAX_VALUE);

        this.toggleIgnoreCase = new GuiToggleElement(mc, IKey.lang("mappet.gui.logs.toggle.ignore_case"), (b) ->
        {
            this.searchIgnoreCase = b.isToggled();
            this.createTextElements();
        });
        this.toggleIgnoreCase.flex().relative(this).anchorY(1F).anchorX(1F).x(1F, -20).y(1F, -10).w(0.2F, -20).h(20);

        this.toggleRegex = new GuiToggleElement(mc, IKey.lang("mappet.gui.logs.toggle.regex"), (b) ->
        {
            this.searchRegex = b.isToggled();
            this.toggleIgnoreCase.setEnabled(!b.isToggled());
            this.createTextElements();
        });
        this.toggleRegex.flex().relative(this.toggleIgnoreCase).anchorY(1F).anchorX(1F).wh(1F, 1F).y(-1F, 10).x(1F);

        this.toggleOnlyMessage = new GuiToggleElement(mc, IKey.lang("mappet.gui.logs.toggle.onlyMessage"), (b) ->
        {
            this.searchOnlyMessage = b.isToggled();
            this.createTextElements();
        });
        this.toggleOnlyMessage.flex().relative(this.toggleRegex).anchorY(1F).anchorX(1F).wh(1F, 1F).y(-1F, 10).x(1F);

        /* Levels */

        this.levelFlags = new GuiLoggingLevelList(mc, (l) -> this.createTextElements());
        this.levelFlags.background().flex().relative(this).anchorX(1F)
                .x(1F, -10).y(10).w(0.2F).h(0.5F, -20)
                .column(10).vertical().stretch().scroll().padding(10);
        this.levelFlags.resize();

        this.add(this.toggleClient);
        this.add(this.text);
        this.add(this.levelFlags);
        this.add(this.searchBar);
        this.add(this.toggleIgnoreCase);
        this.add(this.toggleRegex);
        this.add(this.toggleOnlyMessage);

        this.resize();
    }

    @Override
    public void appear()
    {
        super.appear();

        this.refresh();
    }

    private void switchSource(boolean client)
    {
        this.clientLogs = client;
        this.logLines.clear();
        this.lastLogTime = LocalDateTime.of(1, 1, 1, 0, 0, 0).format(MappetLogger.dtf);
        this.createTextElements();
        this.refresh();
    }

    private void refresh()
    {
        if (this.clientLogs)
        {
            this.readClientLogs();
        }
        else
        {
            this.sendRequestPacket();
        }
    }

    private void readClientLogs()
    {
        if (Mappet.clientLogger == null)
        {
            return;
        }

        File file = Mappet.clientLogger.getFile();

        if (file == null || !file.isFile())
        {
            return;
        }

        try
        {
            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            LocalDateTime date = LocalDateTime.parse(this.lastLogTime, MappetLogger.dtf);
            boolean previousIsNew = false;
            StringBuilder data = new StringBuilder();

            for (String line : lines)
            {
                if (MappetLogger.isNewLine(date, line, previousIsNew))
                {
                    data.append(line).append('\r');
                    previousIsNew = true;
                }
                else
                {
                    previousIsNew = false;
                }
            }

            if (data.length() > 0)
            {
                this.update(data.toString());
            }
        }
        catch (IOException e)
        {
            Mappet.logClientWarn("Failed to read client logs: " + e.getMessage());
        }
    }

    public boolean isClientLogs()
    {
        return this.clientLogs;
    }

    public void receiveServerLogs(String data)
    {
        if (!this.clientLogs)
        {
            this.update(data);
        }
    }

    public void update(String data)
    {
        this.fillList(data);

        this.updateLastTime();

        this.createTextElements();
    }

    public void createTextElements()
    {
        this.text.removeAll();

        for (String line : this.logLines)
        {
            LoggerLevel level = this.getLineLevel(line);

            if (!this.levelFlags.flags.get(level) || !this.isMatchesSearch(line))
            {
                continue;
            }

            this.text.add(new GuiText(this.mc).text(colorRepeatCounter(line)).color(level.color, false).context(() ->
            {
                GuiSimpleContextMenu menu = new GuiSimpleContextMenu(mc);

                menu.action(Icons.COPY, IKey.lang("mappet.gui.logs.context.copy"), () ->
                {
                    int secondCloseBracket = line.indexOf("]", line.indexOf("]") + 1);
                    mchorse.mclib.client.gui.utils.GuiUtils.setClipboardString(line.substring(secondCloseBracket + 2));
                });

                return menu.shadow();
            }));
        }

        this.text.resize();
    }

    public void fillList(String data)
    {

        data = replacePattern.matcher(data).replaceAll("\n");

        String[] lines = data.split("\r");

        for (String line : lines)
        {
            if (line.equals(""))
            {
                continue;
            }

            this.addLogLine(line);
        }
    }

    /**
     * Consecutive identical errors are folded into the previous line with a
     * repeat counter, e.g. "Script trigger ... failed (5)".
     */
    private void addLogLine(String line)
    {
        if (!this.logLines.isEmpty())
        {
            String previous = this.logLines.get(this.logLines.size() - 1);
            String previousKey = this.getRepeatKey(previous);
            String lineKey = this.getRepeatKey(line);

            if (previousKey != null && previousKey.equals(lineKey)
                && this.isSameMinute(previous, line))
            {
                int count = 1;
                java.util.regex.Matcher matcher = repeatPattern.matcher(previous);

                if (matcher.find())
                {
                    count = Integer.parseInt(matcher.group(1));
                }

                this.logLines.set(this.logLines.size() - 1, line + " (" + (count + 1) + ")");

                return;
            }
        }

        this.logLines.add(line);
    }

    /**
     * Highlight the folded repeat counter in gold so it stays readable
     * against red error text. The stored log line remains unformatted, so
     * merging and copying are unaffected.
     */
    private static String colorRepeatCounter(String line)
    {
        java.util.regex.Matcher matcher = repeatPattern.matcher(line);

        if (!matcher.find())
        {
            return line;
        }

        return line.substring(0, matcher.start()) + "§6(" + matcher.group(1) + ")§r";
    }

    private boolean isSameMinute(String first, String second)
    {
        String firstMinute = this.getMinuteKey(first);
        String secondMinute = this.getMinuteKey(second);

        return firstMinute != null && firstMinute.equals(secondMinute);
    }

    private String getMinuteKey(String line)
    {
        int close = line.indexOf(']');

        if (close < 0)
        {
            return null;
        }

        String timestamp = line.substring(1, close);
        int lastColon = timestamp.lastIndexOf(':');

        return lastColon < 0 ? timestamp : timestamp.substring(0, lastColon);
    }

    private String getRepeatKey(String line)
    {
        int firstClose = line.indexOf(']');
        int secondOpen = firstClose < 0 ? -1 : line.indexOf('[', firstClose + 1);
        int secondClose = secondOpen < 0 ? -1 : line.indexOf(']', secondOpen + 1);

        if (secondClose < 0)
        {
            return null;
        }

        String level = line.substring(secondOpen + 1, secondClose);
        String message = line.substring(secondClose + 1).trim();
        java.util.regex.Matcher matcher = repeatPattern.matcher(message);

        if (matcher.find())
        {
            message = message.substring(0, matcher.start()).trim();
        }

        return level + "\0" + message;
    }

    public void updateLastTime()
    {
        if (this.logLines.isEmpty())
        {
            return;
        }

        String last = this.logLines.get(this.logLines.size() - 1);

        this.lastLogTime = last.substring(1, last.indexOf("]"));
    }

    public boolean isMatchesSearch(String line)
    {
        if (this.searchOnlyMessage)
        {
            int secondIndex = line.indexOf(']', line.indexOf(']') + 1);
            line = line.substring(secondIndex + 1);
        }

        if (this.searchRegex)
        {
            try
            {
                Pattern searchPattern = Pattern.compile(this.search);
                return searchPattern.matcher(line).find();
            }
            catch (Exception e)
            {
                return false;
            }
        }
        else if (this.searchIgnoreCase)
        {
            return line.toLowerCase().contains(this.search.toLowerCase());
        }

        return line.contains(this.search);
    }

    public LoggerLevel getLineLevel(String line)
    {
        int secondOpenBracket = line.indexOf('[', line.indexOf('[') + 1);
        int secondClosedBracket = line.indexOf(']', secondOpenBracket);

        LoggerLevel level = null;

        if (secondClosedBracket != -1)
        {
            level = LoggerLevel.valueOf(line.substring(secondOpenBracket + 1, secondClosedBracket));
        }

        return level;
    }

    public void sendRequestPacket()
    {
        Dispatcher.sendToServer(new PacketRequestLogs().setLastDate(this.lastLogTime));
    }
}
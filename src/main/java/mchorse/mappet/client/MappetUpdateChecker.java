package mchorse.mappet.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mchorse.mappet.Mappet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Checks the GitHub releases page once per game session and tells the player
 * in chat when a newer build for the current Minecraft version exists.
 */
@Environment(EnvType.CLIENT)
public final class MappetUpdateChecker
{
    private static final String API_URL = "https://api.github.com/repos/tommy-whinston/mappet-enhanced/releases?per_page=100";

    private static volatile String latestVersion;
    private static volatile String latestUrl;
    private static boolean requested;
    private static boolean shown;

    private MappetUpdateChecker() {}

    public static synchronized void check()
    {
        if (requested || Mappet.updateNotifications != null && !Mappet.updateNotifications.get())
        {
            return;
        }

        requested = true;

        Thread thread = new Thread(MappetUpdateChecker::fetch, "Mappet update checker");

        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    public static void onJoin()
    {
        showIfPossible();
    }

    private static void fetch()
    {
        try
        {
            HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
            HttpRequest request = HttpRequest.newBuilder(URI.create(API_URL))
                .timeout(Duration.ofSeconds(5))
                .header("User-Agent", "Mappet-Enhanced/" + Mappet.VERSION)
                .header("Accept", "application/vnd.github+json")
                .GET()
                .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200)
            {
                return;
            }

            String version = Mappet.VERSION;
            int dash = version.lastIndexOf('-');
            String suffix = dash < 0 ? "" : version.substring(dash);
            String current = dash < 0 ? version : version.substring(0, dash);
            int[] currentParts = parseVersion(current);
            JsonArray releases = JsonParser.parseString(response.body()).getAsJsonArray();
            int[] bestParts = null;
            String bestVersion = null;
            String bestUrl = null;

            for (JsonElement element : releases)
            {
                if (!element.isJsonObject())
                {
                    continue;
                }

                JsonObject release = element.getAsJsonObject();

                if (release.has("draft") && release.get("draft").getAsBoolean()
                    || release.has("prerelease") && release.get("prerelease").getAsBoolean())
                {
                    continue;
                }

                if (!release.has("tag_name") || !release.has("html_url"))
                {
                    continue;
                }

                String tag = release.get("tag_name").getAsString();
                String normalized = tag.startsWith("v") || tag.startsWith("V") ? tag.substring(1) : tag;

                if (!suffix.isEmpty() && !normalized.endsWith(suffix))
                {
                    continue;
                }

                String versionPart = suffix.isEmpty() ? normalized : normalized.substring(0, normalized.length() - suffix.length());
                int[] parts = parseVersion(versionPart);

                if (bestParts == null || compare(parts, bestParts) > 0)
                {
                    bestParts = parts;
                    bestVersion = normalized;
                    bestUrl = release.get("html_url").getAsString();
                }
            }

            if (bestParts != null && compare(bestParts, currentParts) > 0)
            {
                latestVersion = bestVersion;
                latestUrl = bestUrl;

                Mappet.LOGGER.info("Mappet Enhanced update available: {}", bestVersion);

                MinecraftClient.getInstance().execute(MappetUpdateChecker::showIfPossible);
            }
        }
        catch (Exception e)
        {
            Mappet.LOGGER.debug("Failed to check for Mappet Enhanced updates", e);
        }
    }

    private static void showIfPossible()
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (shown || latestVersion == null || latestUrl == null || client.player == null
            || Mappet.updateNotifications != null && !Mappet.updateNotifications.get())
        {
            return;
        }

        shown = true;

        MutableText message = Text.translatable("mappet.update.available", latestVersion)
            .styled(style -> style
                .withColor(Formatting.YELLOW)
                .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, latestUrl))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.translatable("mappet.update.click"))));

        client.player.sendMessage(message);
    }

    private static int[] parseVersion(String version)
    {
        int[] numbers = new int[3];
        String[] parts = version.split("\\.");

        for (int i = 0; i < numbers.length && i < parts.length; i++)
        {
            String digits = parts[i].replaceAll("[^0-9].*$", "");

            if (!digits.isEmpty())
            {
                try
                {
                    numbers[i] = Integer.parseInt(digits);
                }
                catch (NumberFormatException ignored)
                {}
            }
        }

        return numbers;
    }

    private static int compare(int[] first, int[] second)
    {
        for (int i = 0; i < 3; i++)
        {
            if (first[i] != second[i])
            {
                return Integer.compare(first[i], second[i]);
            }
        }

        return 0;
    }
}

package mchorse.mappet.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ClientLanguage
{
    private static final Map<UUID, String> LANGUAGES = new HashMap<UUID, String>();

    private ClientLanguage() {}

    public static void set(UUID uuid, String language)
    {
        LANGUAGES.put(uuid, language == null ? "en_us" : language);
    }

    public static String get(UUID uuid)
    {
        return LANGUAGES.getOrDefault(uuid, "en_us");
    }
}

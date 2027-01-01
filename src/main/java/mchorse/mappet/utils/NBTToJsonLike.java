package mchorse.mappet.utils;

import net.minecraft.nbt.StringNbtReader;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

/**
 * NBT to JSON-like utility
 *
 * This is successor of {@link NBTToJsonLike} which is better because
 * it also stores the data type of the
 */
public class NBTToJsonLike
{
    public static String toJson(NbtElement base)
    {
        return toJson(base, new StringBuilder(), "").toString();
    }

    /**
     * Write given NBT base element to JSON like format (which
     * preserves NBT data types)
     */
    public static StringBuilder toJson(NbtElement base, StringBuilder builder, String indent)
    {
        if (base instanceof NbtList)
        {
            NbtList list = (NbtList) base;

            builder.append("[\n");

            for (int i = 0; i < list.size(); i++)
            {
                builder.append(indent);
                builder.append("    ");

                toJson(list.get(i), builder, indent + "    ");

                if (i < list.size() - 1)
                {
                    builder.append(",");
                }

                builder.append("\n");
            }

            builder.append(indent);
            builder.append("]");
        }
        else if (base instanceof NbtCompound)
        {
            NbtCompound tag = (NbtCompound) base;

            builder.append("{\n");

            int i = 0;

            for (String key : tag.getKeys())
            {
                builder.append(indent);
                builder.append("    \"");
                builder.append(escapeKey(key));
                builder.append("\": ");

                toJson(tag.get(key), builder, indent + "    ");

                if (i < tag.getSize() - 1)
                {
                    builder.append(",");
                }

                builder.append("\n");

                i++;
            }

            builder.append(indent);
            builder.append("}");
        }
        else
        {
            builder.append(base.toString());
        }

        return builder;
    }

    private static String escapeKey(String key)
    {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < key.length(); i++)
        {
            char c = key.charAt(i);

            switch (c)
            {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }

        return sb.toString();
    }

    /**
     * From JSON (but it can only do a NBT tag compound)
     */
    public static NbtCompound fromJson(String json)
    {
        try
        {
            return StringNbtReader.parse(json);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Write NBT tag compound into a file
     */
    public static void write(File file, NbtCompound tag) throws IOException
    {
        FileUtils.writeStringToFile(file, NBTToJsonLike.toJson(tag), Utils.getCharset());
    }

    /**
     * Read NBT tag compound out of file
     */
    public static NbtCompound read(File file) throws IOException
    {
        String json = FileUtils.readFileToString(file, Utils.getCharset());

        return NBTToJsonLike.fromJson(json);
    }
}
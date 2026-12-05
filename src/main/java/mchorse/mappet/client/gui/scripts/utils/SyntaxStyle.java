package mchorse.mappet.client.gui.scripts.utils;

import net.minecraft.nbt.NbtCompound;

public class SyntaxStyle
{
    public String title;
    public boolean shadow;
    public int primary;
    public int secondary;
    public int identifier;
    public int special;
    public int strings;
    public int comments;
    public int numbers;
    public int other;
    public int lineNumbers;
    public int background;

    public SyntaxStyle()
    {
        this.title = "Monokai";
        this.shadow = true;
        this.primary = 0xf92472;
        this.secondary = 0x67d8ef;
        this.identifier = 0xa6e22b;
        this.special = 0xfd9622;
        this.strings = 0xe7db74;
        this.comments = 0x74705d;
        this.numbers = 0xac80ff;
        this.other = 0xffffff;
        this.lineNumbers = 0x90918b;
        this.background = 0x282923;
    }

    public SyntaxStyle(NbtCompound tag)
    {
        this.title = tag.getString("Title");
        this.shadow = tag.getBoolean("Shadow");
        this.primary = tag.getInt("Primary");
        this.secondary = tag.getInt("Secondary");
        this.identifier = tag.getInt("Identifier");
        this.special = tag.getInt("Special");
        this.strings = tag.getInt("Strings");
        this.comments = tag.getInt("Comments");
        this.numbers = tag.getInt("Numbers");
        this.other = tag.getInt("Other");
        this.lineNumbers = tag.getInt("LineNumbers");
        this.background = tag.getInt("Background");
    }

    public NbtCompound toNBT()
    {
        return this.toNBT(new NbtCompound());
    }

    public NbtCompound toNBT(NbtCompound tag)
    {
        tag.putString("Title", this.title);
        tag.putBoolean("Shadow", this.shadow);
        tag.putInt("Primary", this.primary);
        tag.putInt("Secondary", this.secondary);
        tag.putInt("Identifier", this.identifier);
        tag.putInt("Special", this.special);
        tag.putInt("Strings", this.strings);
        tag.putInt("Comments", this.comments);
        tag.putInt("Numbers", this.numbers);
        tag.putInt("Other", this.other);
        tag.putInt("LineNumbers", this.lineNumbers);
        tag.putInt("Background", this.background);

        return tag;
    }
}
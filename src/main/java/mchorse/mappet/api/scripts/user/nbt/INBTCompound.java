package mchorse.mappet.api.scripts.user.nbt;

import net.minecraft.nbt.NbtCompound;

import java.util.Set;

/**
 * Interface that represents an NBT compound tag
 */
public interface INBTCompound extends INBT
{
    /**
     * Get raw NBT tag compound. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     */
    public NbtCompound getNbtCompound();

    /** Legacy 1.12 API name retained so existing scripts keep working. */
    @Deprecated
    public default NbtCompound getNBTTagCompound()
    {
        return this.getNbtCompound();
    }

    /**
     * Deprecated version of {@link #getNbtCompound} to avoid errors
     * in existing scripts. Use the other method!
     */
    @Deprecated
    public default NbtCompound getNBTTagComound()
    {
        return this.getNBTTagCompound();
    }

    /**
     * Check whether this NBT compound has a value by given key.
     */
    public boolean has(String key);

    /**
     * Get type name of the value stored under given key, or null if missing.
     */
    public String getType(String key);

    /**
     * Check whether the value stored under given key has the given type name.
     */
    public boolean has(String key, String type);

    /** Get byte array stored under given key, or an empty array. */
    public byte[] getByteArray(String key);

    /** Set byte array value by given key. */
    public void setByteArray(String key, byte[] value);

    /** Get int array stored under given key, or an empty array. */
    public int[] getIntArray(String key);

    /** Set int array value by given key. */
    public void setIntArray(String key, int[] value);

    /** Get long array stored under given key, or an empty array. */
    public long[] getLongArray(String key);

    /** Set long array value by given key. */
    public void setLongArray(String key, long[] value);

    /**
     * Get existing compound by key or create a new empty compound attached to this tag.
     */
    public INBTCompound getOrCreateCompound(String key);

    /**
     * Get existing list by key or create a new empty list attached to this tag.
     */
    public INBTList getOrCreateList(String key);

    /** Remove all keys from this compound. */
    public void clear();

    /**
     * Copy missing keys from other compound into this one without overwriting existing keys.
     */
    public INBTCompound merge(INBTCompound other);

    /**
     * Copy missing keys recursively, merging nested compounds without overwriting existing values.
     */
    public INBTCompound mergeDeep(INBTCompound other);

    /** Remove key if present and return whether it was removed. */
    public boolean removeIfPresent(String key);

    /**
     * Remove a value by given key.
     */
    public void remove(String key);

    /**
     * Get all keys.
     */
    public Set<String> keys();

    /* Assignment/query */

    /**
     * Get byte (8-bit integer) value by given key.
     */
    public byte getByte(String key);

    /**
     * Set byte (8-bit integer) value by given key.
     */
    public void setByte(String key, byte value);

    /**
     * Get short (16-bit integer) value by given key.
     */
    public short getShort(String key);

    /**
     * Set short (16-bit integer) value by given key.
     */
    public void setShort(String key, short value);

    /**
     * Get integer (32-bit integer) value by given key.
     */
    public int getInt(String key);

    /**
     * Set integer (32-bit integer) value by given key.
     */
    public void setInt(String key, int value);

    /**
     * Get long (64-bit integer) value by given key.
     */
    public long getLong(String key);

    /**
     * Set long (64-bit integer) value by given key.
     */
    public void setLong(String key, long value);

    /**
     * Get float (32-bit floating point number) value by given key.
     */
    public float getFloat(String key);

    /**
     * Set float (32-bit floating point number) value by given key.
     */
    public void setFloat(String key, float value);

    /**
     * Get double (64-bit floating point number) value by given key.
     */
    public double getDouble(String key);

    /**
     * Set double (64-bit floating point number) value by given key.
     */
    public void setDouble(String key, double value);

    /**
     * Get string value by given key.
     */
    public String getString(String key);

    /**
     * Set string value by given key.
     */
    public void setString(String key, String value);

    /**
     * Get boolean (true or false) value by given key.
     */
    public boolean getBoolean(String key);

    /**
     * Set boolean (true or false) value by given key.
     */
    public void setBoolean(String key, boolean value);

    /**
     * Get NBT compound by given key.
     */
    public INBTCompound getCompound(String key);

    /**
     * Set NBT compound by given key.
     */
    public void setCompound(String key, INBTCompound value);

    /**
     * Get NBT list by given key.
     */
    public INBTList getList(String key);

    /**
     * Set NBT list by given key.
     */
    public void setList(String key, INBTList value);

    /**
     * Set arbitrary NBT.
     *
     * <pre>{@code
     *    var compound = mappet.createCompound();
     *
     *    compound.setNBT("stack", '{id:"minecraft:diamond",Count:64b}');
     *
     *    // {stack:{id:"minecraft:diamond",Count:64b}}
     *    print(compound.stringify());
     * }</pre>
     *
     * @return Whether given NBT code was successfully was inserted.
     */
    public boolean setNBT(String key, String nbt);

    /**
     * Get the value of in this compound by given key of the raw type. Following
     * value types are possible (depending on whatever was found in the compound):
     * INBTCompound, INBTList, String, Double, Long, Float, Int, Short, Byte, or
     * null if the value is absent by given key.
     *
     * <pre>{@code
     *     var tag = mappet.createCompound("{id:\"minecraft:diamond_hoe\",Count:1b}");
     *
     *     c.send(tag.get("id"));
     *     c.send(tag.get("Count"));
     * }</pre>
     *
     * @param key the key of the value
     * @return the value found by that key or null
     */
    public Object get(String key);

    /**
     * Check if this compound is equal to given compound (order of keys doesn't matter).
     *
     * <pre>{@code
     *     var tag1 = mappet.createCompound("{id:\"minecraft:diamond_hoe\",Count:1b}");
     *     var tag2 = mappet.createCompound("{Count:1b,id:\"minecraft:diamond_hoe\"}");
     *
     *     c.send(tag1.equals(tag2));
     * }</pre>
     *
     * @param compound the compound to compare with
     * @return whether this compound is equal to the given compound
     */
    public boolean equals(INBTCompound compound);

    /**
     * Adds a new compound to this compound.
     *
     * <pre>{@code
     *    var tag = mappet.createCompound();
     *    tag.addCompound("compound");
     *    tag.get("compound").putString("x", "123")
     *    c.send(tag) //{compound:{x:"123"}}
     * }</pre>
     */
    public void addCompound(String key);

    /**
     * Dumps to a JSON String.
     * It first replaces the key-value colons with the proper JSON format.
     * Then, it creates a pattern to match the desired numeric literals and boolean values.
     * It checks if the current matched pattern is "0b" or "1b"
     * and replaces them with "false" and "true" respectively.
     * For the other cases, it removes the last character from the matched pattern,
     * effectively removing the type literal.
     *
     * <pre>{@code
     *   var tag = mappet.createCompound("{id:\"minecraft:diamond_hoe\",Count:1b}");
     *   c.send(tag.dumpJSON());
     * }</pre>
     */
    public String dumpJSON();
}

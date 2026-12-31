package mchorse.mappet.api.scripts.user.nbt;

import net.minecraft.nbt.NbtCompound;

import java.util.Set;

/**
 * Interface that represents an NBT compound tag
 *
 * <p>Compounds store key-value pairs of NBT values and may contain nested
 * compounds, lists and primitive arrays. Create one with
 * {@code mappet.createCompound()} or
 * {@code mappet.createCompound('{key:"value"}')}, then read and write values
 * with typed getters and setters.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var tag = mappet.createCompound('{name:"Steve",coins:10}');
 *
 *     tag.setInt("coins", tag.getInt("coins") + 5);
 *     tag.setString("rank", "adventurer");
 *
 *     var stats = tag.getOrCreateCompound("stats");
 *
 *     stats.setInt("kills", 3);
 *
 *     c.send("Coins: " + tag.getInt("coins") + ", keys: " + tag.keys().size());
 *     c.send("JSON: " + tag.dumpJSON());
 * }
 * }</pre>
 */
public interface INBTCompound extends INBT
{
    /**
     * Get raw NBT tag compound. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{name:\"Steve\"}");
     *     var raw = tag.getNbtCompound();
     *
     *     c.send("Raw NBT: " + raw);
     * }
     * }</pre>
     *
     * @return underlying NBT compound
     */
    public NbtCompound getNbtCompound();

    /**
     * Legacy 1.12 API name retained so existing scripts keep working.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{name:\"Steve\"}");
     *     var raw = tag.getNBTTagCompound();
     *
     *     c.send("Raw NBT: " + raw);
     * }
     * }</pre>
     *
     * @return underlying NBT compound
     */
    @Deprecated
    public default NbtCompound getNBTTagCompound()
    {
        return this.getNbtCompound();
    }

    /**
     * Deprecated version of {@link #getNbtCompound} to avoid errors
     * in existing scripts. Use the other method!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{name:\"Steve\"}");
     *     var raw = tag.getNBTTagComound();
     *
     *     c.send("Raw NBT: " + raw);
     * }
     * }</pre>
     *
     * @return underlying NBT compound
     */
    @Deprecated
    public default NbtCompound getNBTTagComound()
    {
        return this.getNBTTagCompound();
    }

    /**
     * Check whether this NBT compound has a value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{coins:10}");
     *
     *     if (tag.has("coins"))
     *     {
     *         c.send("Coins: " + tag.getInt("coins"));
     *     }
     * }
     * }</pre>
     *
     * @param key NBT key to check
     * @return true if a value is stored under the given key
     */
    public boolean has(String key);

    /**
     * Get type name of the value stored under given key, or null if missing.
     * Possible type names are {@code "byte"}, {@code "short"}, {@code "int"},
     * {@code "long"}, {@code "float"}, {@code "double"}, {@code "byte_array"},
     * {@code "string"}, {@code "list"}, {@code "compound"}, {@code "int_array"}
     * and {@code "long_array"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{name:\"Steve\",level:5}");
     *
     *     c.send("name: " + tag.getType("name") + ", level: " + tag.getType("level"));
     * }
     * }</pre>
     *
     * @param key NBT key to inspect
     * @return value type name, or null when the key is missing
     */
    public String getType(String key);

    /**
     * Check whether the value stored under given key has the given type name.
     * Type comparison is case-insensitive.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{name:\"Steve\",level:5}");
     *
     *     if (tag.has("name", "string") && tag.has("level", "int"))
     *     {
     *         c.send("Both keys have expected types");
     *     }
     * }
     * }</pre>
     *
     * @param key NBT key to check
     * @param type expected type name, for example {@code "string"} or {@code "int"}
     * @return true if the key exists and holds a value of the given type
     */
    public boolean has(String key, String type);

    /**
     * Get byte array stored under given key, or an empty array.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setByteArray("flags", Java.to([1, 2, 3], "byte[]"));
     *
     *     var flags = tag.getByteArray("flags");
     *
     *     c.send("Length: " + flags.length + ", first: " + flags[0]);
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return byte array stored under the key, or an empty array
     */
    public byte[] getByteArray(String key);

    /**
     * Set byte array value by given key. Passing {@code null} stores an empty
     * array.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setByteArray("flags", Java.to([1, 2, 3], "byte[]"));
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value byte array to store
     */
    public void setByteArray(String key, byte[] value);

    /**
     * Get int array stored under given key, or an empty array.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setIntArray("scores", Java.to([10, 20, 30], "int[]"));
     *
     *     var scores = tag.getIntArray("scores");
     *
     *     c.send("Length: " + scores.length + ", first: " + scores[0]);
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return int array stored under the key, or an empty array
     */
    public int[] getIntArray(String key);

    /**
     * Set int array value by given key. Passing {@code null} stores an empty
     * array.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setIntArray("scores", Java.to([10, 20, 30], "int[]"));
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value int array to store
     */
    public void setIntArray(String key, int[] value);

    /**
     * Get long array stored under given key, or an empty array.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setLongArray("timestamps", Java.to([1000, 2000], "long[]"));
     *
     *     var timestamps = tag.getLongArray("timestamps");
     *
     *     c.send("Length: " + timestamps.length + ", first: " + timestamps[0]);
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return long array stored under the key, or an empty array
     */
    public long[] getLongArray(String key);

    /**
     * Set long array value by given key. Passing {@code null} stores an empty
     * array.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setLongArray("timestamps", Java.to([1000, 2000], "long[]"));
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value long array to store
     */
    public void setLongArray(String key, long[] value);

    /**
     * Get existing compound by key or create a new empty compound attached to this tag.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *     var stats = tag.getOrCreateCompound("stats");
     *
     *     stats.setInt("kills", 3);
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key of the nested compound
     * @return existing or newly created compound attached to this tag
     */
    public INBTCompound getOrCreateCompound(String key);

    /**
     * Get existing list by key or create a new empty list attached to this tag.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *     var party = tag.getOrCreateList("party");
     *
     *     party.addString("Steve");
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key of the list
     * @return existing or newly created list attached to this tag
     */
    public INBTList getOrCreateList(String key);

    /**
     * Remove all keys from this compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{a:1,b:2}");
     *
     *     tag.clear();
     *     c.send("Keys left: " + tag.keys().size());
     * }
     * }</pre>
     */
    public void clear();

    /**
     * Copy missing keys from other compound into this one without overwriting existing keys.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{a:1}");
     *     var other = mappet.createCompound("{a:2,b:3}");
     *
     *     tag.merge(other);
     *     c.send(tag.stringify()); // {a:1,b:3}
     * }
     * }</pre>
     *
     * @param other compound to copy missing keys from
     * @return this compound for chaining
     */
    public INBTCompound merge(INBTCompound other);

    /**
     * Copy missing keys recursively, merging nested compounds without overwriting existing values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{stats:{speed:1},name:\"Steve\"}");
     *     var other = mappet.createCompound("{stats:{speed:5,luck:2},level:3}");
     *
     *     tag.mergeDeep(other);
     *     c.send(tag.stringify()); // {stats:{speed:1,luck:2},name:"Steve",level:3}
     * }
     * }</pre>
     *
     * @param other compound to recursively copy missing keys from
     * @return this compound for chaining
     */
    public INBTCompound mergeDeep(INBTCompound other);

    /**
     * Remove key if present and return whether it was removed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{coins:10}");
     *
     *     if (tag.removeIfPresent("coins"))
     *     {
     *         c.send("Coins removed");
     *     }
     * }
     * }</pre>
     *
     * @param key NBT key to remove
     * @return true if the key was present and got removed
     */
    public boolean removeIfPresent(String key);

    /**
     * Remove a value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{coins:10,name:\"Steve\"}");
     *
     *     tag.remove("coins");
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to remove
     */
    public void remove(String key);

    /**
     * Get all keys.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{coins:10,name:\"Steve\"}");
     *
     *     for each (var key in tag.keys())
     *     {
     *         c.send("Key: " + key);
     *     }
     * }
     * }</pre>
     *
     * @return set of keys stored in this compound
     */
    public Set<String> keys();

    /* Assignment/query */

    /**
     * Get byte (8-bit integer) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{slot:3b}");
     *
     *     c.send("Slot: " + tag.getByte("slot"));
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return stored byte value, or 0 when missing or not numeric
     */
    public byte getByte(String key);

    /**
     * Set byte (8-bit integer) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setByte("slot", 3);
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value byte value to store
     */
    public void setByte(String key, byte value);

    /**
     * Get short (16-bit integer) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{distance:120s}");
     *
     *     c.send("Distance: " + tag.getShort("distance"));
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return stored short value, or 0 when missing or not numeric
     */
    public short getShort(String key);

    /**
     * Set short (16-bit integer) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setShort("distance", 120);
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value short value to store
     */
    public void setShort(String key, short value);

    /**
     * Get integer (32-bit integer) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{coins:25}");
     *
     *     c.send("Coins: " + tag.getInt("coins"));
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return stored integer value, or 0 when missing or not numeric
     */
    public int getInt(String key);

    /**
     * Set integer (32-bit integer) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setInt("coins", 25);
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value integer value to store
     */
    public void setInt(String key, int value);

    /**
     * Get long (64-bit integer) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{timestamp:1700000000000L}");
     *
     *     c.send("Timestamp: " + tag.getLong("timestamp"));
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return stored long value, or 0 when missing or not numeric
     */
    public long getLong(String key);

    /**
     * Set long (64-bit integer) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setLong("timestamp", 1700000000000);
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value long value to store
     */
    public void setLong(String key, long value);

    /**
     * Get float (32-bit floating point number) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{speed:1.5f}");
     *
     *     c.send("Speed: " + tag.getFloat("speed"));
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return stored float value, or 0 when missing or not numeric
     */
    public float getFloat(String key);

    /**
     * Set float (32-bit floating point number) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setFloat("speed", 1.5);
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value float value to store
     */
    public void setFloat(String key, float value);

    /**
     * Get double (64-bit floating point number) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{health:20.5d}");
     *
     *     c.send("Health: " + tag.getDouble("health"));
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return stored double value, or 0 when missing or not numeric
     */
    public double getDouble(String key);

    /**
     * Set double (64-bit floating point number) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setDouble("health", 20.5);
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value double value to store
     */
    public void setDouble(String key, double value);

    /**
     * Get string value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{name:\"Steve\"}");
     *
     *     c.send("Name: " + tag.getString("name"));
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return stored string value, or an empty string when missing
     */
    public String getString(String key);

    /**
     * Set string value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("name", "Steve");
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value string value to store
     */
    public void setString(String key, String value);

    /**
     * Get boolean (true or false) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{enabled:1b}");
     *
     *     c.send("Enabled: " + tag.getBoolean("enabled"));
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return stored boolean value, or false when missing or not a boolean byte
     */
    public boolean getBoolean(String key);

    /**
     * Set boolean (true or false) value by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setBoolean("enabled", true);
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value boolean value to store
     */
    public void setBoolean(String key, boolean value);

    /**
     * Get NBT compound by given key. Returns an empty compound when the key is
     * missing or doesn't hold a compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{player:{name:\"Steve\"}}");
     *     var player = tag.getCompound("player");
     *
     *     c.send("Player name: " + player.getString("name"));
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return compound stored under the key, or an empty compound
     */
    public INBTCompound getCompound(String key);

    /**
     * Set NBT compound by given key. Passing {@code null} is ignored.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *     var player = mappet.createCompound("{name:\"Steve\"}");
     *
     *     tag.setCompound("player", player);
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value compound to store
     */
    public void setCompound(String key, INBTCompound value);

    /**
     * Get NBT list by given key. Returns an empty list when the key is missing
     * or doesn't hold a list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{party:[\"Steve\",\"Alex\"]}");
     *     var party = tag.getList("party");
     *
     *     c.send("Party size: " + party.size());
     * }
     * }</pre>
     *
     * @param key NBT key to read
     * @return list stored under the key, or an empty list
     */
    public INBTList getList(String key);

    /**
     * Set NBT list by given key.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *     var party = mappet.createList();
     *
     *     party.addString("Steve");
     *     party.addString("Alex");
     *     tag.setList("party", party);
     *
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @param key NBT key to write
     * @param value list to store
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

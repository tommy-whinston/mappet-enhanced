package mchorse.mappet.api.scripts.user.nbt;

import net.minecraft.nbt.NbtList;

/**
 * Interface that represents an NBT list tag
 *
 * <p>Create new lists with {@code mappet.createList(...)} or obtain them from
 * compounds and other lists. Elements can be accessed through typed getters
 * and setters or wrapped as {@link INBTCompound}/{@link INBTList} tags.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var list = mappet.createList();
 *
 *     list.addInt(10);
 *     list.addString("hello");
 *     list.addCompound(mappet.createCompound('{name:"Alex",level:5}'));
 *
 *     c.send("Size: " + list.size() + ", first: " + list.getValue(0) + ", second: " + list.getString(1));
 *     c.send("Player: " + list.getCompound(2).getString("name"));
 *
 *     list.remove(0);
 *     c.send("After removal: " + list.stringify());
 * }
 * }</pre>
 */
public interface INBTList extends INBT
{
    /**
     * Get raw NBT tag list. <b>BEWARE:</b> you need to know the MCP
     * mappings in order to directly call methods on this instance!
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList("[1, 2, 3]");
     *     var raw = list.getNbtList();
     *
     *     c.send("Raw list: " + raw);
     * }
     * }</pre>
     *
     * @return underlying Minecraft NBT list tag
     */
    public NbtList getNbtList();

    /**
     * Legacy 1.12 API name retained so existing scripts keep working.
     * Returns the same raw NBT list tag as {@link #getNbtList()}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList("[1, 2, 3]");
     *     var raw = list.getNBTTagList();
     *
     *     c.send("Raw list: " + raw);
     * }
     * }</pre>
     *
     * @return underlying Minecraft NBT list tag
     * @deprecated use {@link #getNbtList()} instead
     */
    @Deprecated
    public default NbtList getNBTTagList()
    {
        return this.getNbtList();
    }

    /**
     * Check whether this list has an element at given index (instead of
     * checking manually for index to be within 0..size-1 range)
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList("[10, 20, 30]");
     *
     *     c.send("Index 1 exists: " + list.has(1));
     *     c.send("Index 5 exists: " + list.has(5));
     * }
     * }</pre>
     *
     * @param index zero-based index to check
     * @return true if the index is within the list bounds
     */
    public boolean has(int index);

    /**
     * Remove an element at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList("[10, 20, 30]");
     *
     *     list.remove(1);
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param index zero-based index of the element to remove
     */
    public void remove(int index);

    /**
     * Get byte (8-bit integer) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addByte(5);
     *     c.send("Byte: " + list.getByte(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return byte value, or {@code 0} when the element is not a byte tag
     */
    public byte getByte(int index);

    /**
     * Set byte (8-bit integer) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addByte(5);
     *     list.setByte(0, 10);
     *     c.send("Byte: " + list.getByte(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element to replace
     * @param value byte value to store
     */
    public void setByte(int index, byte value);

    /**
     * Add byte (8-bit integer) value at the end of the list
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addByte(5);
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param value byte value to append
     */
    public void addByte(byte value);

    /**
     * Get short (16-bit integer) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addShort(500);
     *     c.send("Short: " + list.getShort(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return short value, or {@code 0} when the element is not a short tag
     */
    public short getShort(int index);

    /**
     * Set short (16-bit integer) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addShort(500);
     *     list.setShort(0, 750);
     *     c.send("Short: " + list.getShort(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element to replace
     * @param value short value to store
     */
    public void setShort(int index, short value);

    /**
     * Add short (16-bit integer) value at the end of the list
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addShort(500);
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param value short value to append
     */
    public void addShort(short value);

    /**
     * Get integer (32-bit integer) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addInt(42);
     *     c.send("Integer: " + list.getInt(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return integer value, or {@code 0} when the element is not an int tag
     */
    public int getInt(int index);

    /**
     * Set integer (32-bit integer) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addInt(42);
     *     list.setInt(0, 100);
     *     c.send("Integer: " + list.getInt(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element to replace
     * @param value integer value to store
     */
    public void setInt(int index, int value);

    /**
     * Add integer (32-bit integer) value at the end of the list
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addInt(42);
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param value integer value to append
     */
    public void addInt(int value);

    /**
     * Get long (64-bit integer) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addLong(1234567890123);
     *     c.send("Long: " + list.getLong(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return long value, or {@code 0} when the element is not a long tag
     */
    public long getLong(int index);

    /**
     * Set long (64-bit integer) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addLong(1234567890123);
     *     list.setLong(0, 9876543210987);
     *     c.send("Long: " + list.getLong(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element to replace
     * @param value long value to store
     */
    public void setLong(int index, long value);

    /**
     * Add long (64-bit integer) value at the end of the list
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addLong(1234567890123);
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param value long value to append
     */
    public void addLong(long value);

    /**
     * Get float (32-bit floating point number) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addFloat(1.5);
     *     c.send("Float: " + list.getFloat(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return float value, or {@code 0} when the element is not a float tag
     */
    public float getFloat(int index);

    /**
     * Set float (32-bit floating point number) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addFloat(1.5);
     *     list.setFloat(0, 2.5);
     *     c.send("Float: " + list.getFloat(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element to replace
     * @param value float value to store
     */
    public void setFloat(int index, float value);

    /**
     * Add float (32-bit floating point number) value at the end of the list
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addFloat(1.5);
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param value float value to append
     */
    public void addFloat(float value);

    /**
     * Get double (64-bit floating point number) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addDouble(3.14159);
     *     c.send("Double: " + list.getDouble(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return double value, or {@code 0} when the element is not a double tag
     */
    public double getDouble(int index);

    /**
     * Set double (64-bit floating point number) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addDouble(3.14159);
     *     list.setDouble(0, 2.71828);
     *     c.send("Double: " + list.getDouble(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element to replace
     * @param value double value to store
     */
    public void setDouble(int index, double value);

    /**
     * Add double (64-bit floating point number) value at the end of the list
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addDouble(3.14159);
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param value double value to append
     */
    public void addDouble(double value);

    /**
     * Get string value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addString("Hello");
     *     c.send("String: " + list.getString(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return string value, or an empty string when the element is not a string tag
     */
    public String getString(int index);

    /**
     * Set string value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addString("Hello");
     *     list.setString(0, "World");
     *     c.send("String: " + list.getString(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element to replace
     * @param value string value to store
     */
    public void setString(int index, String value);

    /**
     * Add string value at the end of the list
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addString("Hello");
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param value string value to append
     */
    public void addString(String value);

    /**
     * Get boolean (true or false) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addBoolean(true);
     *     c.send("Boolean: " + list.getBoolean(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return true when the element is a byte tag with a non-zero value
     */
    public boolean getBoolean(int index);

    /**
     * Set boolean (true or false) value at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addBoolean(true);
     *     list.setBoolean(0, false);
     *     c.send("Boolean: " + list.getBoolean(0));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element to replace
     * @param value boolean value to store
     */
    public void setBoolean(int index, boolean value);

    /**
     * Add boolean (true or false) value at the end of the list
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addBoolean(true);
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param value boolean value to append
     */
    public void addBoolean(boolean value);

    /**
     * Get NBT compound at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *     var tag = mappet.createCompound('{name:"Alex",level:5}');
     *
     *     list.addCompound(tag);
     *     c.send("Name: " + list.getCompound(0).getString("name"));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return wrapped NBT compound
     */
    public INBTCompound getCompound(int index);

    /**
     * Set NBT compound at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addCompound(mappet.createCompound('{name:"Alex"}'));
     *     list.setCompound(0, mappet.createCompound('{name:"Steve"}'));
     *     c.send("Name: " + list.getCompound(0).getString("name"));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element to replace
     * @param value compound wrapper to store
     */
    public void setCompound(int index, INBTCompound value);

    /**
     * Add NBT compound at the end of the list
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addCompound(mappet.createCompound('{name:"Alex"}'));
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param value compound wrapper to append
     */
    public void addCompound(INBTCompound value);

    /**
     * Get NBT list at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addList(mappet.createList("[1, 2, 3]"));
     *     c.send("Nested size: " + list.getList(0).size());
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return wrapped NBT list
     */
    public INBTList getList(int index);

    /**
     * Set NBT list at given index
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addList(mappet.createList("[1, 2, 3]"));
     *     list.setList(0, mappet.createList("[4, 5]"));
     *     c.send("Nested size: " + list.getList(0).size());
     * }
     * }</pre>
     *
     * @param index zero-based index of the element to replace
     * @param value list wrapper to store
     */
    public void setList(int index, INBTList value);

    /**
     * Add NBT list at the end of the list
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addList(mappet.createList("[1, 2, 3]"));
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param value list wrapper to append
     */
    public void addList(INBTList value);

    /**
     * Append all elements from another list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var numbers = mappet.createList("[1, 2]");
     *     var more = mappet.createList("[3, 4]");
     *
     *     numbers.addAll(more);
     *     c.send(numbers.stringify());
     * }
     * }</pre>
     *
     * @param list list whose elements are appended to this list
     */
    public void addAll(INBTList list);

    /**
     * Remove all elements from this list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList("[1, 2, 3]");
     *
     *     list.clear();
     *     c.send("Size after clear: " + list.size());
     * }
     * }</pre>
     */
    public void clear();

    /**
     * Insert an NBT wrapper (compound or list) at given index.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addCompound(mappet.createCompound('{name:"Alex"}'));
     *     list.insert(0, mappet.createCompound('{name:"Steve"}'));
     *     c.send("First: " + list.getCompound(0).getString("name"));
     * }
     * }</pre>
     *
     * @param index insertion index, clamped to the list size
     * @param value compound or list wrapper to insert
     */
    public void insert(int index, INBT value);

    /**
     * Check whether this list contains an element equal to the given NBT wrapper.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *     var tag = mappet.createCompound('{name:"Alex"}');
     *
     *     list.addCompound(tag);
     *     c.send("Contains Alex: " + list.contains(tag));
     * }
     * }</pre>
     *
     * @param value compound or list wrapper to look for
     * @return true if an equal element is present in this list
     */
    public boolean contains(INBT value);

    /**
     * Get index of an element equal to the given NBT wrapper, or -1.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *     var tag = mappet.createCompound('{name:"Alex"}');
     *
     *     list.addCompound(tag);
     *     c.send("Index of Alex: " + list.indexOf(tag));
     * }
     * }</pre>
     *
     * @param value compound or list wrapper to look for
     * @return zero-based index of the matching element, or {@code -1} if not found
     */
    public int indexOf(INBT value);

    /**
     * Get NBT wrapper for compound or list element at index, or null for scalars/missing.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addCompound(mappet.createCompound('{name:"Alex"}'));
     *
     *     var element = list.get(0);
     *
     *     if (element !== null)
     *     {
     *         c.send("Element: " + element.stringify());
     *     }
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return wrapped compound or list, or {@code null} for scalar elements and missing indices
     */
    public INBT get(int index);

    /**
     * Get a scalar value or NBT wrapper at given index, or null when out of bounds.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addInt(42);
     *     list.addString("hello");
     *
     *     c.send("First: " + list.getValue(0) + ", second: " + list.getValue(1));
     * }
     * }</pre>
     *
     * @param index zero-based index of the element
     * @return scalar value or wrapped compound/list, or {@code null} when out of bounds
     */
    public Object getValue(int index);

    /**
     * Append a scalar, JavaScript value, array or object to this list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addValue({name: "Alex", level: 5});
     *     list.addValue({name: "Steve", level: 7});
     *
     *     c.send("First player: " + list.getCompound(0).getString("name"));
     * }
     * }</pre>
     *
     * @param value scalar, JavaScript array or object to convert and append
     */
    public void addValue(Object value);

    /**
     * Turns a NBT list into a Java array.
     *
     * <pre>{@code
     *     var tag = mappet.createCompound("{id:[0,2,4]}");
     *
     *     c.send(tag.get("id").toArray()[1]); // 2
     * }</pre>
     *
     * @return an array of the list's elements
     */
    public Object[] toArray();
}

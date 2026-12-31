package mchorse.mappet.api.scripts.user.nbt;

/**
 * Common interface for NBT data types.
 *
 * <p>Base type for NBT tags such as compounds, lists and primitive values
 * created with the {@code mappet.create...} helpers (for example
 * {@code mappet.createCompound(...)}). It provides type inspection, conversion
 * to JavaScript/JSON, copying and merging.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var tag = mappet.createCompound("{name:\"Steve\",level:5}");
 *     var extra = mappet.createCompound("{coins:100}");
 *     var copy = tag.copy();
 *
 *     tag.combine(extra);
 *
 *     c.send("NBT type: " + tag.getType() + ", entries: " + tag.size());
 *     c.send("JSON: " + tag.toJson());
 *     c.send("Copy unchanged: " + copy.isSame(mappet.createCompound("{name:\"Steve\",level:5}")));
 *     c.send("Combined coins: " + tag.toJS().coins);
 * }
 * }</pre>
 */
public interface INBT
{
    /**
     * Get NBT type name: "byte", "short", "int", "long", "float", "double",
     * "string", "list", "compound", "byte_array", "int_array" or "long_array".
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{id:\"minecraft:diamond\",Count:3}");
     *
     *     c.send("NBT type: " + tag.getType());
     * }
     * }</pre>
     *
     * @return NBT type name
     */
    public String getType();

    /**
     * Check whether this NBT value is a numeric tag. Compounds and lists
     * return {@code false}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{level:5}");
     *
     *     c.send("Is number: " + tag.isNumber());
     * }
     * }</pre>
     *
     * @return true if this NBT value is numeric
     */
    public boolean isNumber();

    /**
     * Check whether this NBT value is a string tag. Compounds and lists
     * return {@code false}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{name:\"Steve\"}");
     *
     *     c.send("Is string: " + tag.isString());
     * }
     * }</pre>
     *
     * @return true if this NBT value is a string
     */
    public boolean isString();

    /**
     * Convert this NBT value into a real JavaScript value.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{name:\"Steve\",level:5}");
     *     var data = tag.toJS();
     *
     *     c.send(data.name + " is level " + data.level);
     * }
     * }</pre>
     *
     * @return JavaScript value converted from this NBT tag
     */
    public Object toJS();

    /**
     * Serialize this NBT value into a JSON string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{id:\"minecraft:diamond\",Count:3}");
     *
     *     c.send(tag.toJson());
     * }
     * }</pre>
     *
     * @return JSON string representation
     */
    public String toJson();

    /**
     * Check whether this NBT data is an NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{a:1}");
     *
     *     c.send("Is compound: " + tag.isCompound());
     * }
     * }</pre>
     *
     * @return true if this NBT tag is a compound
     */
    public boolean isCompound();

    /**
     * Check whether this NBT data is an NBT list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList("[1, 2, 3]");
     *
     *     c.send("Is list: " + list.isList());
     * }
     * }</pre>
     *
     * @return true if this NBT tag is a list
     */
    public boolean isList();

    /**
     * Convert this NBT structure to string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{name:\"Steve\",level:5}");
     *
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @return string representation of this NBT tag
     */
    public String stringify();

    /**
     * Check whether this NBT tag is empty.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     if (tag.isEmpty())
     *     {
     *         c.send("NBT is empty");
     *     }
     * }
     * }</pre>
     *
     * @return true if the tag has no elements
     */
    public boolean isEmpty();

    /**
     * Get the size (amount of elements) in this NBT tag.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{a:1,b:2,c:3}");
     *
     *     c.send("Entries: " + tag.size());
     * }
     * }</pre>
     *
     * @return number of elements in this NBT tag
     */
    public int size();

    /**
     * Create a copy of this NBT tag.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var original = mappet.createCompound("{coins:10}");
     *     var copy = original.copy();
     *
     *     original.setInt("coins", 0);
     *     c.send("Copy: " + copy.stringify());
     * }
     * }</pre>
     *
     * @return independent copy of this NBT tag
     */
    public INBT copy();

    /**
     * Add given NBT data's values on top of this one.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var target = mappet.createCompound("{a:1}");
     *     var source = mappet.createCompound("{b:2}");
     *
     *     target.combine(source);
     *     c.send(target.stringify());
     * }
     * }</pre>
     *
     * @param nbt NBT data to combine with this one
     */
    public void combine(INBT nbt);

    /**
     * Check whether given NBT tag is same as this one.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.createCompound("{name:\"Steve\",level:5}");
     *     var b = mappet.createCompound("{level:5,name:\"Steve\"}");
     *
     *     c.send("Same: " + a.isSame(b));
     * }
     * }</pre>
     *
     * @param nbt NBT tag to compare with
     * @return true if both NBT tags are equal
     */
    public boolean isSame(INBT nbt);
}

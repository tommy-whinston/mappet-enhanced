package mchorse.mappet.api.scripts.user.factory;

import mchorse.mappet.api.scripts.code.Constants;
import mchorse.mappet.api.scripts.user.IScriptEvent;
import mchorse.mappet.api.scripts.user.IScriptServer;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.blocks.IScriptBlockState;
import mchorse.mappet.api.scripts.user.blocks.IScriptTileEntity;
import mchorse.mappet.api.scripts.user.content.IScriptCommandManager;
import mchorse.mappet.api.scripts.user.content.IScriptCustomBlock;
import mchorse.mappet.api.scripts.user.content.IScriptCustomCommand;
import mchorse.mappet.api.scripts.user.content.IScriptCustomItem;
import mchorse.mappet.api.scripts.user.content.IScriptDataSlots;
import mchorse.mappet.api.scripts.user.content.IScriptFaction;
import mchorse.mappet.api.scripts.user.content.IScriptFactions;
import mchorse.mappet.api.scripts.user.content.IScriptNpcTemplate;
import mchorse.mappet.api.scripts.user.content.IScriptPermissions;
import mchorse.mappet.api.scripts.user.content.IScriptQuest;
import mchorse.mappet.api.scripts.user.content.IScriptQuestManager;
import mchorse.mappet.api.scripts.user.content.IScriptRecipe;
import mchorse.mappet.api.scripts.user.content.IScriptRecipeManager;
import mchorse.mappet.api.scripts.user.content.IScriptRegionTileEntity;
import mchorse.mappet.api.scripts.user.data.ScriptBox;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.logs.IMappetLogger;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.nbt.INBTList;
import mchorse.mappet.api.scripts.user.util.IScriptFile;
import mchorse.mappet.api.scripts.user.util.IScriptMath;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.particle.ParticleType;

import javax.vecmath.Matrix3d;
import javax.vecmath.Matrix4d;
import javax.vecmath.Vector2d;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;
import java.util.List;
import java.util.Map;

/**
 * Scripting API factory that allows to initialize/create different stuff.
 *
 * <p>You can access it in the script as <code>mappet</code> global variable. Here is a
 * code example:</p>
 *
 * <pre>{@code
 *    function main(c) {
 *        // Create a diamond hoe using Mappet's factory
 *        var item = mappet.createItem("minecraft:diamond_hoe");
 *
 *        c.getSubject().setMainItem(item);
 *    }
 * }</pre>
 */
public interface IScriptFactory
{
    /**
     * Get a block state that can be used to place and compare blocks in
     * the {@link IScriptWorld}.
     *
     * <pre>{@code
     *    var fence = mappet.createBlockState("minecraft:fence", 0);
     *
     *    // minecraft:fence 0
     *    c.send(fence.getBlockId() + " " + fence.getMeta());
     * }</pre>
     */
    public IScriptBlockState createBlockState(String blockId, int meta);


    /**
     * Create a block state with the default meta value. Properties can be
     * given in brackets after the block ID.
     *
     * <pre>{@code
     * var fence = mappet.createBlockState("minecraft:oak_fence");
     * var stairs = mappet.createBlockState("minecraft:oak_stairs[facing=east,half=top]");
     * var lamp = mappet.createBlockState("mappet:custom/demo_lamp[lit=true,color=green,level=3]");
     *
     * // minecraft:oak_fence 0
     * c.send(fence.getBlockId() + " " + fence.getMeta());
     * }</pre>
     */
    IScriptBlockState createBlockState(String blockId);

    /**
     * Create an empty NBT compound.
     *
     * <pre>{@code
     *    var tag = mappet.createCompound();
     *
     *    tag.putString("id", "minecraft:diamond_hoe");
     *    tag.putByte("Count", 1);
     *
     *    var item = mappet.createItemNBT(tag);
     *
     *    // {id:"minecraft:diamond_hoe",Count:1b,Damage:0s}
     *    c.send(item.serialize());
     * }</pre>
     */
    public default INBTCompound createCompound()
    {
        return this.createCompound(null);
    }

    /**
     * Parse an NBT compound data out of given string, if string NBT was
     * invalid then an empty compound will be returned.
     *
     * <pre>{@code
     *    var tag = mappet.createCompound("{id:\"minecraft:diamond_hoe\",Count:1b}");
     *    var item = mappet.createItemNBT(tag);
     *
     *    // {id:"minecraft:diamond_hoe",Count:1b,Damage:0s}
     *    c.send(item.serialize());
     * }</pre>
     */
    public INBTCompound createCompound(String nbt);

    /**
     * Turn a JS object into an NBT compound.
     *
     * <p><b>BEWARE</b>: when converting JS object to NBT keep in mind some
     * limitations of the NBT format:</p>
     *
     * <ul>
     *     <li>NBT supports multiple number storage formats (byte, short, int, long, float,
     *     double) so the converter will only be able to convert numbers to either
     *     integer or double NBT tags, depending on how did you got the number, <code>42</code>
     *     being an integer, and <code>42.0</code> being a double.</li>
     *     <li>NBT lists support only storage of a <b>single type</b> at once, so if you
     *     provide an JS array like <code>[0, 1, 2, "test", {a:1,b:2}, 4, [0, 0, 0], 5.5]</code>
     *     then <b>only the the first element's</b> type will be taken in account, and the
     *     resulted NBT list will turn out like <code>[0.0d, 1.0d, 2.0d, 4.0d, 5.5d]</code>.
     *     <b>In case with numbers</b> if you had first integers, and somewhere in the
     *     middle in the list you got a double, then the integer type <b>will get converted
     *     to double</b>!</li>
     * </ul>
     *
     * <pre>{@code
     *    var tag = mappet.createCompoundFromJS({id:"minecraft:diamond_hoe",Count:1});
     *    var item = mappet.createItemNBT(tag);
     *
     *    // {id:"minecraft:diamond_hoe",Count:1b,Damage:0s}
     *    c.send(item.serialize());
     * }</pre>
     */
    public INBTCompound createCompoundFromJS(Object jsObject);

    /**
     * Create an empty NBT list.
     *
     * <pre>{@code
     *    var list = mappet.createList();
     *
     *    list.addInt(1);
     *    list.addInt(2);
     *    list.addInt(3);
     *    list.addInt(4);
     *    list.addInt(5);
     *    list.addInt(6);
     *
     *    // [1,2,3,4,5,6]
     *    c.send(list.stringify());
     * }</pre>
     */
    public default INBTList createList()
    {
        return this.createList(null);
    }

    /**
     * Parse an NBT list data out of given string, if string NBT was
     * invalid then an empty list will be returned.
     *
     * <pre>{@code
     *    var list = mappet.createList("[1, 2, 3, 4, 5, 6]");
     *
     *    // [1,2,3,4,5,6]
     *    c.send(list.stringify());
     * }</pre>
     */
    public INBTList createList(String nbt);

    /**
     * Turn a JS object into an NBT compound.
     *
     * <p><b>Read carefully the description</b> of {@link #createCompoundFromJS(Object)}
     * for information about JS to NBT object conversion limitations!</p>
     *
     * <pre>{@code
     *    var list = mappet.createListFromJS([1, 2, 3, 4, 5, 6]);
     *
     *    // [1,2,3,4,5,6]
     *    c.send(list.stringify());
     * }</pre>
     */
    public INBTList createListFromJS(Object jsObject);

    /**
     * Convert a JavaScript value (object, array, Map, List or NBT) into an NBT compound.
     * Returns null if the value cannot be represented as a compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.fromJS({player: "Steve", coins: 42});
     *
     *     if (tag !== null)
     *     {
     *         c.send("Coins: " + tag.getInt("coins"));
     *     }
     * }
     * }</pre>
     */
    public INBTCompound fromJS(Object object);

    /**
     * Convert a JavaScript array, List or NBT into an NBT list.
     * Returns null if the value cannot be represented as a list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.listFromJS([1, 2, 3]);
     *
     *     if (list !== null)
     *     {
     *         c.send(list.stringify());
     *     }
     * }
     * }</pre>
     */
    public INBTList listFromJS(Object object);

    /**
     * Convert an NBT value into a real JavaScript value (array, object or scalar).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound("{name:\"Steve\",level:5}");
     *     var data = mappet.fromNBT(tag);
     *
     *     c.send(data.name + " is level " + data.level);
     * }
     * }</pre>
     */
    public Object fromNBT(mchorse.mappet.api.scripts.user.nbt.INBT nbt);

    /**
     * Parse a JSON object string into an NBT compound, or return null on error.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompoundFromJson('{"id":"minecraft:diamond","count":3}');
     *
     *     if (tag !== null)
     *     {
     *         c.send(tag.getString("id") + " x" + tag.getInt("count"));
     *     }
     * }
     * }</pre>
     */
    public INBTCompound createCompoundFromJson(String json);

    /**
     * Parse a JSON array string into an NBT list, or return null on error.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createListFromJson("[1, 2, 3]");
     *
     *     if (list !== null)
     *     {
     *         c.send(list.stringify());
     *     }
     * }
     * }</pre>
     */
    public INBTList createListFromJson(String json);

    /**
     * Parse a JSON string into a regular JavaScript value, or return null on error.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var data = mappet.parseJson('{"name":"Alex","level":7}');
     *
     *     if (data !== null)
     *     {
     *         c.send(data.name + ": " + data.level);
     *     }
     * }
     * }</pre>
     */
    public Object parseJson(String json);

    /**
     * Parse an SNBT compound strictly, returning null on syntax error or wrong type.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.parseCompound('{id:"minecraft:diamond",Count:1b}');
     *
     *     if (tag !== null)
     *     {
     *         c.send(tag.stringify());
     *     }
     * }
     * }</pre>
     */
    public INBTCompound parseCompound(String snbt);

    /**
     * Parse an SNBT list strictly, returning null on syntax error or wrong type.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.parseList("[1, 2, 3]");
     *
     *     if (list !== null)
     *     {
     *         c.send(list.stringify());
     *     }
     * }
     * }</pre>
     */
    public INBTList parseList(String snbt);

    /**
     * Check whether the given SNBT string has valid syntax.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var valid = mappet.isValidNbt('{id:"minecraft:stone",Count:1b}');
     *
     *     c.send("Valid NBT: " + valid);
     * }
     * }</pre>
     */
    public boolean isValidNbt(String snbt);

    /**
     * Create an item stack out of string NBT.
     *
     * <pre>{@code
     *    var item = mappet.createItemNBT("{id:\"minecraft:enchanted_book\",Count:1b,tag:{StoredEnchantments:[{lvl:4s,id:4s}]},Damage:0s}");
     *
     *    // It will output "minecraft:enchanted_book"
     *    c.send(item.getItem().getId());
     * }</pre>
     *
     * @return an item stack from the string NBT data, or an empty item stack
     * if the data doesn't have a valid reference to an existing item
     */
    public default IScriptItemStack createItemNBT(String nbt)
    {
        return this.createItem(this.createCompound(nbt));
    }

    /**
     * Create an item stack out of string NBT.
     *
     * <pre>{@code
     *    var tag = mappet.createCompound("{id:\"minecraft:diamond_hoe\",Count:1b}");
     *    var item = mappet.createItemNBT(tag);
     *
     *    // {id:"minecraft:diamond_hoe",Count:1b,Damage:0s}
     *    c.send(item.serialize());
     * }</pre>
     *
     * @return an item stack from the NBT data, or an empty item stack if the
     * data doesn't have a valid reference to an existing item
     */
    public IScriptItemStack createItem(INBTCompound compound);

    /**
     * Create an item stack with item ID.
     *
     * <pre>{@code
     *    var item = mappet.createItem("minecraft:diamond");
     *
     *    // {id:"minecraft:diamond",Count:1b,Damage:0s}
     *    c.send(item.serialize());
     * }</pre>
     *
     * @return an item stack with an item specified by ID, or an empty item
     * stack if the block doesn't exist
     */
    public default IScriptItemStack createItem(String itemId)
    {
        return this.createItem(itemId, 1);
    }

    /**
     * Create an item stack with item ID, count
     *
     * <pre>{@code
     *    var item = mappet.createItem("minecraft:diamond", 64);
     *
     *    // {id:"minecraft:diamond",Count:64b,Damage:0s}
     *    c.send(item.serialize());
     * }</pre>
     *
     * @return an item stack with an item specified by ID, or an empty item
     * stack if the block doesn't exist
     */
    public default IScriptItemStack createItem(String itemId, int count)
    {
        return this.createItem(itemId, count, 0);
    }

    /**
     * Create an item stack with item ID, count and meta
     *
     * <pre>{@code
     *    var damaged_hoe = mappet.createItem("minecraft:diamond_hoe", 64, 5);
     *
     *    // {id:"minecraft:diamond_hoe",Count:64b,Damage:5s}
     *    c.send(damaged_hoe.serialize());
     * }</pre>
     *
     * @return an item stack with an item specified by ID, or an empty item
     * stack if the block doesn't exist
     */
    public IScriptItemStack createItem(String itemId, int count, int meta);

    /**
     * Create an item stack with block ID.
     *
     * <pre>{@code
     *    var stone = mappet.createBlockItem("minecraft:stone");
     *
     *    // {id:"minecraft:stone",Count:1b,Damage:0s}
     *    c.send(stone.serialize());
     * }</pre>
     *
     * @return an item stack with an item specified by ID, or an empty item
     * stack if the block doesn't exist
     */
    public default IScriptItemStack createBlockItem(String blockId)
    {
        return this.createItem(blockId, 1);
    }

    /**
     * Create an item stack with block ID and count.
     *
     * <pre>{@code
     *    var stone = mappet.createBlockItem("minecraft:stone", 64);
     *
     *    // {id:"minecraft:stone",Count:64b,Damage:0s}
     *    c.send(stone.serialize());
     * }</pre>
     *
     * @return an item stack with an item specified by ID, or an empty item
     * stack if the block doesn't exist
     */
    public default IScriptItemStack createBlockItem(String blockId, int count)
    {
        return this.createItem(blockId, count, 0);
    }

    /**
     * Create an item stack with block ID, count and meta.
     *
     * <pre>{@code
     *    var andesite = mappet.createBlockItem("minecraft:stone", 64, 5);
     *
     *    // {id:"minecraft:stone",Count:64b,Damage:5s}
     *    c.send(andesite.serialize());
     * }</pre>
     *
     * @return an item stack with block specified by ID, or an empty item
     * stack if the block doesn't exist
     */
    public IScriptItemStack createBlockItem(String blockId, int count, int meta);

    /**
     * Get MinecraftClient particle type by its name.
     *
     * <p>You can find out all of the particle types by typing in <code>/particle</code>
     * command, and looking up the completion of the first argument (i.e. press tab after
     * typing in <code>/particle</code> and a space).</p>
     *
     * <pre>{@code
     *    var explode = mappet.getParticleType("explode");
     *    var pos = c.getSubject().getPosition();
     *
     *    c.getWorld().spawnParticles(explode, true, pos.x, pos.y + 1, pos.z, 50, 0.5, 0.5, 0.5, 0.1);
     * }</pre>
     */
    public ParticleType getParticleType(String type);

    /**
     * Get MinecraftClient potion effect by its name.
     *
     * <p>You can find out all of the particle types by typing in <code>/effect</code>
     * command, and looking up the completion of the second argument (i.e. press tab after
     * typing in <code>/particle Player</code> and a space).</p>
     *
     * <pre>{@code
     *    var slowness = mappet.getPotion("slowness");
     *
     *    c.getSubject().applyPotion(slowness, 200, 1, false);
     * }</pre>
     */
    public StatusEffect getPotion(String type);

    /**
     * Create a morph out of string NBT.
     *
     * <pre>{@code
     *    var morph = mappet.createMorph("{Name:\"blockbuster.alex\"}");
     *
     *    // Assuming c.getSubject() is a player
     *    c.getSubject().setMorph(morph);
     * }</pre>
     */
    public default AbstractMorph createMorph(String nbt)
    {
        return this.createMorph(this.createCompound(nbt));
    }

    /**
     * Create a morph out of NBT.
     *
     * <pre>{@code
     *    var tag = mappet.createCompound();
     *
     *    tag.putString("Name", "blockbuster.alex");
     *
     *    var morph = mappet.createMorph(tag);
     *
     *    // Assuming c.getSubject() is a player
     *    c.getSubject().setMorph(morph);
     * }</pre>
     */
    public AbstractMorph createMorph(INBTCompound compound);

    /**
     * Create a UI. You can send it to the player by using
     * {@link IScriptPlayer#openUI(IMappetUIBuilder)} method.
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI().background();
     *        var label = ui.label("Hello, world!").background(0x88000000);
     *
     *        label.rxy(0.5, 0.5).wh(80, 20).anchor(0.5).labelAnchor(0.5);
     *
     *        c.getSubject().openUI(ui);
     *    }
     * }</pre>
     */
    public default IMappetUIBuilder createUI()
    {
        return this.createUI("", "");
    }

    /**
     * Create a UI with a script handler. You can send it to the
     * player by using {@link IScriptPlayer#openUI(IMappetUIBuilder)} method.
     *
     *
     *
     * <pre>{@code
     *    function main(c)
     *    {
     *        var ui = mappet.createUI(c, "handler").background();
     *        var label = ui.label("Hello, world!").background(0x88000000);
     *        var button = ui.button("Push me!").id("button");
     *
     *        label.rxy(0.5, 0.5).wh(80, 20).anchor(0.5).labelAnchor(0.5);
     *        label.rx(0.5).ry(0.5, 25).wh(80, 20).anchor(0.5);
     *
     *        c.getSubject().openUI(ui);
     *    }
     *
     *    function handler(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *
     *        if (uiContext.getLast() === "button")
     *        {
     *            // Button was pressed
     *        }
     *    }
     * }</pre>
     *
     * @param event Script event (whose script ID will be used for UI's user input handler).
     * @param function Given script's function that will be used as UI's user input handler.
     */
    public default IMappetUIBuilder createUI(IScriptEvent event, String function)
    {
        return this.createUI(event.getScript(), function);
    }

    /**
     * Create a UI with a script handler. You can send it to the
     * player by using {@link IScriptPlayer#openUI(IMappetUIBuilder)} method.
     *
     * <p>Script and function arguments allow to point to the function in some
     * script, which it will be responsible for handling the user input from
     * scripted UI.</p>
     *
     * <p>In the UI handler, you can access subject's UI context ({@link IMappetUIContext})
     * which has all the necessary methods to handle user's input.</p>
     *
     * <pre>{@code
     *    // ui.js
     *    function main(c)
     *    {
     *        var ui = mappet.createUI("handler", "main").background();
     *        var label = ui.label("Hello, world!").background(0x88000000);
     *        var button = ui.button("Push me!").id("button");
     *
     *        label.rxy(0.5, 0.5).wh(80, 20).anchor(0.5).labelAnchor(0.5);
     *        label.rx(0.5).ry(0.5, 25).wh(80, 20).anchor(0.5);
     *
     *        c.getSubject().openUI(ui);
     *    }
     *
     *    // handler.js
     *    function main(c)
     *    {
     *        var uiContext = c.getSubject().getUIContext();
     *
     *        if (uiContext.getLast() === "button")
     *        {
     *            // Button was pressed
     *        }
     *    }
     * }</pre>
     *
     * @param script The script which will be used as UI's user input handler.
     * @param function Given script's function that will be used as UI's user input handler.
     */
    public IMappetUIBuilder createUI(String script, String function);

    /**
     * Get a global arbitrary object.
     *
     * <pre>{@code
     *    var number = mappet.get("number");
     *
     *    if (number === null || number === undefined)
     *    {
     *        number = 42;
     *        mappet.set("number", number);
     *    }
     * }</pre>
     */
    public Object get(String key);

    /**
     * Set a global arbitrary object during server's existence (other scripts
     * can access this data too).
     *
     * <pre>{@code
     *    var number = mappet.get("number");
     *
     *    if (number === null || number === undefined)
     *    {
     *        number = 42;
     *        mappet.set("number", number);
     *    }
     * }</pre>
     */
    public void set(String key, Object object);

    /**
     * Dump the simple representation of given non-JS object into the string (to see
     * what fields and methods are available for use).
     *
     * <pre>{@code
     *    var morph = mappet.createMorph("{Name:\"blockbuster.alex\"}");
     *
     *    c.send(mappet.dump(morph));
     * }</pre>
     */
    public default String dump(Object object)
    {
        return this.dump(object, true);
    }

    /**
     * Dump given non-JS object into the string (to see what fields and methods are
     * available for use).
     *
     * <pre>{@code
     *    var morph = mappet.createMorph("{Name:\"blockbuster.alex\"}");
     *
     *    c.send(mappet.dump(morph, true));
     * }</pre>
     *
     * @param simple Whether you want to see simple or full information about
     * the object.
     */
    public String dump(Object object, boolean simple);

    /**
     * Generate a random number between 0 and the given max value (but not
     * including the maximum value).
     *
     * <pre>{@code
     *    var randomNumber = mappet.random(10);
     *
     *    c.send(randomNumber);
     * }</pre>
     *
     * @param max Maximum value.
     */
    public double random(double max);

    /**
     * Generate a random number between the given min value and the given max value
     * (but not including the maximum value).
     *
     * <pre>{@code
     *    var randomNumber = mappet.random(5, 10);
     *
     *    c.send(randomNumber);
     * }</pre>
     *
     * @param min Minimum value.
     * @param max Maximum value.
     */
    public double random(double min, double max);

    /**
     * Generate a random number between the given min value and the given max value
     * (but not including the maximum value) with given seed.
     *
     * <pre>{@code
     *    var randomNumber = mappet.random(5, 10, 4141241);
     *
     *    c.send(randomNumber);
     * }</pre>
     *
     * @param min Minimum value.
     * @param max Maximum value.
     */
    public double random(double min, double max, long seed);

    /**
     * Return MinecraftClient's formatting code.
     *
     * <p>Following colors are supported: black, dark_blue, dark_green, dark_aqua,
     * dark_red, dark_purple, gold, gray, dark_gray, blue, green, aqua, red,
     * light_purple, yellow, white</p>
     *
     * <p>Following styles are supported: obfuscated, bold, strikethrough, underline,
     * italic, reset.</p>
     *
     * <pre>{@code
     *    var style = mappet.style("dark_blue", "bold", "underline");
     *
     *    c.send(style + "This text is in blue!");
     * }</pre>
     *
     * @param codes An enumeration of formatting codes.
     */
    public String style(String... codes);

    /**
     * Return a mappet logger instance.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.info("Player {} used the script", c.getSubject().getName());
     * }
     * }</pre>
     */
    public IMappetLogger getLogger();

    /**
     * Return common math helpers.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var math = mappet.getMath();
     *     var value = math.clamp(1.5, 0, 1);
     *
     *     c.send("Clamped value: " + math.round(value, 2));
     * }
     * }</pre>
     */
    public IScriptMath getMath();

    /**
     * Return the trigger factory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getTriggerFactory();
     *     var trigger = factory.createTrigger();
     *     var command = factory.createCommandTriggerBlock();
     *
     *     command.setString("say Hello from trigger!");
     *     trigger.add(command);
     *     trigger.trigger(c.getSubject());
     * }
     * }</pre>
     */
    public mchorse.mappet.api.scripts.user.triggers.IScriptTriggerFactory getTriggerFactory();

    /**
     * Return the condition factory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var checker = mappet.getConditionFactory().createChecker();
     *
     *     checker.setMode("expression");
     *     checker.setExpression("1 + 1 == 2");
     *
     *     c.send("Check result: " + checker.check(c));
     * }
     * }</pre>
     */
    public mchorse.mappet.api.scripts.user.conditions.IScriptConditionFactory getConditionFactory();

    /**
     * Compile a Mappet expression for evaluation from scripts.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var expression = mappet.createExpression("2 * 3 + 4");
     *
     *     c.send("Expression result: " + expression.asNumber());
     * }
     * }</pre>
     */
    public mchorse.mappet.api.scripts.user.expressions.IScriptExpression createExpression(String expression);

    /**
     * Wrap a Minecraft world into a script world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var minecraftWorld = c.getWorld().getMinecraftWorld();
     *     var world = mappet.getMappetWorld(minecraftWorld);
     *
     *     c.send("World time: " + world.getTime());
     * }
     * }</pre>
     */
    public IScriptWorld getMappetWorld(net.minecraft.world.World world);

    /**
     * Wrap a Minecraft server into a script server.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var minecraftServer = c.getServer().getMinecraftServer();
     *     var server = mappet.getMappetServer(minecraftServer);
     *
     *     c.send("Online players: " + server.getPlayerCount());
     * }
     * }</pre>
     */
    public IScriptServer getMappetServer(net.minecraft.server.MinecraftServer server);

    /**
     * Wrap a block entity into a script tile entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(100, 64, 100);
     *
     *     if (tile !== null)
     *     {
     *         var wrapped = mappet.getMappetTileEntity(tile.getMinecraftBlockEntity());
     *
     *         c.send("Tile entity ID: " + wrapped.getId());
     *     }
     * }
     * }</pre>
     */
    public mchorse.mappet.api.scripts.user.blocks.IScriptTileEntity getMappetTileEntity(net.minecraft.block.entity.BlockEntity tileEntity);

    /**
     * Wrap a Minecraft inventory into a script inventory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var minecraftInventory = c.getPlayer().getInventory().getMinecraftInventory();
     *     var inventory = mappet.getMappetInventory(minecraftInventory);
     *
     *     c.send("Inventory size: " + inventory.size());
     * }
     * }</pre>
     */
    public mchorse.mappet.api.scripts.user.items.IScriptInventory getMappetInventory(net.minecraft.inventory.Inventory inventory);

    /**
     * Return the current world save directory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var worldDir = mappet.getWorldDir();
     *     var file = worldDir.resolve("mappet/notes.txt");
     *
     *     if (file.exists())
     *     {
     *         c.send(file.read());
     *     }
     * }
     * }</pre>
     */
    public IScriptFile getWorldDir();

    /**
     * Return the Minecraft game directory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var gameDir = mappet.getMinecraftDir();
     *     var config = gameDir.resolve("config/mappet");
     *
     *     c.send("Mappet config exists: " + config.exists());
     * }
     * }</pre>
     */
    public IScriptFile getMinecraftDir();

    /**
     * Create a file path from the given string. The path is resolved relative to
     * the game directory; absolute paths and paths escaping the game directory
     * are rejected with {@link IllegalArgumentException}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var path = mappet.createPath("config/mappet/notes.txt");
     *
     *     path.write("Hello from script!");
     *     c.send("Saved to " + path.getFullName());
     * }
     * }</pre>
     */
    public IScriptFile createPath(String path);

    /**
     * Return the simple class name of the given value.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Class: " + mappet.getClassName(c.getWorld()));
     * }
     * }</pre>
     */
    public String getClassName(Object value);

    /**
     * Create a random unique identifier.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var id = mappet.createUniqueId();
     *
     *     c.send("Generated ID: " + id);
     * }
     * }</pre>
     */
    public String createUniqueId();

    /**
     * Get client option constants.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var constants = mappet.getConstants();
     *
     *     c.send("Main hand: " + constants.MAIN + ", FOV option: " + constants.FOV);
     * }
     * }</pre>
     */
    public Constants getConstants();

    /**
     * Get all Minecraft HUD element names.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var hud in mappet.getAllMinecraftHUDs())
     *     {
     *         c.send("HUD: " + hud);
     *     }
     * }
     * }</pre>
     */
    public java.util.Set<String> getAllMinecraftHUDs();

    /**
     * Return a mappet entity/player/npc by given minecraft entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var s = c.getSubject();
     *     var minecraftPlayer = s.minecraftPlayer;
     *     var mappetPlayer = mappet.getMappetEntity(minecraftPlayer);
     *     c.send(mappetPlayer.name);
     * }
     * }</pre>
     */
    public IScriptEntity getMappetEntity(Entity minecraftEntity);

    /* Vector math */

    /**
     * Create a ScriptVector with the given coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var offset = mappet.vector(0, 1, 0);
     *     var above = pos.add(offset);
     *
     *     c.send("Above: " + above.x + ", " + above.y + ", " + above.z);
     * }
     * }</pre>
     */
    public default ScriptVector vector(double x, double y, double z)
    {
        return new ScriptVector(x, y, z);
    }

    /**
     * Create an empty (0, 0) 2D vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var v = mappet.vector2();
     *
     *     v.x = 3;
     *     v.y = 4;
     *     c.send("Length: " + v.length());
     * }
     * }</pre>
     */
    public default Vector2d vector2()
    {
        return new Vector2d();
    }

    /**
     * Create a 2D vector.
     *
     * <pre>{@code
     *    var a = mappet.vector2(1, 0);
     *    var b = mappet.vector2(-1, 1);
     *
     *    a.normalize();
     *    b.normalize();
     *
     *    c.send("Dot product of a and b is: " + a.dot(b));
     * }</pre>
     */
    public default Vector2d vector2(double x, double y)
    {
        return new Vector2d(x, y);
    }

    /**
     * Copy a 2D vector.
     *
     * <pre>{@code
     *    var a = mappet.vector2(25, 17);
     *    var b = mappet.vector2(a);
     *
     *    b.x += 40;
     *    b.y -= 5;
     *
     *    var d = mappet.vector2(b);
     *
     *    d.sub(a);
     *
     *    c.send("Distance between a and b is: " + d.length());
     * }</pre>
     */
    public default Vector2d vector2(Vector2d v)
    {
        return new Vector2d(v);
    }

    /**
     * Create an empty (0, 0, 0) 3D vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var v = mappet.vector3();
     *
     *     v.set(1, 2, 3);
     *     c.send("Length: " + v.length());
     * }
     * }</pre>
     */
    public default Vector3d vector3()
    {
        return new Vector3d();
    }

    /**
     * Create a 3D vector.
     *
     * <pre>{@code
     *    var look = c.getSubject().getLook();
     *    var a = mappet.vector3(look.x, look.y, look.z);
     *    var b = mappet.vector3(0, 0, 1);
     *
     *    a.normalize();
     *    b.normalize();
     *
     *    c.send("Dot product of entity's look vector and positive Z is: " + a.dot(b));
     * }</pre>
     */
    public default Vector3d vector3(double x, double y, double z)
    {
        return new Vector3d(x, y, z);
    }

    /**
     * Copy a 3D vector.
     *
     * <pre>{@code
     *    var pos = c.getSubject().getPosition();
     *    var a = mappet.vector3(pos.x, pos.y, pos.z);
     *    var b = mappet.vector3(10, 4, 50);
     *
     *    var d = mappet.vector3(b);
     *
     *    d.sub(a);
     *
     *    c.send("Distance between you and point (10, 4, 50) is: " + d.length());
     * }</pre>
     */
    public default Vector3d vector3(Vector3d v)
    {
        return new Vector3d(v);
    }

    /**
     * Create an empty (0, 0, 0, 0) 4D vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var v = mappet.vector4();
     *
     *     v.set(1, 2, 3, 1);
     *     c.send("W: " + v.w);
     * }
     * }</pre>
     */
    public default Vector4d vector4()
    {
        return new Vector4d();
    }

    /**
     * Create a 4D vector with the given coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var point = mappet.vector4(10, 64, -5, 1);
     *
     *     c.send("Point: " + point.x + ", " + point.y + ", " + point.z);
     * }
     * }</pre>
     */
    public default Vector4d vector4(double x, double y, double z, double w)
    {
        return new Vector4d(x, y, z, w);
    }

    /**
     * Copy a 4D vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var original = mappet.vector4(1, 2, 3, 1);
     *     var copy = mappet.vector4(original);
     *
     *     copy.x += 10;
     *     c.send("Original x: " + original.x + ", copy x: " + copy.x);
     * }
     * }</pre>
     */
    public default Vector4d vector4(Vector4d v)
    {
        return new Vector4d(v);
    }

    /**
     * Create an identity 3x3 matrix.
     *
     * <pre>{@code
     *    var v = mappet.vector3(0, 0, 1);
     *    var rotation = mappet.matrix3();
     *
     *    rotation.rotY(Math.PI / 2);
     *    rotation.transform(v);
     *
     *    c.send("Final point is: " + v);
     * }</pre>
     */
    public default Matrix3d matrix3()
    {
        Matrix3d m = new Matrix3d();

        m.setIdentity();

        return m;
    }

    /**
     * Copy a 3x3 matrix.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var rotation = mappet.matrix3();
     *     rotation.rotY(Math.PI / 2);
     *
     *     var copy = mappet.matrix3(rotation);
     *     var v = mappet.vector3(1, 0, 0);
     *
     *     copy.transform(v);
     *     c.send("Rotated: " + v.x + ", " + v.y + ", " + v.z);
     * }
     * }</pre>
     */
    public default Matrix3d matrix3(Matrix3d m)
    {
        return new Matrix3d(m);
    }

    /**
     * Create an identity 4x4 matrix.
     *
     * <pre>{@code
     *    var v = mappet.vector4(0, 0, 1, 1);
     *    var rotation = mappet.matrix4();
     *
     *    rotation.rotY(Math.PI / 2);
     *
     *    var translation = mappet.matrix4();
     *
     *    translation.setTranslation(mappet.vector3(0, 4, 0));
     *    rotation.mul(translation);
     *    rotation.transform(v);
     *
     *    c.send("Final point is: " + v.x + ", " + v.y + ", " + v.z);
     * }</pre>
     */
    public default Matrix4d matrix4()
    {
        Matrix4d m = new Matrix4d();

        m.setIdentity();

        return m;
    }

    /**
     * Copy a 4x4 matrix.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var matrix = mappet.matrix4();
     *     matrix.setTranslation(mappet.vector3(10, 0, 0));
     *
     *     var copy = mappet.matrix4(matrix);
     *     var v = mappet.vector4(0, 0, 0, 1);
     *
     *     copy.transform(v);
     *     c.send("Translated: " + v.x + ", " + v.y + ", " + v.z);
     * }
     * }</pre>
     */
    public default Matrix4d matrix4(Matrix4d m)
    {
        return new Matrix4d(m);
    }

    /**
     * Create a bounding box.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *     var subjectPosition = subject.getPosition();
     *     var box = mappet.box(-10, 4, -10, 10, 6, 10);
     *     if (box.contains(subjectPosition)){
     *         c.send("the player in in the box")
     *     }
     * }
     * }</pre>
     */
    public default ScriptBox box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ)
    {
        return new ScriptBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /**
     * Determines whether a point is located inside a bounding volume specified by two corners.
     * This method works with different vector types (2D, 3D, and 4D).
     *
     * <pre>{@code
     *   var pos = c.getSubject().getPosition();
     *   var point = mappet.vector3(pos.x, pos.y, pos.z);
     *   var bound1 = mappet.vector3(0, 0, 0);
     *   var bound2 = mappet.vector3(10, 10, 10);
     *   var isInside = mappet.isPointInBounds(point, bound1, bound2);
     *   c.send("Is the point inside the bounding volume? " + isInside);
     * }</pre>
     *
     * @param point The position of the point to check.
     * @param bound1 The position of one corner of the bounding volume.
     * @param bound2 The position of the opposite corner of the bounding volume.
     * @return true if the point is inside the bounding volume, false otherwise.
     * @throws IllegalArgumentException if the input vectors have different dimensions.
     */
    public boolean isPointInBounds(Object point, Object bound1, Object bound2);

    /**
     * Check whether a point is inside the given box.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getSubject().getPosition();
     *     var arena = mappet.box(-50, 60, -50, 50, 100, 50);
     *
     *     if (mappet.isPointInBounds(pos, arena))
     *     {
     *         c.send("You are inside the arena!");
     *     }
     * }
     * }</pre>
     */
    public boolean isPointInBounds(ScriptVector point, ScriptBox box);

    /**
     * Create a normalized direction vector from pitch and yaw in degrees.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *     var look = mappet.vectorFromRotation(subject.getPitch(), subject.getYaw());
     *
     *     c.send("Look direction: " + look.x + ", " + look.y + ", " + look.z);
     * }
     * }</pre>
     */
    public ScriptVector vectorFromRotation(double pitch, double yaw);

    /**
     * Get IDs of all saved schematics.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var name in mappet.getSchematicIds())
     *     {
     *         c.send("Schematic: " + name);
     *     }
     * }
     * }</pre>
     */
    public java.util.List<String> getSchematicIds();

    /**
     * Check whether a schematic with given name exists.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (mappet.schematicExists("arena"))
     *     {
     *         c.getWorld().createSchematic().loadFromFile("arena").place(0, 64, 0);
     *     }
     * }
     * }</pre>
     */
    public boolean schematicExists(String name);

    /**
     * Delete a schematic by name and return whether it was removed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (mappet.deleteSchematic("old_arena"))
     *     {
     *         c.send("Schematic deleted");
     *     }
     * }
     * }</pre>
     */
    public boolean deleteSchematic(String name);

    /**
     * Get the world's server scripts directory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var scripts = mappet.getScriptsDir();
     *     var file = scripts.resolve("example.js");
     *
     *     if (file.exists())
     *     {
     *         c.send(file.read());
     *     }
     * }
     * }</pre>
     */
    public mchorse.mappet.api.scripts.user.util.IScriptFile getScriptsDir();

    /**
     * Get the Mappet configuration directory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var config = mappet.getConfigDir();
     *     var recipes = config.resolve("recipes");
     *
     *     c.send("Recipe files: " + recipes.list().size());
     * }
     * }</pre>
     */
    public mchorse.mappet.api.scripts.user.util.IScriptFile getConfigDir();

    /**
     * Get the world's schematics directory.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var dir = mappet.getSchematicsDir();
     *     var file = dir.resolve("arena.schematic");
     *
     *     c.send("Arena schematic exists: " + file.exists());
     * }
     * }</pre>
     */
    public mchorse.mappet.api.scripts.user.util.IScriptFile getSchematicsDir();

    /**
     * Converts an object to an INBTCompound representation.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var morph = mappet.createMorph("{Name:\"blockbuster.alex\"}");
     *     var tag = mappet.toNBT(morph);
     *
     *     if (tag !== null)
     *     {
     *         c.send(tag.stringify());
     *     }
     * }
     * }</pre>
     *
     * @param object The object to convert to an INBTCompound.
     * @return The INBTCompound representation of the object or null if the object is not of the expected types.
     */
    public INBTCompound toNBT(Object object);

    /**
     * Formates strings (placeholders).
     *
     * <pre>{@code
     * // Example:
     * var name = "Steve";
     * var age = 18;
     * var message = mappet.format("Hello %s, you are %d years old!", name, age);
     * c.send(message);
     *
     * // You can also use the positional arguments:
     * var s = c.getSubject();
     * var pos = s.getPosition();
     * var message = mappet.format("Hello %1$s, you are in x:%2$.2f, y:%3$.2f, z:%4$.2f!", s.getName(), pos.x, pos.y, pos.z);
     * s.send(message);
     * }</pre>
     *
     * @param format string to format
     * @param args arguments to replace
     * @return formatted string
     */
    String format(String format, Object... args);

    /* Custom content */

    /**
     * Definition ids of all custom blocks from {@code config/mappet/blocks}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var id in mappet.getCustomBlockIds())
     *     {
     *         c.send("Custom block: " + id);
     *     }
     * }
     * }</pre>
     */
    List<String> getCustomBlockIds();

    /**
     * Definition ids of all custom items from {@code config/mappet/items}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var id in mappet.getCustomItemIds())
     *     {
     *         c.send("Custom item: " + id);
     *     }
     * }
     * }</pre>
     */
    List<String> getCustomItemIds();

    /**
     * Looks up a custom block by definition id (or registry slug), or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getCustomBlock("demo_lamp");
     *
     *     if (block !== null)
     *     {
     *         c.send(block.getName() + " (" + block.getBlockId() + ")");
     *     }
     * }
     * }</pre>
     */
    IScriptCustomBlock getCustomBlock(String id);

    /**
     * Looks up a custom item by definition id (or registry slug), or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.getCustomItem("demo_sword");
     *
     *     if (item !== null)
     *     {
     *         c.send("Custom item: " + item.getName());
     *     }
     * }
     * }</pre>
     */
    IScriptCustomItem getCustomItem(String id);

    /**
     * Creates one stack of a custom item definition. Returns an empty item
     * stack when the definition doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createCustomItem("demo_sword");
     *
     *     if (!stack.isEmpty())
     *     {
     *         c.getSubject().setMainItem(stack);
     *     }
     * }
     * }</pre>
     */
    IScriptItemStack createCustomItem(String id);

    /**
     * Creates a stack of a custom item definition with the given count.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = mappet.createCustomItem("demo_arrow", 16);
     *
     *     if (!stack.isEmpty())
     *     {
     *         c.getSubject().giveItem(stack);
     *     }
     * }
     * }</pre>
     */
    IScriptItemStack createCustomItem(String id, int count);

    /**
     * Creates the default block state of a custom block definition.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = mappet.createCustomBlockState("demo_lamp");
     *
     *     c.getWorld().setBlock(state, 10, 64, 10);
     * }
     * }</pre>
     */
    IScriptBlockState createCustomBlockState(String id);

    /**
     * Creates a custom block state with properties applied.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var state = mappet.createCustomBlockState("demo_lamp", {lit: true, color: "green"});
     *
     *     c.getWorld().setBlock(state, 10, 64, 10);
     * }
     * }</pre>
     */
    IScriptBlockState createCustomBlockState(String id, Map<String, Object> states);

    /**
     * Reloads custom blocks, items and recipes from disk and synchronizes clients.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     mappet.reloadCustomContent();
     *     c.send("Custom blocks, items and recipes reloaded");
     * }
     * }</pre>
     */
    void reloadCustomContent();

    /**
     * Reloads custom block definitions from disk, activates any new custom
     * blocks and synchronizes them with clients.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     mappet.reloadCustomBlocks();
     *     c.send("Custom blocks reloaded");
     * }
     * }</pre>
     */
    void reloadCustomBlocks();

    /**
     * Reloads custom item definitions from disk, activates any new custom items
     * and refreshes existing custom item stacks.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     mappet.reloadCustomItems();
     *     c.send("Custom items reloaded");
     * }
     * }</pre>
     */
    void reloadCustomItems();

    /**
     * Fires a trigger of a custom block at the given position.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getBlockPos();
     *
     *     if (pos !== null)
     *     {
     *         mappet.triggerCustomBlock(c.getWorld(), pos.x, pos.y, pos.z, "interact", c);
     *     }
     * }
     * }</pre>
     *
     * @return whether the block at the given position has a matching non-empty trigger.
     */
    boolean triggerCustomBlock(IScriptWorld world, int x, int y, int z, String type, IScriptEvent event);

    /* Custom item stack helpers */

    /**
     * Definition id of the custom item behind the stack, or null.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *     var id = mappet.getCustomItemId(stack);
     *
     *     if (id !== null)
     *     {
     *         c.send("Holding custom item: " + id);
     *     }
     * }
     * }</pre>
     */
    String getCustomItemId(IScriptItemStack stack);

    /**
     * Current values of all state properties of a custom item stack.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *     var states = mappet.getItemStates(stack);
     *
     *     for each (var key in states.keySet())
     *     {
     *         c.send(key + " = " + states.get(key));
     *     }
     * }
     * }</pre>
     */
    Map<String, String> getItemStates(IScriptItemStack stack);

    /**
     * Whether the custom item behind the stack declares the given state property.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     if (mappet.hasItemState(stack, "energy"))
     *     {
     *         c.send("Energy: " + stack.getItemState("energy"));
     *     }
     * }
     * }</pre>
     */
    boolean hasItemState(IScriptItemStack stack, String property);

    /**
     * Removes an explicit state value so the property falls back to its default.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stack = c.getSubject().getMainItem();
     *
     *     mappet.resetItemState(stack, "energy");
     *     c.send("Energy state reset to default");
     * }
     * }</pre>
     */
    void resetItemState(IScriptItemStack stack, String property);

    /* Recipes */

    /**
     * Get IDs of all custom recipes from {@code config/mappet/recipes}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var id in mappet.getRecipeIds())
     *     {
     *         c.send("Recipe: " + id);
     *     }
     * }
     * }</pre>
     */
    List<String> getRecipeIds();

    /**
     * Get a custom recipe by its definition ID, or null when it doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.getRecipe("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         c.send("Result: " + recipe.getResult());
     *     }
     * }
     * }</pre>
     */
    IScriptRecipe getRecipe(String id);

    /**
     * Create a new unsaved custom recipe with the given ID, or null when the ID
     * is empty or already exists. Call {@link IScriptRecipe#save()} to persist it.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipe = mappet.createRecipe("ruby_pickaxe");
     *
     *     if (recipe !== null)
     *     {
     *         recipe.setType("crafting");
     *         recipe.setResult("minecraft:diamond_pickaxe");
     *         recipe.setIngredient(0, "minecraft:diamond");
     *         recipe.save();
     *     }
     * }
     * }</pre>
     */
    IScriptRecipe createRecipe(String id);

    /**
     * Remove a custom recipe by its ID and synchronize the recipe list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (mappet.removeRecipe("ruby_pickaxe"))
     *     {
     *         c.send("Recipe removed");
     *     }
     * }
     * }</pre>
     *
     * @return whether the recipe existed and was removed.
     */
    boolean removeRecipe(String id);

    /**
     * Get the custom recipe manager for listing, creating and removing recipes.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var recipes = mappet.getRecipes();
     *
     *     c.send("Recipes: " + recipes.getIds());
     * }
     * }</pre>
     */
    IScriptRecipeManager getRecipes();

    /* Custom commands */

    /**
     * Get all configured custom server commands.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var command in mappet.getCustomCommands())
     *     {
     *         c.send(command.getName() + ": " + command.getUsage());
     *     }
     * }
     * }</pre>
     */
    List<IScriptCustomCommand> getCustomCommands();

    /**
     * Find a custom command by its main label or alias, or null when missing.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.getCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         c.send("Usage: " + command.getUsage());
     *     }
     * }
     * }</pre>
     */
    IScriptCustomCommand getCustomCommand(String label);

    /**
     * Create a new custom command with the given main name, or null when it
     * already exists. Call {@link #applyCustomCommands()} after making changes
     * to persist them and rebuild the command tree.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("heal");
     *
     *     if (command !== null)
     *     {
     *         command.addArgument("target", "player").setOptional(true);
     *         command.setPermissionLevel(2);
     *         mappet.applyCustomCommands();
     *     }
     * }
     * }</pre>
     */
    IScriptCustomCommand createCustomCommand(String name);

    /**
     * Remove a custom command by its main name or alias.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (mappet.removeCustomCommand("heal"))
     *     {
     *         mappet.applyCustomCommands();
     *         c.send("Command removed");
     *     }
     * }
     * }</pre>
     *
     * @return whether the command existed and was removed.
     */
    boolean removeCustomCommand(String name);

    /**
     * Persists custom command changes, rebuilds the server command tree and
     * synchronizes the updated command list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var command = mappet.createCustomCommand("spawnvote");
     *
     *     if (command !== null)
     *     {
     *         command.setPermissionLevel(0);
     *         command.setCooldown(600);
     *         mappet.applyCustomCommands();
     *     }
     * }
     * }</pre>
     */
    void applyCustomCommands();

    /**
     * Get the custom command manager.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var commands = mappet.getCommands();
     *
     *     c.send("Argument types: " + commands.getArgumentTypes());
     * }
     * }</pre>
     */
    IScriptCommandManager getCommands();

    /* Permissions */

    /**
     * Get operator and permission helpers, including console command execution.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var permissions = mappet.getPermissions();
     *     var player = c.getPlayer();
     *
     *     if (player !== null && permissions.hasPermissionLevel(player, 2))
     *     {
     *         permissions.executeCommand("say Hello from console!");
     *     }
     * }
     * }</pre>
     */
    IScriptPermissions getPermissions();

    /* Factions */

    /**
     * Get IDs of all saved faction definitions.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var id in mappet.getFactionIds())
     *     {
     *         c.send("Faction: " + id);
     *     }
     * }
     * }</pre>
     */
    List<String> getFactionIds();

    /**
     * Get a faction definition by its ID, or null when it doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var faction = mappet.getFaction("guards");
     *
     *     if (faction !== null)
     *     {
     *         c.send(faction.getTitle() + " default score: " + faction.getDefaultScore());
     *     }
     * }
     * }</pre>
     */
    IScriptFaction getFaction(String id);

    /**
     * Get the faction manager for membership, scores and attitudes.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factions = mappet.getFactions();
     *     var target = c.getPlayer();
     *
     *     if (target !== null)
     *     {
     *         factions.addScore(target, "guards", 10);
     *         c.send("Guards score: " + factions.getScore(target, "guards"));
     *     }
     * }
     * }</pre>
     */
    IScriptFactions getFactions();

    /* Regions */

    /**
     * Get the region block entity at the given position in the given world, or
     * null when there is no region there.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var region = mappet.getRegion(c.getWorld(), 100, 64, -50);
     *
     *     if (region !== null)
     *     {
     *         c.send("Region name: " + region.getName());
     *     }
     * }
     * }</pre>
     */
    IScriptRegionTileEntity getRegion(IScriptWorld world, int x, int y, int z);

    /**
     * Get all region block entities in the given world.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var regions = mappet.getRegions(c.getWorld());
     *
     *     for each (var region in regions)
     *     {
     *         c.send("Region: " + region.getName() + " at " + region.getPosition());
     *     }
     * }
     * }</pre>
     */
    List<IScriptRegionTileEntity> getRegions(IScriptWorld world);

    /**
     * Get all region block entities in the given world with the given name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var spawnRegions = mappet.getRegions(c.getWorld(), "spawn");
     *
     *     c.send("Found " + spawnRegions.size() + " spawn region(s)");
     * }
     * }</pre>
     */
    List<IScriptRegionTileEntity> getRegions(IScriptWorld world, String regionName);

    /**
     * Wrap the given block entity as a region block entity, or null when it
     * isn't a region block entity.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(100, 64, -50);
     *
     *     if (tile !== null)
     *     {
     *         var region = mappet.getRegion(tile);
     *
     *         if (region !== null)
     *         {
     *             c.send("Region name: " + region.getName());
     *         }
     *     }
     * }
     * }</pre>
     */
    IScriptRegionTileEntity getRegion(IScriptTileEntity tile);

    /* NPC templates */

    /**
     * Get IDs of all saved NPC templates, sorted alphabetically.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var id in mappet.getNpcIds())
     *     {
     *         c.send("NPC template: " + id);
     *     }
     * }
     * }</pre>
     */
    List<String> getNpcIds();

    /**
     * Check whether an NPC template with the given ID exists.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (mappet.hasNpc("merchant"))
     *     {
     *         c.send("Merchant template exists");
     *     }
     * }
     * }</pre>
     */
    boolean hasNpc(String id);

    /**
     * Load an NPC template by its ID, or null when it doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.getNpc("merchant");
     *
     *     if (npc !== null)
     *     {
     *         c.send("States: " + npc.getStateIds());
     *     }
     * }
     * }</pre>
     */
    IScriptNpcTemplate getNpc(String id);

    /**
     * Create and save a new NPC template with a default state, or null when the
     * ID is invalid or already exists.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var npc = mappet.createNpc("quest_giver");
     *
     *     if (npc !== null)
     *     {
     *         var state = npc.createState("happy");
     *
     *         state.setStateName("Happy quest giver");
     *         npc.save();
     *     }
     * }
     * }</pre>
     */
    IScriptNpcTemplate createNpc(String id);

    /* Quests */

    /**
     * Get the quest manager for starting quests and tracking objectives.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var quests = mappet.getQuests();
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         quests.start(player, "intro");
     *         c.send("Quest state: " + quests.getState(player, "intro"));
     *     }
     * }
     * }</pre>
     */
    IScriptQuestManager getQuests();

    /**
     * Get a quest helper bound to the given target entity and quest ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null)
     *     {
     *         var quest = mappet.getQuest(player, "intro");
     *
     *         quest.start();
     *         quest.addProgress("wood", 1);
     *         c.send("Wood collected: " + quest.getProgress("wood"));
     *     }
     * }
     * }</pre>
     */
    IScriptQuest getQuest(IScriptEntity target, String questId);

    /* Data save slots */

    /**
     * Get the data save slot manager.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var slots = mappet.getDataSlots();
     *
     *     c.send("Data slots: " + slots.getIds());
     * }
     * }</pre>
     */
    IScriptDataSlots getDataSlots();

    /**
     * Save the given player's states and inventory into a data slot.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && mappet.saveDataSlot("checkpoint_1", player))
     *     {
     *         c.send("Game saved!");
     *     }
     * }
     * }</pre>
     *
     * @return whether the slot was saved.
     */
    boolean saveDataSlot(String id, IScriptPlayer player);

    /**
     * Load a data save slot into the given player, including global states.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && mappet.loadDataSlot("checkpoint_1", player))
     *     {
     *         c.send("Game loaded!");
     *     }
     * }
     * }</pre>
     *
     * @return whether the slot existed and was loaded.
     */
    default boolean loadDataSlot(String id, IScriptPlayer player)
    {
        return this.loadDataSlot(id, player, true);
    }

    /**
     * Load a data save slot into the given player. When {@code global} is true,
     * global server states from the slot are restored as well.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var player = c.getPlayer();
     *
     *     if (player !== null && mappet.loadDataSlot("checkpoint_1", player, false))
     *     {
     *         c.send("Player data loaded without changing global states");
     *     }
     * }
     * }</pre>
     *
     * @param global whether to restore global server states from the slot.
     * @return whether the slot existed and was loaded.
     */
    boolean loadDataSlot(String id, IScriptPlayer player, boolean global);

    /**
     * Check whether a data save slot with the given ID exists.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (mappet.hasDataSlot("checkpoint_1"))
     *     {
     *         c.send("Checkpoint exists");
     *     }
     * }
     * }</pre>
     */
    boolean hasDataSlot(String id);

    /**
     * Get IDs of all existing data save slots.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var id in mappet.getDataSlotIds())
     *     {
     *         c.send("Save slot: " + id);
     *     }
     * }
     * }</pre>
     */
    List<String> getDataSlotIds();

    /**
     * Delete a data save slot by its ID.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     if (mappet.deleteDataSlot("checkpoint_1"))
     *     {
     *         c.send("Save slot deleted");
     *     }
     * }
     * }</pre>
     *
     * @return whether the slot existed and was deleted.
     */
    boolean deleteDataSlot(String id);
}
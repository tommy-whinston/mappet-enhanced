package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.code.Constants;
import mchorse.mappet.api.scripts.user.data.ScriptBox;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.items.IScriptItemStack;
import mchorse.mappet.api.scripts.user.logs.IMappetLogger;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.scripts.user.nbt.INBTList;
import mchorse.mappet.api.scripts.user.util.IScriptFile;
import mchorse.mappet.api.scripts.user.util.IScriptMath;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.particle.ParticleType;

import javax.vecmath.Matrix3d;
import javax.vecmath.Matrix4d;
import javax.vecmath.Vector2d;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector4d;
import java.util.List;
import java.util.Set;

/**
 * Client-side view of the {@code mappet} global.
 *
 * <p>Available as the {@code mappet} variable in client scripts. It creates
 * NBT data, item stacks, morphs, UI builders, vectors, boxes and other helper
 * objects, and provides logging, file, key and HUD utility methods.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var player = c.getPlayer();
 *
 *     if (player === null)
 *     {
 *         return;
 *     }
 *
 *     var pos = player.getPosition();
 *     var tag = mappet.createCompound('{owner:"' + player.getName() + '",level:7}');
 *     var item = mappet.createItem("minecraft:bread", 8);
 *     var above = mappet.vector(pos.x, pos.y + 2, pos.z);
 *
 *     mappet.set("last_pos", above);
 *     c.send(mappet.style("gold", "bold") + "Level " + tag.getInt("level")
 *         + " at " + above.x + ", " + above.y + ", " + above.z);
 *     c.send("Prepared " + item.getDisplayName() + " x" + item.getCount());
 * }
 * }</pre>
 */
public interface IScriptFactory
{
    /**
     * Create an empty NBT compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("name", c.getPlayer().getName());
     *     tag.setInt("level", 5);
     *     c.send(tag.stringify());
     * }
     * }</pre>
     *
     * @return empty NBT compound
     */
    INBTCompound createCompound();

    /**
     * Parse an NBT compound from the given SNBT string. Returns an empty
     * compound when the string is invalid.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound('{name:"Alex",level:7}');
     *
     *     c.send(tag.getString("name") + " is level " + tag.getInt("level"));
     * }
     * }</pre>
     *
     * @param nbt SNBT compound string
     * @return parsed NBT compound, or an empty compound on parse error
     */
    INBTCompound createCompound(String nbt);

    /**
     * Convert a plain JavaScript object into an NBT compound. Returns null
     * when the value cannot be converted into a compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompoundFromJS({name: "Alex", level: 7});
     *
     *     if (tag !== null)
     *     {
     *         c.send(tag.stringify());
     *     }
     * }
     * }</pre>
     *
     * @param jsObject JavaScript object to convert
     * @return NBT compound, or null when conversion isn't possible
     */
    INBTCompound createCompoundFromJS(Object jsObject);

    /**
     * Create an empty NBT list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList();
     *
     *     list.addInt(1);
     *     list.addInt(2);
     *     list.addInt(3);
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @return empty NBT list
     */
    INBTList createList();

    /**
     * Parse an NBT list from the given SNBT string. Returns an empty list
     * when the string is invalid.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createList("[1, 2, 3]");
     *
     *     c.send(list.stringify());
     * }
     * }</pre>
     *
     * @param nbt SNBT list string
     * @return parsed NBT list, or an empty list on parse error
     */
    INBTList createList(String nbt);

    /**
     * Convert a JavaScript array into an NBT list. Returns null when the value
     * cannot be converted into a list.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var list = mappet.createListFromJS([1, 2, 3]);
     *
     *     if (list !== null)
     *     {
     *         c.send(list.stringify());
     *     }
     * }
     * }</pre>
     *
     * @param jsObject JavaScript array to convert
     * @return NBT list, or null when conversion isn't possible
     */
    INBTList createListFromJS(Object jsObject);

    /**
     * Create an item stack from string NBT data. Returns an empty stack when
     * the NBT is invalid or references an unknown item.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.createItemNBT('{id:"minecraft:diamond_hoe",Count:1b}');
     *
     *     c.send(item.getDisplayName() + " x" + item.getCount());
     * }
     * }</pre>
     *
     * @param nbt item NBT string
     * @return item stack from the NBT data, or an empty stack
     */
    IScriptItemStack createItemNBT(String nbt);

    /**
     * Create an item stack from the given NBT compound. Returns an empty stack
     * when the compound doesn't describe a valid item.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound('{id:"minecraft:bread",Count:4b}');
     *     var item = mappet.createItem(tag);
     *
     *     c.send(item.getDisplayName() + " x" + item.getCount());
     * }
     * }</pre>
     *
     * @param compound item NBT compound
     * @return item stack from the NBT data, or an empty stack
     */
    IScriptItemStack createItem(INBTCompound compound);

    /**
     * Create a single item stack by item registry ID. Returns an empty stack
     * when the item doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.createItem("minecraft:diamond_sword");
     *
     *     c.send(item.getDisplayName() + " x" + item.getCount());
     * }
     * }</pre>
     *
     * @param itemId item registry ID, for example {@code "minecraft:diamond"}
     * @return item stack with the given item
     */
    IScriptItemStack createItem(String itemId);

    /**
     * Create an item stack with the given item registry ID and count. Returns
     * an empty stack when the item doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var item = mappet.createItem("minecraft:bread", 16);
     *
     *     c.send(item.getDisplayName() + " x" + item.getCount());
     * }
     * }</pre>
     *
     * @param itemId item registry ID
     * @param count number of items in the stack
     * @return item stack with the given item and count
     */
    IScriptItemStack createItem(String itemId, int count);

    /**
     * Create an item stack with the given item registry ID, count and meta
     * (damage value for damageable items). Returns an empty stack when the item
     * doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pickaxe = mappet.createItem("minecraft:diamond_pickaxe", 1, 100);
     *
     *     c.send(pickaxe.getDisplayName() + " damage: " + pickaxe.getDamage());
     * }
     * }</pre>
     *
     * @param itemId item registry ID
     * @param count number of items in the stack
     * @param meta meta/damage value
     * @return item stack with the given item, count and meta
     */
    IScriptItemStack createItem(String itemId, int count, int meta);

    /**
     * Create an item stack from a block registry ID. Returns an empty stack
     * when the block doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stone = mappet.createBlockItem("minecraft:stone");
     *
     *     c.send(stone.getDisplayName() + " x" + stone.getCount());
     * }
     * }</pre>
     *
     * @param blockId block registry ID
     * @return item stack of the given block
     */
    IScriptItemStack createBlockItem(String blockId);

    /**
     * Create an item stack with the given block registry ID and count. Returns
     * an empty stack when the block doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var stone = mappet.createBlockItem("minecraft:stone", 64);
     *
     *     c.send(stone.getDisplayName() + " x" + stone.getCount());
     * }
     * }</pre>
     *
     * @param blockId block registry ID
     * @param count number of items in the stack
     * @return item stack of the given block with the given count
     */
    IScriptItemStack createBlockItem(String blockId, int count);

    /**
     * Create an item stack with the given block registry ID, count and meta.
     * Returns an empty stack when the block doesn't exist.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var wool = mappet.createBlockItem("minecraft:wool", 16, 5);
     *
     *     c.send(wool.getDisplayName() + " x" + wool.getCount());
     * }
     * }</pre>
     *
     * @param blockId block registry ID
     * @param count number of items in the stack
     * @param meta meta value of the block
     * @return item stack of the given block with the given count and meta
     */
    IScriptItemStack createBlockItem(String blockId, int count, int meta);

    /**
     * Look up a particle type by its registry ID, for example
     * {@code "minecraft:flame"}. Returns null when the ID is unknown.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var flame = mappet.getParticleType("minecraft:flame");
     *
     *     if (flame !== null)
     *     {
     *         c.send("Particle type: " + flame);
     *     }
     * }
     * }</pre>
     *
     * @param type particle registry ID
     * @return particle type, or null when it doesn't exist
     */
    ParticleType getParticleType(String type);

    /**
     * Look up a potion status effect by its registry ID, for example
     * {@code "minecraft:speed"}. Returns null when the ID is unknown.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var speed = mappet.getPotion("minecraft:speed");
     *
     *     if (speed !== null)
     *     {
     *         c.send("Potion effect: " + speed);
     *     }
     * }
     * }</pre>
     *
     * @param type status effect registry ID
     * @return status effect, or null when it doesn't exist
     */
    StatusEffect getPotion(String type);

    /**
     * Create a morph from the given SNBT string. Returns null when the NBT is
     * invalid or doesn't describe a morph.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var morph = mappet.createMorph('{Name:"blockbuster.alex"}');
     *
     *     if (morph !== null)
     *     {
     *         c.getPlayer().setMorph(morph);
     *     }
     * }
     * }</pre>
     *
     * @param nbt morph NBT string
     * @return created morph, or null when the NBT is invalid
     */
    AbstractMorph createMorph(String nbt);

    /**
     * Create a morph from the given NBT compound. Returns null when the
     * compound is empty or doesn't describe a morph.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tag = mappet.createCompound();
     *
     *     tag.setString("Name", "blockbuster.alex");
     *
     *     var morph = mappet.createMorph(tag);
     *
     *     if (morph !== null)
     *     {
     *         c.getPlayer().setMorph(morph);
     *     }
     * }
     * }</pre>
     *
     * @param compound morph NBT compound
     * @return created morph, or null when the compound is invalid
     */
    AbstractMorph createMorph(INBTCompound compound);

    /**
     * Create a new UI builder without a script handler. Open it locally with
     * {@link IScriptClient#openUI(IMappetUIBuilder)}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI().background();
     *     var label = ui.label("Hello, world!").background(0x88000000);
     *
     *     label.rxy(0.5, 0.5).wh(80, 20).anchor(0.5).labelAnchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     *
     * @return new UI builder
     */
    IMappetUIBuilder createUI();

    /**
     * Create a new UI builder whose user input handler is a function in the
     * same script as the given event.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI(c, "handler").background();
     *     var button = ui.button("Push me").id("button");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     *
     * function handler(c)
     * {
     *     var uiContext = c.getClient().getUIContext();
     *
     *     if (uiContext.getLast() === "button")
     *     {
     *         c.send("Button pressed!");
     *     }
     * }
     * }</pre>
     *
     * @param event script event whose script ID will handle user input
     * @param function handler function name in that script
     * @return new UI builder
     */
    IMappetUIBuilder createUI(IScriptEvent event, String function);

    /**
     * Create a new UI builder whose user input handler is a function in the
     * given script.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var ui = mappet.createUI("handler.js", "handler").background();
     *     var button = ui.button("Push me").id("button");
     *
     *     button.rxy(0.5, 0.5).wh(80, 20).anchor(0.5);
     *     c.getClient().openUI(ui);
     * }
     * }</pre>
     *
     * @param script script ID that will handle user input
     * @param function handler function name in that script
     * @return new UI builder
     */
    IMappetUIBuilder createUI(String script, String function);

    /**
     * Dump a short reflection summary of a Java object into a string, showing
     * its fields and methods.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var morph = mappet.createMorph('{Name:"blockbuster.alex"}');
     *
     *     c.send(mappet.dump(morph));
     * }
     * }</pre>
     *
     * @param object object to inspect
     * @return short string representation of the object
     */
    String dump(Object object);

    /**
     * Dump a reflection summary of a Java object into a string, showing its
     * fields and methods.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var morph = mappet.createMorph('{Name:"blockbuster.alex"}');
     *
     *     c.send(mappet.dump(morph, false));
     * }
     * }</pre>
     *
     * @param object object to inspect
     * @param simple whether to show only short type names and no modifiers
     * @return string representation of the object
     */
    String dump(Object object, boolean simple);

    /**
     * Generate a random number between 0 (inclusive) and the given maximum
     * (exclusive).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var number = mappet.random(10);
     *
     *     c.send("Random number: " + number);
     * }
     * }</pre>
     *
     * @param max maximum value (exclusive)
     * @return random number in the range [0, max)
     */
    double random(double max);

    /**
     * Generate a random number between the given minimum (inclusive) and
     * maximum (exclusive) values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var number = mappet.random(5, 10);
     *
     *     c.send("Random number: " + number);
     * }
     * }</pre>
     *
     * @param min minimum value (inclusive)
     * @param max maximum value (exclusive)
     * @return random number in the range [min, max)
     */
    double random(double min, double max);

    /**
     * Generate a seeded random number between the given minimum (inclusive) and
     * maximum (exclusive) values.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var number = mappet.random(5, 10, 4141241);
     *
     *     c.send("Random number: " + number);
     * }
     * }</pre>
     *
     * @param min minimum value (inclusive)
     * @param max maximum value (exclusive)
     * @param seed random seed
     * @return seeded random number in the range [min, max)
     */
    double random(double min, double max, long seed);

    /**
     * Return Minecraft formatting codes for the given color and style names
     * (for example {@code "gold"}, {@code "bold"} or {@code "italic"}).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var style = mappet.style("dark_blue", "bold");
     *
     *     c.send(style + "This text is bold and blue!");
     * }
     * }</pre>
     *
     * @param codes formatting code names
     * @return concatenated formatting codes
     */
    String style(String... codes);

    /**
     * Get a value from the client-side global object map.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var value = mappet.get("coins");
     *
     *     if (value === null || value === undefined)
     *     {
     *         value = 0;
     *         mappet.set("coins", value);
     *     }
     *
     *     c.send("Coins: " + value);
     * }
     * }</pre>
     */
    Object get(String key);

    /**
     * Store a value in the client-side global object map.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var value = mappet.get("coins");
     *
     *     if (value === null || value === undefined)
     *     {
     *         value = 0;
     *     }
     *
     *     value = value + 10;
     *     mappet.set("coins", value);
     *     c.send("Coins: " + value);
     * }
     * }</pre>
     */
    void set(String key, Object object);

    /**
     * Get the Mappet logger for client scripts.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var logger = mappet.getLogger();
     *
     *     logger.info("Client script started for {}", c.getPlayer().getName());
     * }
     * }</pre>
     *
     * @return Mappet logger
     */
    IMappetLogger getLogger();

    /**
     * Get common math helpers.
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
     *
     * @return math helper object
     */
    IScriptMath getMath();

    /**
     * Get the current world save directory. In client scripts this is only
     * available when an integrated server is running (singleplayer) and throws
     * an exception otherwise.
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
     *
     * @return world save directory
     */
    IScriptFile getWorldDir();

    /**
     * Get the Minecraft game directory.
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
     *
     * @return game directory
     */
    IScriptFile getMinecraftDir();

    /**
     * Create a file path from the given string relative to the game directory.
     * Absolute paths and paths escaping the game directory are rejected with
     * an {@link IllegalArgumentException}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var path = mappet.createPath("config/mappet/client_notes.txt");
     *
     *     path.write("Hello from client script!");
     *     c.send("Saved to " + path.getFullName());
     * }
     * }</pre>
     *
     * @param path relative path inside the game directory
     * @return file wrapper for the path
     */
    IScriptFile createPath(String path);

    /**
     * Return the simple class name of the given value.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     c.send("Player wrapper class: " + mappet.getClassName(c.getPlayer()));
     * }
     * }</pre>
     *
     * @param value value to inspect
     * @return simple class name of the value
     */
    String getClassName(Object value);

    /**
     * Create a random unique identifier string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var id = mappet.createUniqueId();
     *
     *     c.send("Generated ID: " + id);
     * }
     * }</pre>
     *
     * @return random UUID string
     */
    String createUniqueId();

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
     *
     * @return client constants object
     */
    Constants getConstants();

    /**
     * Get all vanilla Minecraft HUD element names.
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
     *
     * @return set of HUD element names
     */
    Set<String> getAllMinecraftHUDs();

    /**
     * Get a sorted list of all registered client icon IDs.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     for each (var icon in mappet.getIcons())
     *     {
     *         c.send("Icon: " + icon);
     *     }
     * }
     * }</pre>
     *
     * @return list of icon IDs
     */
    List<String> getIcons();

    /**
     * Create a script vector with the given coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *     var offset = mappet.vector(0, 1, 0);
     *
     *     c.send("Above player: " + pos.x + ", " + (pos.y + offset.y) + ", " + pos.z);
     * }
     * }</pre>
     *
     * @return script vector with the given coordinates
     */
    ScriptVector vector(double x, double y, double z);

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
     *
     * @return new zero 2D vector
     */
    Vector2d vector2();

    /**
     * Create a 2D vector with the given coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector2(1, 0);
     *     var b = mappet.vector2(-1, 1);
     *
     *     a.normalize();
     *     b.normalize();
     *     c.send("Dot product: " + a.dot(b));
     * }
     * }</pre>
     *
     * @return 2D vector with the given coordinates
     */
    Vector2d vector2(double x, double y);

    /**
     * Create a copy of the given 2D vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var a = mappet.vector2(25, 17);
     *     var b = mappet.vector2(a);
     *
     *     b.x += 40;
     *     c.send("Copy: " + b.x + ", " + b.y);
     * }
     * }</pre>
     *
     * @param v vector to copy
     * @return copy of the given vector
     */
    Vector2d vector2(Vector2d v);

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
     *
     * @return new zero 3D vector
     */
    Vector3d vector3();

    /**
     * Create a 3D vector with the given coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var look = c.getPlayer().getLook();
     *     var a = mappet.vector3(look.x, look.y, look.z);
     *     var b = mappet.vector3(0, 0, 1);
     *
     *     a.normalize();
     *     b.normalize();
     *     c.send("Dot product: " + a.dot(b));
     * }
     * }</pre>
     *
     * @return 3D vector with the given coordinates
     */
    Vector3d vector3(double x, double y, double z);

    /**
     * Create a copy of the given 3D vector.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *     var a = mappet.vector3(pos.x, pos.y, pos.z);
     *     var b = mappet.vector3(10, 4, 50);
     *     var d = mappet.vector3(b);
     *
     *     d.sub(a);
     *     c.send("Distance to (10, 4, 50): " + d.length());
     * }
     * }</pre>
     *
     * @param v vector to copy
     * @return copy of the given vector
     */
    Vector3d vector3(Vector3d v);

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
     *
     * @return new zero 4D vector
     */
    Vector4d vector4();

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
     *
     * @return 4D vector with the given coordinates
     */
    Vector4d vector4(double x, double y, double z, double w);

    /**
     * Create a copy of the given 4D vector.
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
     *
     * @param v vector to copy
     * @return copy of the given vector
     */
    Vector4d vector4(Vector4d v);

    /**
     * Create an identity 3x3 matrix.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var v = mappet.vector3(0, 0, 1);
     *     var rotation = mappet.matrix3();
     *
     *     rotation.rotY(Math.PI / 2);
     *     rotation.transform(v);
     *     c.send("Final point: " + v);
     * }
     * }</pre>
     *
     * @return identity 3x3 matrix
     */
    Matrix3d matrix3();

    /**
     * Create a copy of the given 3x3 matrix.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var rotation = mappet.matrix3();
     *     var copy = mappet.matrix3(rotation);
     *
     *     copy.rotY(Math.PI / 2);
     *     var v = mappet.vector3(1, 0, 0);
     *
     *     copy.transform(v);
     *     c.send("Rotated: " + v.x + ", " + v.y + ", " + v.z);
     * }
     * }</pre>
     *
     * @param m matrix to copy
     * @return copy of the given matrix
     */
    Matrix3d matrix3(Matrix3d m);

    /**
     * Create an identity 4x4 matrix.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var v = mappet.vector4(0, 0, 1, 1);
     *     var matrix = mappet.matrix4();
     *
     *     matrix.rotY(Math.PI / 2);
     *     matrix.transform(v);
     *     c.send("Final point: " + v.x + ", " + v.y + ", " + v.z);
     * }
     * }</pre>
     *
     * @return identity 4x4 matrix
     */
    Matrix4d matrix4();

    /**
     * Create a copy of the given 4x4 matrix.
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
     *
     * @param m matrix to copy
     * @return copy of the given matrix
     */
    Matrix4d matrix4(Matrix4d m);

    /**
     * Create a bounding box from its minimum and maximum corner coordinates.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *     var box = mappet.box(-10, 60, -10, 10, 80, 10);
     *
     *     if (box.contains(pos))
     *     {
     *         c.send("You are inside the box!");
     *     }
     * }
     * }</pre>
     *
     * @return bounding box with the given corners
     */
    ScriptBox box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ);

    /**
     * Check whether the given point lies inside the bounding volume defined by
     * two opposite corners. Works with 2D, 3D, 4D and script vectors.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var pos = c.getPlayer().getPosition();
     *     var point = mappet.vector3(pos.x, pos.y, pos.z);
     *     var bound1 = mappet.vector3(0, 0, 0);
     *     var bound2 = mappet.vector3(100, 128, 100);
     *
     *     c.send("Inside bounds: " + mappet.isPointInBounds(point, bound1, bound2));
     * }
     * }</pre>
     *
     * @param point point to check
     * @param bound1 one corner of the bounding volume
     * @param bound2 opposite corner of the bounding volume
     * @return true when the point is inside the bounds
     */
    boolean isPointInBounds(Object point, Object bound1, Object bound2);

    /**
     * Convert a value (morph, NBT compound or plain JavaScript object) into an
     * NBT compound. Returns null when the value cannot be represented as a
     * compound.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var morph = mappet.createMorph('{Name:"blockbuster.alex"}');
     *     var tag = mappet.toNBT(morph);
     *
     *     if (tag !== null)
     *     {
     *         c.send(tag.stringify());
     *     }
     * }
     * }</pre>
     *
     * @param object value to convert
     * @return NBT compound, or null when conversion isn't possible
     */
    INBTCompound toNBT(Object object);

    /**
     * Format a string using Java-style placeholders and arguments.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var name = c.getPlayer().getName();
     *     var message = mappet.format("Hello %s, you are in %s!", name, c.getWorld().getDimensionKey());
     *
     *     c.send(message);
     * }
     * }</pre>
     *
     * @param format format string
     * @param args arguments to substitute
     * @return formatted string
     */
    String format(String format, Object... args);

    /**
     * Resolves a human-readable key name ({@code "W"}, {@code "SPACE"},
     * {@code "F6"}, {@code "MOUSE_1"}) to a key code.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var key = mappet.getKeyCode("SPACE");
     *
     *     c.send("SPACE key code: " + key);
     * }
     * }</pre>
     */
    int getKeyCode(String name);

    /**
     * Returns a human-readable name for the given key code.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var name = mappet.getKeyName(mappet.getKeyCode("F6"));
     *
     *     c.send("Key name: " + name);
     * }
     * }</pre>
     */
    String getKeyName(int keyCode);
}

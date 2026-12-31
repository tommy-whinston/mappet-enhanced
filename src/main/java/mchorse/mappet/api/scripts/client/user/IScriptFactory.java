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
 */
public interface IScriptFactory
{
    INBTCompound createCompound();

    INBTCompound createCompound(String nbt);

    INBTCompound createCompoundFromJS(Object jsObject);

    INBTList createList();

    INBTList createList(String nbt);

    INBTList createListFromJS(Object jsObject);

    IScriptItemStack createItemNBT(String nbt);

    IScriptItemStack createItem(INBTCompound compound);

    IScriptItemStack createItem(String itemId);

    IScriptItemStack createItem(String itemId, int count);

    IScriptItemStack createItem(String itemId, int count, int meta);

    IScriptItemStack createBlockItem(String blockId);

    IScriptItemStack createBlockItem(String blockId, int count);

    IScriptItemStack createBlockItem(String blockId, int count, int meta);

    ParticleType getParticleType(String type);

    StatusEffect getPotion(String type);

    AbstractMorph createMorph(String nbt);

    AbstractMorph createMorph(INBTCompound compound);

    IMappetUIBuilder createUI();

    IMappetUIBuilder createUI(IScriptEvent event, String function);

    IMappetUIBuilder createUI(String script, String function);

    String dump(Object object);

    String dump(Object object, boolean simple);

    double random(double max);

    double random(double min, double max);

    double random(double min, double max, long seed);

    String style(String... codes);

    /** Get a value from the client-side global object map. */
    Object get(String key);

    /** Store a value in the client-side global object map. */
    void set(String key, Object object);

    IMappetLogger getLogger();

    IScriptMath getMath();

    IScriptFile getWorldDir();

    IScriptFile getMinecraftDir();

    IScriptFile createPath(String path);

    String getClassName(Object value);

    String createUniqueId();

    Constants getConstants();

    Set<String> getAllMinecraftHUDs();

    List<String> getIcons();

    ScriptVector vector(double x, double y, double z);

    Vector2d vector2();

    Vector2d vector2(double x, double y);

    Vector2d vector2(Vector2d v);

    Vector3d vector3();

    Vector3d vector3(double x, double y, double z);

    Vector3d vector3(Vector3d v);

    Vector4d vector4();

    Vector4d vector4(double x, double y, double z, double w);

    Vector4d vector4(Vector4d v);

    Matrix3d matrix3();

    Matrix3d matrix3(Matrix3d m);

    Matrix4d matrix4();

    Matrix4d matrix4(Matrix4d m);

    ScriptBox box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ);

    boolean isPointInBounds(Object point, Object bound1, Object bound2);

    INBTCompound toNBT(Object object);

    String format(String format, Object... args);

    /**
     * Resolves a human-readable key name ({@code "W"}, {@code "SPACE"},
     * {@code "F6"}, {@code "MOUSE_1"}) to a key code.
     */
    int getKeyCode(String name);

    /** Returns a human-readable name for the given key code. */
    String getKeyName(int keyCode);
}

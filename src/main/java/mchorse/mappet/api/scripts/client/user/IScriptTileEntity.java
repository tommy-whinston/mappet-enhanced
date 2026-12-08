package mchorse.mappet.api.scripts.client.user;

import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.block.entity.BlockEntity;

/**
 * Client-safe view of a block entity.
 */
public interface IScriptTileEntity
{
    BlockEntity getMinecraftBlockEntity();

    /** Block entity type ID, e.g. {@code minecraft:chest}. */
    String getId();

    boolean isInvalid();

    INBTCompound getData();

    /** Local-only NBT overwrite. */
    void setData(INBTCompound data);
}

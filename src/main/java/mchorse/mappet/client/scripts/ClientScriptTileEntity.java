package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptTileEntity;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.registry.Registries;

public class ClientScriptTileEntity implements IScriptTileEntity
{
    private final BlockEntity blockEntity;

    public ClientScriptTileEntity(BlockEntity blockEntity)
    {
        this.blockEntity = blockEntity;
    }

    @Override
    public BlockEntity getMinecraftBlockEntity()
    {
        return this.blockEntity;
    }

    @Override
    public String getId()
    {
        return Registries.BLOCK_ENTITY_TYPE.getId(this.blockEntity.getType()).toString();
    }

    @Override
    public boolean isInvalid()
    {
        return this.blockEntity.isRemoved();
    }

    @Override
    public INBTCompound getData()
    {
        return new ScriptNBTCompound(this.blockEntity.createNbt().copy());
    }

    @Override
    public void setData(INBTCompound data)
    {
        if (data != null)
        {
            this.blockEntity.readNbt(data.getNbtCompound());
        }
    }
}

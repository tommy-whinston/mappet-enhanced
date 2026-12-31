package mchorse.mappet.api.scripts.code.blocks;

import mchorse.blockbuster.common.block.BlockModel;
import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.blockbuster.network.common.PacketModifyModelBlock;
import mchorse.mappet.api.scripts.user.blocks.IScriptModelTileEntity;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.block.entity.BlockEntity;

public class ScriptModelTileEntity extends ScriptTileEntity implements IScriptModelTileEntity
{
    public ScriptModelTileEntity(BlockEntity tile)
    {
        super(tile);
    }

    @Override
    public TileEntityModel getMinecraftTileEntity()
    {
        return (TileEntityModel) super.getMinecraftBlockEntity();
    }

    @Override
    public void setMorph(AbstractMorph morph)
    {
        this.getMinecraftTileEntity().setMorph(morph);
        this.getMinecraftTileEntity().markDirty();
    }

    @Override
    public AbstractMorph getMorph()
    {
        return this.getMinecraftTileEntity().morph.get();
    }

    @Override
    public int getLight()
    {
        return this.getMinecraftTileEntity().getSettings().getLightValue();
    }

    @Override
    public void setLight(int light)
    {
        TileEntityModel tile = this.getMinecraftTileEntity();
        int clamped = Math.max(0, Math.min(15, light));

        tile.getSettings().setLightValue(clamped);

        if (tile.getWorld() != null)
        {
            tile.getWorld().setBlockState(tile.getPos(), tile.getWorld().getBlockState(tile.getPos()).with(BlockModel.LIGHT, clamped), 3);
        }

        tile.markDirty();
    }

    @Override
    public boolean isShadow()
    {
        return this.getMinecraftTileEntity().getSettings().isShadow();
    }

    @Override
    public void setShadow(boolean shadow)
    {
        this.getMinecraftTileEntity().getSettings().setShadow(shadow);
        this.getMinecraftTileEntity().markDirty();
    }

    @Override
    public boolean isGlobal()
    {
        return this.getMinecraftTileEntity().getSettings().isGlobal();
    }

    @Override
    public void setGlobal(boolean global)
    {
        this.getMinecraftTileEntity().getSettings().setGlobal(global);
        this.getMinecraftTileEntity().markDirty();
    }

    @Override
    public void setEnabled(boolean enabled)
    {
        this.getMinecraftTileEntity().getSettings().setEnabled(enabled);
        this.getMinecraftTileEntity().markDirty();
    }

    @Override
    public boolean isEnabled()
    {
        return this.getMinecraftTileEntity().getSettings().isEnabled();
    }

    @Override
    public void setPreventReset(boolean preventReset)
    {
        this.getMinecraftTileEntity().getSettings().setExcludeResetPlayback(preventReset);
        this.getMinecraftTileEntity().markDirty();
    }

    @Override
    public boolean isPreventReset()
    {
        return this.getMinecraftTileEntity().getSettings().isExcludeResetPlayback();
    }

    @Override
    public void setRenderLast(boolean renderLast)
    {
        this.getMinecraftTileEntity().getSettings().setRenderLast(renderLast);
        this.getMinecraftTileEntity().markDirty();
    }

    @Override
    public boolean isRenderLast()
    {
        return this.getMinecraftTileEntity().getSettings().isRenderLast();
    }

    @Override
    public void setRenderAlways(boolean renderAlways)
    {
        this.getMinecraftTileEntity().getSettings().setRenderAlways(renderAlways);
        this.getMinecraftTileEntity().markDirty();
    }

    @Override
    public boolean isRenderAlways()
    {
        return this.getMinecraftTileEntity().getSettings().isRenderAlways();
    }

    @Override
    public void setEnabledBlockHitbox(boolean enabled)
    {
        this.getMinecraftTileEntity().getSettings().setEnableBlockHitbox(enabled);
        this.getMinecraftTileEntity().markDirty();
    }

    @Override
    public boolean isEnabledBlockHitbox()
    {
        return this.getMinecraftTileEntity().getSettings().isBlockHitbox();
    }

    @Override
    public void sendToAll(boolean merge)
    {
        mchorse.blockbuster.network.Dispatcher.sendToAll(new PacketModifyModelBlock(this.getMinecraftTileEntity().getPos(), this.getMinecraftTileEntity(), merge));
    }
}

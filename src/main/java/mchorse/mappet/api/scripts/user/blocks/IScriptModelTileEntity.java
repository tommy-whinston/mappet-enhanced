package mchorse.mappet.api.scripts.user.blocks;

import mchorse.blockbuster.common.tileentity.TileEntityModel;
import mchorse.metamorph.api.morphs.AbstractMorph;

public interface IScriptModelTileEntity
{
    void setMorph(AbstractMorph morph);

    AbstractMorph getMorph();

    int getLight();

    void setLight(int light);

    boolean isShadow();

    void setShadow(boolean shadow);

    boolean isGlobal();

    void setGlobal(boolean global);

    void setEnabled(boolean enabled);

    boolean isEnabled();

    void setPreventReset(boolean preventReset);

    boolean isPreventReset();

    void setRenderLast(boolean renderLast);

    boolean isRenderLast();

    void setRenderAlways(boolean renderAlways);

    boolean isRenderAlways();

    void setEnabledBlockHitbox(boolean enabled);

    boolean isEnabledBlockHitbox();

    TileEntityModel getMinecraftTileEntity();

    void sendToAll(boolean merge);
}

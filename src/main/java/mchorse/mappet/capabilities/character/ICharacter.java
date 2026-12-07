package mchorse.mappet.capabilities.character;

import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.api.states.States;
import mchorse.mappet.api.ui.UIContext;
import mchorse.mappet.utils.CurrentSession;
import mchorse.mappet.utils.PositionCache;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.INBTSerializable;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public interface ICharacter extends INBTSerializable<NbtCompound>
{
    public States getStates();

    /* Last clear */

    public Instant getLastClear();

    public void updateLastClear(Instant instant);

    /* Prev position */

    public PositionCache getPositionCache();

    /* Admin editing */

    public CurrentSession getCurrentSession();

    public void copy(ICharacter character, PlayerEntity player);

    /* GUIs */

    public UIContext getUIContext();

    public void setUIContext(UIContext context);

    /* Local morph */

    public AbstractMorph getLocalMorph();

    public void setLocalMorph(AbstractMorph morph);

    /* HUDs */
    public boolean setupHUD(String id, boolean addToDisplayedList);

    public void changeHUDMorph(String id, int index, NbtCompound tag);

    public void closeHUD(String id);

    public void closeAllHUD();

    public Map<String, List<HUDScene>> getDisplayedHUDs();
}
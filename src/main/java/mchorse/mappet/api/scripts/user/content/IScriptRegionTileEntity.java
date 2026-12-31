package mchorse.mappet.api.scripts.user.content;

import mchorse.mappet.api.scripts.user.blocks.IScriptTileEntity;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.mappet.api.scripts.user.entities.IScriptEntity;
import mchorse.mappet.api.scripts.user.entities.IScriptPlayer;
import mchorse.mappet.api.scripts.user.triggers.IScriptTrigger;

import java.util.List;

/**
 * Typed script wrapper for a region block entity ({@code mappet:region}).
 */
public interface IScriptRegionTileEntity extends IScriptTileEntity
{
    String getName();

    void setName(String name);

    boolean contains(IScriptEntity entity);

    boolean contains(double x, double y, double z);

    List<IScriptEntity> getEntitiesInside();

    List<IScriptPlayer> getPlayersInside();

    boolean isEnabled(IScriptEntity entity);

    IScriptChecker getEnabled();

    void setEnabled(IScriptChecker checker);

    IScriptTrigger getEnterTrigger();

    void setEnterTrigger(IScriptTrigger trigger);

    IScriptTrigger getExitTrigger();

    void setExitTrigger(IScriptTrigger trigger);

    IScriptTrigger getTickTrigger();

    void setTickTrigger(IScriptTrigger trigger);

    int getDelay();

    void setDelay(int delay);

    int getUpdateRate();

    void setUpdateRate(int ticks);

    boolean isPassable();

    void setPassable(boolean passable);

    boolean isCheckEntities();

    void setCheckEntities(boolean check);

    boolean isOnce();

    void setOnce(boolean once);

    boolean isWriteState();

    void setWriteState(boolean write);

    String getStateName();

    void setStateName(String name);

    String getStateTarget();

    void setStateTarget(String mode);

    boolean isAdditive();

    void setAdditive(boolean additive);

    void clearShapes();

    /** Adds a box shape in world coordinates. */
    void addBox(double x1, double y1, double z1, double x2, double y2, double z2);

    /** Marks the region dirty and broadcasts the updated region data. */
    boolean save();
}

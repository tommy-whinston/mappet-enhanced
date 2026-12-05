package mchorse.mappet.api.utils;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.states.States;
import mchorse.mappet.capabilities.character.Character;
import mchorse.mappet.capabilities.character.ICharacter;
import mchorse.mappet.utils.EntityUtils;
import mchorse.mappet.utils.EnumUtils;
import net.minecraft.command.EntitySelectorReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import mchorse.mappet.compat.INBTSerializable;

public class Target implements INBTSerializable<NbtCompound>
{
    public TargetMode mode;
    public String selector = "";

    private TargetMode defaultMode;

    public Target(TargetMode mode)
    {
        this.mode = this.defaultMode = mode;
    }

    public PlayerEntity getPlayer(DataContext context)
    {
        if (this.mode == TargetMode.SUBJECT && context.subject instanceof PlayerEntity)
        {
            return (PlayerEntity) context.subject;
        }
        else if (this.mode == TargetMode.OBJECT && context.object instanceof PlayerEntity)
        {
            return (PlayerEntity) context.object;
        }
        else if (this.mode == TargetMode.PLAYER)
        {
            return context.getPlayer();
        }
        else if (this.mode == TargetMode.SELECTOR)
        {
            try
            {
                return new EntitySelectorReader(new StringReader(this.selector)).read().getPlayer(context.getSender());
            }
            catch (Exception e)
            {}
        }

        return null;
    }

    public Entity getEntity(DataContext context)
    {
        if (this.mode == TargetMode.SUBJECT && context.subject != null)
        {
            return context.subject;
        }
        else if (this.mode == TargetMode.OBJECT && context.object != null)
        {
            return context.object;
        }
        else if (this.mode == TargetMode.PLAYER)
        {
            return context.getPlayer();
        }
        else if (this.mode == TargetMode.NPC)
        {
            return context.getNpc();
        }
        else if (this.mode == TargetMode.SELECTOR)
        {
            try
            {
                return new EntitySelectorReader(new StringReader(this.selector)).read().getEntity(context.getSender());
            }
            catch (Exception e)
            {}
        }

        return null;
    }

    public ICharacter getCharacter(DataContext context)
    {
        return Character.get(this.getPlayer(context));
    }

    public States getStates(DataContext context)
    {
        if (this.mode != TargetMode.GLOBAL)
        {
            return EntityUtils.getStates(this.getEntity(context));
        }

        return Mappet.states;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putInt("Target", this.mode.ordinal());
        tag.putString("Selector", this.selector);

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.mode = EnumUtils.getValue(tag.getInt("Target"), TargetMode.values(), this.defaultMode);
        this.selector = tag.getString("Selector");
    }
}

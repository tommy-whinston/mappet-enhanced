package mchorse.mappet.tile;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.common.tileentity.TileEntityModelSettings;
import mchorse.mappet.Mappet;
import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.network.Dispatcher;
import mchorse.mappet.network.common.blocks.PacketEditConditionModel;
import mchorse.mappet.utils.ConditionModel;
import mchorse.mclib.math.Constant;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.ArrayList;
import java.util.List;

public class TileConditionModel extends BlockEntity
{
    public EntityActor entity;
    public int frequency;
    public boolean isGlobal = true;
    public boolean isShadow = false;
    private TileEntityModelSettings settings;
    public List<ConditionModel> list = new ArrayList<>();

    private int tick;

    public TileConditionModel(BlockPos pos, BlockState state)
    {
        super(Mappet.conditionModelTile, pos, state);
        this.frequency = 1;
        this.settings = new TileEntityModelSettings();
    }

    @Environment(EnvType.CLIENT)
    public double getMaxRenderDistanceSquared()
    {
        float range = Blockbuster.actorRenderingRange.get();

        return range * range;
    }

    public void tick()
    {
        if (this.world.isClient)
        {
            updateMorph();
            return;
        }

        int frequency = Math.max(this.frequency, 1);

        Constant constantFalse = new Constant(0);

        if (this.tick % frequency == 0)
        {
            for (PlayerEntity playerEntity : this.world.getPlayers())
            {
                AbstractMorph morph = null;

                for (ConditionModel conditionModel : this.list)
                {
                    boolean result = false;

                    DataContext context = new DataContext(playerEntity);
                    Checker checker = conditionModel.checker;

                    if (checker.mode == Checker.Mode.CONDITION)
                    {
                        result = checker.condition.execute(context);
                    }
                    else
                    {
                        String expression = checker.expression;
                        result = expression != null && !expression.trim().isEmpty()
                            && Mappet.expressions.set(context).parse(expression, constantFalse).booleanValue();
                    }

                    if (result && !conditionModel.morph.equals(morph))
                    {
                        morph = conditionModel.morph;
                    }
                }
                NbtCompound tag = new NbtCompound();
                NbtCompound tagMorph = new NbtCompound();
                if (morph != null)
                {
                    morph.toNBT(tagMorph);
                }
                NbtCompound settings = new NbtCompound();
                this.settings.toNBT(settings);
                tag.put("settings", settings);
                tag.put("morph", tagMorph);
                tag.putBoolean("shadow", this.isShadow);
                tag.putBoolean("global", this.isGlobal);
                Dispatcher.sendTo(new PacketEditConditionModel(this.getPos(), tag).setIsEdit(false), (ServerPlayerEntity) playerEntity);
            }
        }

        this.tick += 1;
    }

    @Environment(EnvType.CLIENT)
    public void updateMorph()
    {
        if (this.entity == null)
        {
            this.createEntity(this.world);
        }

        if (this.entity.morph.get() != null)
        {
            this.entity.morph.get().update(this.entity);
        }

        ++entity.age;
    }

    public TileEntityModelSettings getSettings()
    {
        return this.settings;
    }

    public void createEntity(World world)
    {
        if (world != null)
        {
            this.entity = new EntityActor(world);
            this.entity.setOnGround(true);
        }
    }

    public void fill(NbtCompound tag)
    {
        this.list.clear();

        NbtList list = tag.getList("list", 10);

        for (int i = 0; i < list.size(); i++)
        {
            NbtCompound element = list.getCompound(i);

            ConditionModel conditionModel = new ConditionModel();
            conditionModel.deserializeNBT(element);

            this.list.add(conditionModel);
        }

        this.frequency = tag.getInt("frequency");
        this.isGlobal = tag.getBoolean("global");
        this.isShadow = tag.getBoolean("shadow");
    }

    public NbtCompound toNBT(NbtCompound tag)
    {
        NbtList list = new NbtList();

        for (ConditionModel element : this.list)
        {
            list.add(element.serializeNBT());
        }

        tag.put("list", list);
        tag.putInt("frequency", this.frequency);
        tag.putBoolean("global", this.isGlobal);
        tag.putBoolean("shadow", this.isShadow);
        return tag;
    }

    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        this.writeNbt(tag);
        return tag;
    }
    public NbtCompound getUpdateTag()
    {
        return this.createNbt();
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket()
    {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    public NbtCompound writeToNBT(NbtCompound tag)
    {
        NbtCompound settings = new NbtCompound();
        this.settings.toNBT(settings);

        tag.put("settings", settings);

        this.toNBT(tag);

        return tag;
    }

    public void readFromNBT(NbtCompound tag)
    {
        this.settings = new TileEntityModelSettings();
        this.settings.fromNBT((NbtCompound) tag.get("settings"));

        this.fill(tag);
    }

    @Override protected void writeNbt(NbtCompound tag) { super.writeNbt(tag); writeToNBT(tag); }
    @Override public void readNbt(NbtCompound tag) { super.readNbt(tag); readFromNBT(tag); }
}

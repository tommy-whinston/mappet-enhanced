package mchorse.mappet.utils;

import mchorse.mappet.Mappet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * World-saved data for per-viewer morph overrides.
 */
public class MorphVisibilityState extends PersistentState
{
    public static final String DATA_NAME = Mappet.MOD_ID + "_MorphVisibility";

    public final List<SavedOverride> overrides = new ArrayList<>();

    public static MorphVisibilityState get(MinecraftServer server)
    {
        return server.getOverworld().getPersistentStateManager()
            .getOrCreate(MorphVisibilityState::fromNbt, MorphVisibilityState::new, DATA_NAME);
    }

    public static MorphVisibilityState fromNbt(NbtCompound tag)
    {
        MorphVisibilityState state = new MorphVisibilityState();
        NbtList list = tag.getList("Overrides", NbtElement.COMPOUND_TYPE);

        for (int i = 0; i < list.size(); i++)
        {
            NbtCompound entry = list.getCompound(i);

            try
            {
                UUID target = UUID.fromString(entry.getString("Target"));
                UUID viewer = UUID.fromString(entry.getString("Viewer"));
                NbtCompound morph = entry.getCompound("Morph");
                NbtCompound baseMorph = entry.getCompound("BaseMorph");

                state.overrides.add(new SavedOverride(target, viewer, morph, baseMorph));
            }
            catch (Exception ignored)
            {}
        }

        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound tag)
    {
        NbtList list = new NbtList();

        for (SavedOverride override : this.overrides)
        {
            NbtCompound entry = new NbtCompound();

            entry.putString("Target", override.target.toString());
            entry.putString("Viewer", override.viewer.toString());
            entry.put("Morph", override.morph.copy());
            entry.put("BaseMorph", override.baseMorph.copy());
            list.add(entry);
        }

        tag.put("Overrides", list);

        return tag;
    }

    public void setOverrides(List<SavedOverride> overrides)
    {
        this.overrides.clear();
        this.overrides.addAll(overrides);
        this.markDirty();
    }

    public static final class SavedOverride
    {
        public final UUID target;
        public final UUID viewer;
        public final NbtCompound morph;
        public final NbtCompound baseMorph;

        public SavedOverride(UUID target, UUID viewer, NbtCompound morph, NbtCompound baseMorph)
        {
            this.target = target;
            this.viewer = viewer;
            this.morph = morph;
            this.baseMorph = baseMorph;
        }
    }
}

package mchorse.mappet.api.scripts.code.entities.ai.rotations;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.World;
import net.minecraft.world.PersistentState;
import net.minecraft.server.world.ServerWorld;
import mchorse.mappet.compat.Constants;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RotationDataStorage extends PersistentState
{
    public static final String ROTATION_DATA_KEY = "mappet_rotation_data";
    private Map<UUID, RotationData> rotationDataMap = new HashMap<>();

    public RotationDataStorage()
    {
    }

    public static RotationDataStorage getRotationDataStorage(World world)
    {
        if (!(world instanceof ServerWorld serverWorld)) throw new IllegalArgumentException("Rotation data is server-side");
        return serverWorld.getPersistentStateManager().getOrCreate(RotationDataStorage::fromNbt, RotationDataStorage::new, ROTATION_DATA_KEY);
    }

    public void readFromNBT(NbtCompound nbt)
    {
        rotationDataMap.clear();
        NbtList rotationDataList = nbt.getList("rotationDataList", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < rotationDataList.size(); i++)
        {
            NbtCompound rotationDataCompound = rotationDataList.getCompound(i);
            UUID entityId = UUID.fromString(rotationDataCompound.getString("entityId"));
            float yaw = rotationDataCompound.getFloat("yaw");
            float pitch = rotationDataCompound.getFloat("pitch");
            float yawHead = rotationDataCompound.getFloat("yawHead");
            rotationDataMap.put(entityId, new RotationData(yaw, pitch, yawHead));
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt)
    {
        NbtList rotationDataList = new NbtList();
        for (Map.Entry<UUID, RotationData> entry : rotationDataMap.entrySet())
        {
            NbtCompound rotationDataCompound = new NbtCompound();
            rotationDataCompound.putString("entityId", entry.getKey().toString());
            rotationDataCompound.putFloat("yaw", entry.getValue().yaw);
            rotationDataCompound.putFloat("pitch", entry.getValue().pitch);
            rotationDataCompound.putFloat("yawHead", entry.getValue().yawHead);
            rotationDataList.add(rotationDataCompound);
        }
        nbt.put("rotationDataList", rotationDataList);
        return nbt;
    }

    private static RotationDataStorage fromNbt(NbtCompound nbt)
    {
        RotationDataStorage storage = new RotationDataStorage();
        storage.readFromNBT(nbt);
        return storage;
    }

    public void addRotationData(UUID entityId, float yaw, float pitch, float yawHead)
    {
        rotationDataMap.put(entityId, new RotationData(yaw, pitch, yawHead));
        markDirty();
    }

    public void removeRotationData(UUID entityId)
    {
        rotationDataMap.remove(entityId);
        markDirty();
    }

    public RotationData getRotationData(UUID entityId)
    {
        return rotationDataMap.get(entityId);
    }


    public static class RotationData
    {
        public final float yaw;
        public final float pitch;
        public final float yawHead;

        public RotationData(float yaw, float pitch, float yawHead)
        {
            this.yaw = yaw;
            this.pitch = pitch;
            this.yawHead = yawHead;
        }
    }
}

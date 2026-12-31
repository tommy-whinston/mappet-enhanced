package mchorse.mappet.api.scripts.code.entities.ai.repeatingCommand;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.World;
import net.minecraft.world.PersistentState;
import net.minecraft.server.world.ServerWorld;
import mchorse.mappet.compat.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RepeatingCommandDataStorage extends PersistentState
{
    public static final String REPEATING_COMMAND_DATA_KEY = "mappet_repeating_command_data";

    private Map<UUID, List<RepeatingCommandData>> repeatingCommandDataMap = new HashMap<>();

    public RepeatingCommandDataStorage()
    {
    }

    public static RepeatingCommandDataStorage getRepeatingCommandDataStorage(World world)
    {
        if (!(world instanceof ServerWorld serverWorld)) throw new IllegalArgumentException("Repeating command data is server-side");
        return serverWorld.getPersistentStateManager().getOrCreate(RepeatingCommandDataStorage::fromNbt, RepeatingCommandDataStorage::new, REPEATING_COMMAND_DATA_KEY);
    }

    public void readFromNBT(NbtCompound nbt)
    {
        repeatingCommandDataMap.clear();

        NbtList repeatingCommandDataList = nbt.getList("repeatingCommandDataList", Constants.NBT.TAG_COMPOUND);

        for (int i = 0; i < repeatingCommandDataList.size(); i++)
        {
            NbtCompound repeatingCommandDataCompound = repeatingCommandDataList.getCompound(i);
            UUID entityId = UUID.fromString(repeatingCommandDataCompound.getString("entityId"));
            String command = repeatingCommandDataCompound.getString("command");
            int frequency = repeatingCommandDataCompound.getInt("frequency");

            repeatingCommandDataMap.computeIfAbsent(entityId, k -> new ArrayList<>()).add(new RepeatingCommandData(command, frequency));
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt)
    {
        NbtList repeatingCommandDataList = new NbtList();

        for (Map.Entry<UUID, List<RepeatingCommandData>> entry : repeatingCommandDataMap.entrySet())
        {
            for (RepeatingCommandData data : entry.getValue())
            {
                NbtCompound repeatingCommandDataCompound = new NbtCompound();

                repeatingCommandDataCompound.putString("entityId", entry.getKey().toString());
                repeatingCommandDataCompound.putString("command", data.command);
                repeatingCommandDataCompound.putInt("frequency", data.frequency);
                repeatingCommandDataList.add(repeatingCommandDataCompound);
            }
        }

        nbt.put("repeatingCommandDataList", repeatingCommandDataList);

        return nbt;
    }

    private static RepeatingCommandDataStorage fromNbt(NbtCompound nbt)
    {
        RepeatingCommandDataStorage storage = new RepeatingCommandDataStorage();
        storage.readFromNBT(nbt);
        return storage;
    }

    public void addRepeatingCommandData(UUID entityId, String command, int frequency)
    {
        List<RepeatingCommandData> commandDataList = repeatingCommandDataMap.computeIfAbsent(entityId, k -> new ArrayList<>());

        commandDataList.removeIf(data -> data.command.equals(command));
        commandDataList.add(new RepeatingCommandData(command, frequency));
        markDirty();
    }

    public void removeRepeatingCommandData(UUID entityId)
    {
        repeatingCommandDataMap.remove(entityId);
        markDirty();
    }

    public List<RepeatingCommandData> getRepeatingCommandData(UUID entityId)
    {
        return repeatingCommandDataMap.get(entityId);
    }

    public static class RepeatingCommandData
    {
        public final String command;

        public final int frequency;

        public RepeatingCommandData(String command, int frequency)
        {
            this.command = command;
            this.frequency = frequency;
        }
    }

    public void removeSpecificRepeatingCommandData(UUID entityId, String command)
    {
        List<RepeatingCommandData> commandDataList = repeatingCommandDataMap.get(entityId);

        if (commandDataList != null)
        {
            commandDataList.removeIf(data -> data.command.equals(command));

            if (commandDataList.isEmpty())
            {
                repeatingCommandDataMap.remove(entityId);
            }

            markDirty();
        }
    }
}

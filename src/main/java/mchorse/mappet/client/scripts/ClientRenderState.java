package mchorse.mappet.client.scripts;

import net.minecraft.nbt.NbtCompound;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Local client render state controlled by scripts. */
public final class ClientRenderState
{
    public static final NbtCompound CAMERA = new NbtCompound();
    public static final NbtCompound SHAKE = new NbtCompound();
    public static final Map<String, NbtCompound> HUDS = new HashMap<String, NbtCompound>();
    public static final Map<Integer, NbtCompound> ARMS = new HashMap<Integer, NbtCompound>();

    private static final List<ScheduledTask> TASKS = new ArrayList<ScheduledTask>();

    static
    {
        CAMERA.putBoolean("enabled", false);
        CAMERA.putFloat("yaw", 0);
        CAMERA.putFloat("pitch", 0);
        CAMERA.putFloat("roll", 0);
        CAMERA.putInt("renderWithEntity", -1);

        SHAKE.putBoolean("active", false);
        SHAKE.putDouble("angle", 0);
        SHAKE.putDouble("x", 0);
        SHAKE.putDouble("y", 0);
        SHAKE.putDouble("z", 0);
        SHAKE.putDouble("rotation", 0);
        SHAKE.putDouble("zoom", 0);
        SHAKE.putDouble("minus", 0);
        SHAKE.putDouble("plus", 0);
    }

    private ClientRenderState() {}

    public static void apply(String type, NbtCompound state)
    {
        if (state == null)
        {
            return;
        }

        if ("camera".equals(type))
        {
            CAMERA.copyFrom(state);
        }
        else if ("shake".equals(type))
        {
            SHAKE.copyFrom(state);
        }
        else if ("hud".equals(type))
        {
            String name = state.getString("name").toUpperCase();
            NbtCompound hud = HUDS.computeIfAbsent(name, (key) -> defaultHud());
            hud.copyFrom(state);
        }
        else if ("arm".equals(type))
        {
            int hand = state.getInt("hand");
            NbtCompound arm = ARMS.computeIfAbsent(hand, (key) -> defaultArm());
            arm.copyFrom(state);
        }
    }

    public static NbtCompound hud(String name)
    {
        return HUDS.computeIfAbsent(name.toUpperCase(), (key) -> defaultHud());
    }

    public static NbtCompound arm(int hand)
    {
        return ARMS.computeIfAbsent(hand, (key) -> defaultArm());
    }

    public static NbtCompound defaultHud()
    {
        NbtCompound tag = new NbtCompound();
        tag.putDouble("positionX", 0);
        tag.putDouble("positionY", 0);
        tag.putDouble("scaleX", 1);
        tag.putDouble("scaleY", 1);
        tag.putDouble("angle", 0);
        tag.putDouble("rotateX", 0);
        tag.putDouble("rotateY", 0);
        tag.putDouble("rotateZ", 0);
        tag.putBoolean("render", true);
        return tag;
    }

    public static NbtCompound defaultArm()
    {
        NbtCompound tag = new NbtCompound();
        tag.putDouble("positionX", 0);
        tag.putDouble("positionY", 0);
        tag.putDouble("positionZ", 0);
        tag.putDouble("angle", 0);
        tag.putDouble("rotateX", 0);
        tag.putDouble("rotateY", 0);
        tag.putDouble("rotateZ", 0);
        tag.putBoolean("render", true);
        return tag;
    }

    public static void schedule(int delay, Runnable task)
    {
        TASKS.add(new ScheduledTask(delay, task));
    }

    public static void tick()
    {
        for (int i = TASKS.size() - 1; i >= 0; i--)
        {
            ScheduledTask task = TASKS.get(i);

            if (task.delay <= 0)
            {
                TASKS.remove(i);
                task.task.run();
            }
            else
            {
                task.delay--;
            }
        }
    }

    /** Restores every local render override to its default state. */
    public static void reset()
    {
        CAMERA.remove("enabled");
        CAMERA.remove("yaw");
        CAMERA.remove("pitch");
        CAMERA.remove("roll");
        CAMERA.remove("renderWithEntity");
        CAMERA.putBoolean("enabled", false);
        CAMERA.putFloat("yaw", 0);
        CAMERA.putFloat("pitch", 0);
        CAMERA.putFloat("roll", 0);
        CAMERA.putInt("renderWithEntity", -1);

        SHAKE.remove("active");
        SHAKE.remove("angle");
        SHAKE.remove("x");
        SHAKE.remove("y");
        SHAKE.remove("z");
        SHAKE.remove("rotation");
        SHAKE.remove("zoom");
        SHAKE.remove("minus");
        SHAKE.remove("plus");
        SHAKE.putBoolean("active", false);
        SHAKE.putDouble("angle", 0);
        SHAKE.putDouble("x", 0);
        SHAKE.putDouble("y", 0);
        SHAKE.putDouble("z", 0);
        SHAKE.putDouble("rotation", 0);
        SHAKE.putDouble("zoom", 0);
        SHAKE.putDouble("minus", 0);
        SHAKE.putDouble("plus", 0);

        HUDS.clear();
        ARMS.clear();
        TASKS.clear();
    }

    private static class ScheduledTask
    {
        private int delay;
        private final Runnable task;

        private ScheduledTask(int delay, Runnable task)
        {
            this.delay = delay;
            this.task = task;
        }
    }
}

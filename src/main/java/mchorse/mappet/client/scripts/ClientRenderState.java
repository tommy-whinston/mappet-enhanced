package mchorse.mappet.client.scripts;

import mchorse.mclib.utils.Interpolation;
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

    private static boolean cameraAnimationActive;
    private static float cameraAnimElapsed;
    private static float cameraAnimDuration;
    private static float cameraAnimStartPitch;
    private static float cameraAnimStartYaw;
    private static float cameraAnimStartRoll;
    private static float cameraAnimEndPitch;
    private static float cameraAnimEndYaw;
    private static float cameraAnimEndRoll;
    private static Interpolation cameraAnimation;

    static
    {
        resetCameraDefaults(CAMERA);
        resetShakeDefaults(SHAKE);
    }

    private ClientRenderState() {}

    private static void resetCameraDefaults(NbtCompound tag)
    {
        tag.putBoolean("enabled", false);
        tag.putFloat("yaw", 0);
        tag.putFloat("pitch", 0);
        tag.putFloat("roll", 0);
        tag.putInt("renderWithEntity", -1);
        tag.putBoolean("positionSet", false);
        tag.putDouble("posX", 0);
        tag.putDouble("posY", 0);
        tag.putDouble("posZ", 0);
        tag.putBoolean("offsetSet", false);
        tag.putDouble("offsetX", 0);
        tag.putDouble("offsetY", 0);
        tag.putDouble("offsetZ", 0);
        tag.putString("fovMode", "none");
        tag.putDouble("fov", 70);
        tag.putDouble("fovModifier", 1);
    }

    private static void resetShakeDefaults(NbtCompound tag)
    {
        tag.putBoolean("active", false);
        tag.putDouble("angle", 0);
        tag.putDouble("x", 0);
        tag.putDouble("y", 0);
        tag.putDouble("z", 0);
        tag.putDouble("rotation", 0);
        tag.putDouble("zoom", 0);
        tag.putDouble("minus", 0);
        tag.putDouble("plus", 0);
        tag.putBoolean("timed", false);
        tag.putInt("duration", 0);
        tag.putInt("elapsed", 0);
        tag.putDouble("amplitude", 0);
        tag.putDouble("frequency", 0);
        tag.putDouble("decay", 1);
        tag.putDouble("offsetX", 0);
        tag.putDouble("offsetY", 0);
        tag.putDouble("offsetZ", 0);
    }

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

            if (!state.contains("timed"))
            {
                SHAKE.putBoolean("timed", false);
            }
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
        tickCameraAnimation();
        tickShake();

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

    /* Camera animation */

    public static void startCameraAnimation(Interpolation interpolation, int durationTicks,
        float startPitch, float startYaw, float startRoll,
        float endPitch, float endYaw, float endRoll)
    {
        cameraAnimation = interpolation;
        cameraAnimDuration = Math.max(1, durationTicks);
        cameraAnimElapsed = 0;
        cameraAnimStartPitch = startPitch;
        cameraAnimStartYaw = startYaw;
        cameraAnimStartRoll = startRoll;
        cameraAnimEndPitch = endPitch;
        cameraAnimEndYaw = endYaw;
        cameraAnimEndRoll = endRoll;
        cameraAnimationActive = true;
    }

    public static void stopCameraAnimation()
    {
        cameraAnimationActive = false;
        cameraAnimation = null;
    }

    public static boolean isCameraAnimating()
    {
        return cameraAnimationActive;
    }

    private static void tickCameraAnimation()
    {
        if (!cameraAnimationActive)
        {
            return;
        }

        cameraAnimElapsed += 1;

        if (cameraAnimElapsed >= cameraAnimDuration)
        {
            CAMERA.putFloat("pitch", cameraAnimEndPitch);
            CAMERA.putFloat("yaw", cameraAnimEndYaw);
            CAMERA.putFloat("roll", cameraAnimEndRoll);
            cameraAnimationActive = false;
            cameraAnimation = null;
        }
        else
        {
            applyCameraAnimation(0);
        }
    }

    public static void applyCameraAnimation(float tickDelta)
    {
        if (!cameraAnimationActive)
        {
            return;
        }

        float progress = Math.min(1f, (cameraAnimElapsed + tickDelta) / cameraAnimDuration);
        Interpolation interp = cameraAnimation == null ? Interpolation.LINEAR : cameraAnimation;

        CAMERA.putFloat("pitch", (float) interp.interpolate(cameraAnimStartPitch, cameraAnimEndPitch, progress));
        CAMERA.putFloat("yaw", (float) interp.interpolate(cameraAnimStartYaw, cameraAnimEndYaw, progress));
        CAMERA.putFloat("roll", (float) interp.interpolate(cameraAnimStartRoll, cameraAnimEndRoll, progress));
    }

    private static void tickShake()
    {
        if (SHAKE.getBoolean("active") && SHAKE.getBoolean("timed"))
        {
            int elapsed = SHAKE.getInt("elapsed") + 1;
            int duration = SHAKE.getInt("duration");

            SHAKE.putInt("elapsed", elapsed);

            if (duration > 0 && elapsed >= duration)
            {
                SHAKE.putBoolean("active", false);
                SHAKE.putBoolean("timed", false);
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
        CAMERA.remove("positionSet");
        CAMERA.remove("posX");
        CAMERA.remove("posY");
        CAMERA.remove("posZ");
        CAMERA.remove("offsetSet");
        CAMERA.remove("offsetX");
        CAMERA.remove("offsetY");
        CAMERA.remove("offsetZ");
        CAMERA.remove("fovMode");
        CAMERA.remove("fov");
        CAMERA.remove("fovModifier");
        resetCameraDefaults(CAMERA);

        SHAKE.remove("active");
        SHAKE.remove("angle");
        SHAKE.remove("x");
        SHAKE.remove("y");
        SHAKE.remove("z");
        SHAKE.remove("rotation");
        SHAKE.remove("zoom");
        SHAKE.remove("minus");
        SHAKE.remove("plus");
        SHAKE.remove("timed");
        SHAKE.remove("duration");
        SHAKE.remove("elapsed");
        SHAKE.remove("amplitude");
        SHAKE.remove("frequency");
        SHAKE.remove("decay");
        SHAKE.remove("offsetX");
        SHAKE.remove("offsetY");
        SHAKE.remove("offsetZ");
        resetShakeDefaults(SHAKE);

        stopCameraAnimation();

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

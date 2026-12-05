package mchorse.mappet.client;

import mchorse.mappet.api.huds.HUDStage;
import mchorse.mappet.client.morphs.WorldMorph;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public final class RenderingHandler
{
    public static HUDStage stage = new HUDStage(false);
    public static HUDStage currentStage;
    public static final List<WorldMorph> worldMorphs = new ArrayList<>();

    private RenderingHandler() {}

    public static void register()
    {
        ClientTickEvents.END_CLIENT_TICK.register(client -> update());
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            HUDStage active = currentStage == null ? stage : currentStage;
            active.render(client.getWindow(), tickDelta);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (context.consumers() == null) return;
            for (WorldMorph morph : worldMorphs)
            {
                morph.render(context.matrixStack(), context.consumers(), context.tickDelta());
            }
        });
    }

    public static void update()
    {
        HUDStage active = currentStage == null ? stage : currentStage;
        active.update(active == stage);
        worldMorphs.removeIf(WorldMorph::update);
    }

    public static void reset()
    {
        stage.reset();
        currentStage = null;
        worldMorphs.clear();
    }
}

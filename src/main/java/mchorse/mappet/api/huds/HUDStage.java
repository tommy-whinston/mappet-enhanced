package mchorse.mappet.api.huds;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import mchorse.mappet.compat.client.LegacyGlStateManager;
import mchorse.mappet.compat.client.LegacyOpenGlHelper;
import net.minecraft.client.render.DiffuseLighting;
import com.mojang.blaze3d.systems.VertexSorter;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class HUDStage
{
    public Map<String, HUDScene> scenes = new LinkedHashMap<String, HUDScene>();

    private List<HUDMorph> renderOrtho = new ArrayList<HUDMorph>();
    private List<HUDMorph> renderPerpsective = new ArrayList<HUDMorph>();
    private boolean ignoreF1;

    public HUDStage(boolean ignoreF1)
    {
        this.ignoreF1 = ignoreF1;
    }

    public void reset()
    {
        this.scenes.clear();
    }

    public void update(boolean allowExpiring)
    {
        this.scenes.values().removeIf((scene) -> scene.update(allowExpiring));
    }

    public void render(Window resolution, float partialTicks)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        this.enableGLStates();

        int w = resolution.getScaledWidth();
        int h = resolution.getScaledHeight();
        int fbW = resolution.getFramebufferWidth();
        int fbH = resolution.getFramebufferHeight();
        float lastX = LegacyOpenGlHelper.lastBrightnessX;
        float lastY = LegacyOpenGlHelper.lastBrightnessY;

        /* Changing projection mode to perspective. In order for this to
         * work, depth buffer must also be cleared. Thanks to Gegy for
         * pointing this out (depth buffer)! */
        LegacyGlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);

        /* Every scene is rendered into its own virtual canvas and then fitted
         * into the real window. Window resizes and fullscreen then only scale
         * the whole HUD instead of moving 2D and 3D morphs around. */
        for (HUDScene scene : this.scenes.values())
        {
            if (mc.options.hudHidden && scene.hide && !this.ignoreF1)
            {
                continue;
            }

            if (scene.referenceHeight <= 0)
            {
                scene.referenceHeight = h;
            }

            if (scene.referenceWidth <= 0)
            {
                scene.referenceWidth = Math.max(1, Math.round(scene.referenceHeight * (w / (float) h)));
            }

            float scale = Math.min(fbW / (float) scene.referenceWidth, fbH / (float) scene.referenceHeight);
            int vw = Math.max(1, Math.round(scene.referenceWidth * scale));
            int vh = Math.max(1, Math.round(scene.referenceHeight * scale));
            int vx = (fbW - vw) / 2;
            int vy = (fbH - vh) / 2;

            LegacyGlStateManager.viewport(vx, vy, vw, vh);

            /* 3D morphs */
            LegacyGlStateManager.pushMatrix();
            LegacyGlStateManager.loadIdentity();
            LegacyGlStateManager.translate(0, -1, -2);

            RenderSystem.setProjectionMatrix(new Matrix4f().setPerspective((float) Math.toRadians(scene.fov), (float) scene.referenceWidth / (float) scene.referenceHeight, 0.05F, 1000F), VertexSorter.BY_DISTANCE);

            this.renderPerpsective.clear();

            for (HUDMorph morph : scene.morphs)
            {
                if (!morph.ortho)
                {
                    this.renderPerpsective.add(morph);
                }
            }

            this.renderPerpsective.sort(this::depthSort);

            for (HUDMorph morph : this.renderPerpsective)
            {
                LegacyOpenGlHelper.setLightmapTextureCoords(LegacyOpenGlHelper.lightmapTexUnit, 240, 240);

                morph.render(scene.referenceWidth, scene.referenceHeight, partialTicks);
            }

            LegacyGlStateManager.popMatrix();

            /* 2D morphs */
            this.setOrthoProjection(scene.referenceWidth, scene.referenceHeight, true);

            LegacyGlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);

            this.renderOrtho.clear();

            for (HUDMorph morph : scene.morphs)
            {
                if (morph.ortho)
                {
                    this.renderOrtho.add(morph);
                }
            }

            this.renderOrtho.sort(this::depthSort);

            for (HUDMorph morph : this.renderOrtho)
            {
                LegacyOpenGlHelper.setLightmapTextureCoords(LegacyOpenGlHelper.lightmapTexUnit, 240, 240);

                morph.render(scene.referenceWidth, scene.referenceHeight, partialTicks);
            }
        }

        this.disableGLStates();
        this.setupOrtho(mc, w, h, false);

        LegacyOpenGlHelper.setLightmapTextureCoords(LegacyOpenGlHelper.lightmapTexUnit, lastX, lastY);
    }

    private int depthSort(HUDMorph a, HUDMorph b)
    {
        float diff = a.translate.z - b.translate.z;

        if (diff == 0)
        {
            return 0;
        }

        return diff < 0 ? -1 : 1;
    }

    private void setupOrtho(MinecraftClient mc, float w, float h, boolean flip)
    {
        /* Return back to orthographic projection */
        Window window = mc.getWindow();
        LegacyGlStateManager.viewport(0, 0, window.getFramebufferWidth(), window.getFramebufferHeight());
        this.setOrthoProjection(w, h, flip);
    }

    private void setOrthoProjection(float w, float h, boolean flip)
    {
        if (flip)
        {
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, w, 0, h, 1000, 3000000), VertexSorter.BY_Z);
        }
        else
        {
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, w, h, 0, 1000, 3000000), VertexSorter.BY_Z);
        }
    }

    private void enableGLStates()
    {
        /* Enable rendering states */
        DiffuseLighting.enableGuiDepthLighting();
        LegacyGlStateManager.enableAlpha();
        LegacyGlStateManager.enableRescaleNormal();
        LegacyGlStateManager.enableDepth();
        LegacyGlStateManager.disableCull();
        LegacyGlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void disableGLStates()
    {
        /* Disable rendering states */
        LegacyGlStateManager.enableCull();
        LegacyGlStateManager.disableDepth();
        LegacyGlStateManager.disableRescaleNormal();
        LegacyGlStateManager.disableAlpha();
        DiffuseLighting.disableGuiDepthLighting();

        LegacyGlStateManager.setActiveTexture(LegacyOpenGlHelper.lightmapTexUnit);
        LegacyGlStateManager.disableTexture2D();
        LegacyGlStateManager.setActiveTexture(LegacyOpenGlHelper.defaultTexUnit);
    }
}

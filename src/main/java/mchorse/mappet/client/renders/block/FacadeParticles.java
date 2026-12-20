package mchorse.mappet.client.renders.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Particle texture sheets for direct facade textures which are not part of
 * the vanilla particle or block atlases.
 */
public final class FacadeParticles
{
    private static final Map<Identifier, ParticleTextureSheet> SHEETS = new ConcurrentHashMap<>();

    private FacadeParticles() {}

    public static ParticleTextureSheet sheet(Identifier texture)
    {
        ParticleTextureSheet sheet = SHEETS.computeIfAbsent(texture, FacadeTextureSheet::new);
        MinecraftClient client = MinecraftClient.getInstance();

        if (client != null && client.particleManager instanceof FacadeParticleSheetAdder adder)
        {
            adder.mappet$addParticleSheet(sheet);
        }

        return sheet;
    }

    private static final class FacadeTextureSheet implements ParticleTextureSheet
    {
        private final Identifier texture;

        private FacadeTextureSheet(Identifier texture)
        {
            this.texture = texture;
        }

        @Override
        public void begin(BufferBuilder buffer, TextureManager textureManager)
        {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(true);
            RenderSystem.setShader((Supplier<ShaderProgram>) GameRenderer::getParticleProgram);
            RenderSystem.setShaderTexture(0, this.texture);
            buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR_LIGHT);
        }

        @Override
        public void draw(Tessellator tessellator)
        {
            tessellator.draw();
        }

        @Override
        public String toString()
        {
            return "MAPPET_FACADE_SHEET_" + this.texture;
        }
    }
}

package mchorse.mappet.api.huds;

import mchorse.mclib.utils.DummyEntity;
import mchorse.mclib.utils.NBTUtils;
import mchorse.mclib.utils.TextUtils;
import mchorse.metamorph.api.Morph;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.render.MorphRenderPipeline;
import mchorse.vanilla_pack.morphs.LabelMorph;
import mchorse.vanilla_pack.render.LabelMorphRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.text.Text;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mappet.compat.client.LegacyGlStateManager;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.entity.EntityType;
import mchorse.mappet.compat.INBTSerializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import javax.vecmath.Vector3f;

public class HUDMorph implements INBTSerializable<NbtCompound>
{
    public Morph morph = new Morph();
    public int expire;
    public boolean expireOverride;
    public boolean followGuiScale;
    public boolean followGuiScaleOverride;
    public int referenceGuiScale;
    public Vector3f translate = new Vector3f();
    public Vector3f scale = new Vector3f(1, 1, 1);
    public Vector3f rotate = new Vector3f();

    @Environment(EnvType.CLIENT)
    private DummyEntity entity;

    private int tick;

    @Environment(EnvType.CLIENT)
    public DummyEntity getEntity()
    {
        if (this.entity == null)
        {
            this.entity = new DummyEntity(EntityType.PLAYER, MinecraftClient.getInstance().world);
            this.entity.setYaw(0.0F);
            this.entity.prevYaw = 0.0F;
            this.entity.setPitch(0.0F);
            this.entity.prevPitch = 0.0F;
            this.entity.setHeadYaw(0.0F);
            this.entity.prevHeadYaw = 0.0F;
            this.entity.bodyYaw = 0.0F;
            this.entity.prevBodyYaw = 0.0F;
            this.entity.setOnGround(true);
        }

        return this.entity;
    }

    @Environment(EnvType.CLIENT)
    public void render(float partialTicks, float fov, float aspect, boolean globalFollowGuiScale, int globalReferenceGuiScale, float globalScale, Vector3f globalOffset)
    {
        if (this.morph.isEmpty())
        {
            return;
        }

        float baseX = this.translate.x + globalOffset.x;
        float baseY = this.translate.y + globalOffset.y;
        float baseZ = this.translate.z + globalOffset.z;
        float sx = this.scale.x;
        float sy = this.scale.y;
        float sz = this.scale.z;
        float rx = this.rotate.x;
        float ry = this.rotate.y;
        float rz = this.rotate.z;

        float guiScale = 1F;
        boolean follow = this.followGuiScaleOverride ? this.followGuiScale : globalFollowGuiScale;
        int reference = this.followGuiScaleOverride ? this.referenceGuiScale : globalReferenceGuiScale;

        if (follow && reference > 0)
        {
            guiScale = (float) MinecraftClient.getInstance().getWindow().getScaleFactor() / (float) reference;
        }

        float scaleMultiplier = globalScale * guiScale;

        /* When the scale changes, keep the morph anchored to the screen edge
         * or corner it was authored at, so it grows inward instead of moving
         * off-screen. */
        float[] translation = this.anchorToAuthoredCorner(baseX, baseY, baseZ, sx, sy, sz, rx, ry, rz, fov, aspect, scaleMultiplier);
        float tx = translation[0];
        float ty = translation[1];

        LegacyGlStateManager.pushMatrix();
        LegacyGlStateManager.translate(tx, ty, baseZ);
        LegacyGlStateManager.rotate(rz, 0, 0, 1);
        LegacyGlStateManager.rotate(ry, 0, 1, 0);
        LegacyGlStateManager.rotate(rx, 1, 0, 0);
        LegacyGlStateManager.scale(sx * scaleMultiplier, sy * scaleMultiplier, sz * scaleMultiplier);

        /* Blockbuster/Metamorph 1.20 only renders morphs through an active
         * MorphRenderContext. The legacy direct render call silently does
         * nothing, which made every Mappet HUD invisible. */
        VertexConsumerProvider.Immediate consumers = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
        MorphRenderPipeline.drawEntity(this.morph.get(), this.getEntity(), RenderSystem.getModelViewStack(), consumers, LightmapTextureManager.MAX_LIGHT_COORDINATE, partialTicks);
        consumers.draw();

        LegacyGlStateManager.popMatrix();
    }

    /**
     * Returns the morph's visual bounds in model space: minX, minY, minZ,
     * maxX, maxY, maxZ. Null means the bounds are unknown.
     */
    @Environment(EnvType.CLIENT)
    private float[] getBounds()
    {
        AbstractMorph morph = this.morph.get();

        if (morph instanceof LabelMorph)
        {
            LabelMorph label = (LabelMorph) morph;
            String text = TextUtils.processColoredText(label.label == null ? "" : label.label);

            if (text.isEmpty())
            {
                return null;
            }

            MinecraftClient mc = MinecraftClient.getInstance();
            TextRenderer font = mc.textRenderer;
            int width;
            int height;

            if (label.max > 0)
            {
                width = LabelMorphRenderer.wrapWidth(font, text, label.max);
                height = LabelMorphRenderer.blockHeight(font.wrapLines(Text.literal(text), label.max).size(), 9);
            }
            else
            {
                width = font.getWidth(text);
                height = 9;
            }

            float w = width / 48F;
            float h = height / 48F;

            return new float[] {
                -w * label.anchorX, -h * (1F - label.anchorY), 0F,
                w * (1F - label.anchorX), h * label.anchorY, 0F
            };
        }

        float w = morph.getWidth(this.getEntity());
        float h = morph.getHeight(this.getEntity());

        if (w <= 0 || h <= 0)
        {
            return null;
        }

        return new float[] {-w / 2F, 0F, -w / 2F, w / 2F, h, w / 2F};
    }

    @Environment(EnvType.CLIENT)
    private float[] projectBounds(float[] bounds, float tx, float ty, float tz, float sx, float sy, float sz, float rx, float ry, float rz, Matrix4f projection)
    {
        Matrix4f model = new Matrix4f()
            .translate(tx, ty, tz)
            .rotateZ((float) Math.toRadians(rz))
            .rotateY((float) Math.toRadians(ry))
            .rotateX((float) Math.toRadians(rx))
            .scale(sx, sy, sz);
        Matrix4f view = new Matrix4f().translate(0F, -1F, -2F).mul(model);
        Matrix4f mvp = new Matrix4f(projection).mul(view);
        float minX = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY;
        float maxY = Float.NEGATIVE_INFINITY;

        for (int corner = 0; corner < 8; corner++)
        {
            Vector4f point = new Vector4f(
                (corner & 1) == 0 ? bounds[0] : bounds[3],
                (corner & 2) == 0 ? bounds[1] : bounds[4],
                (corner & 4) == 0 ? bounds[2] : bounds[5],
                1F
            ).mul(mvp);

            if (point.w <= 0.0001F)
            {
                return null;
            }

            float x = point.x / point.w;
            float y = point.y / point.w;

            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
        }

        return new float[] {minX, maxX, minY, maxY};
    }

    @Environment(EnvType.CLIENT)
    private float[] anchorToAuthoredCorner(float tx, float ty, float tz, float sx, float sy, float sz, float rx, float ry, float rz, float fov, float aspect, float scaleMultiplier)
    {
        if (scaleMultiplier == 1F)
        {
            return new float[] {tx, ty};
        }

        float[] bounds = this.getBounds();

        if (bounds == null)
        {
            return new float[] {tx, ty};
        }

        Matrix4f projection = new Matrix4f().setPerspective((float) Math.toRadians(fov), aspect, 0.05F, 1000F);
        float p00 = projection.m00();
        float p11 = projection.m11();
        float distance = 2F - tz;

        if (p00 == 0F || p11 == 0F || distance <= 0.05F)
        {
            return new float[] {tx, ty};
        }

        float[] authored = this.projectBounds(bounds, tx, ty, tz, sx, sy, sz, rx, ry, rz, projection);
        float[] scaled = this.projectBounds(bounds, tx, ty, tz, sx * scaleMultiplier, sy * scaleMultiplier, sz * scaleMultiplier, rx, ry, rz, projection);

        if (authored == null || scaled == null)
        {
            return new float[] {tx, ty};
        }

        float anchorX;
        float currentX;

        if (authored[0] < 0F && authored[1] > 0F)
        {
            anchorX = (authored[0] + authored[1]) / 2F;
            currentX = (scaled[0] + scaled[1]) / 2F;
        }
        else if (authored[1] <= 0F)
        {
            anchorX = authored[0];
            currentX = scaled[0];
        }
        else
        {
            anchorX = authored[1];
            currentX = scaled[1];
        }

        float anchorY;
        float currentY;

        if (authored[2] < 0F && authored[3] > 0F)
        {
            anchorY = (authored[2] + authored[3]) / 2F;
            currentY = (scaled[2] + scaled[3]) / 2F;
        }
        else if (authored[3] <= 0F)
        {
            anchorY = authored[2];
            currentY = scaled[2];
        }
        else
        {
            anchorY = authored[3];
            currentY = scaled[3];
        }

        tx += (anchorX - currentX) * distance / p00;
        ty += (anchorY - currentY) * distance / p11;

        return new float[] {tx, ty};
    }

    @Environment(EnvType.CLIENT)
    public boolean update(boolean allowExpiring, int globalExpire)
    {
        DummyEntity entity = this.getEntity();

        if (!this.morph.isEmpty())
        {
            this.morph.get().update(entity);
        }

        entity.age += 1;
        this.tick += 1;

        if (!allowExpiring)
        {
            return false;
        }

        int expire = this.expireOverride ? this.expire : globalExpire;

        return expire > 0 && this.tick >= expire;
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();
        NbtCompound morph = this.morph.toNBT();

        if (morph != null)
        {
            tag.put("Morph", morph);
        }

        tag.putInt("Expire", this.expire);

        if (this.expireOverride)
        {
            tag.putBoolean("ExpireOverride", true);
        }

        if (this.followGuiScale)
        {
            tag.putBoolean("FollowGuiScale", true);
            tag.putInt("ReferenceGuiScale", this.referenceGuiScale);
        }

        if (this.followGuiScaleOverride)
        {
            tag.putBoolean("FollowGuiScaleOverride", true);
        }

        if (this.translate.x != 0 || this.translate.y != 0 || this.translate.z != 0)
        {
            tag.put("Translate", NBTUtils.writeFloatList(new NbtList(), this.translate));
        }

        if (this.scale.x != 1 || this.scale.y != 1 || this.scale.z != 1)
        {
            tag.put("Scale", NBTUtils.writeFloatList(new NbtList(), this.scale));
        }

        if (this.rotate.x != 0 || this.rotate.y != 0 || this.rotate.z != 0)
        {
            tag.put("Rotate", NBTUtils.writeFloatList(new NbtList(), this.rotate));
        }

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        if (tag.contains("Morph"))
        {
            this.morph.fromNBT(tag.getCompound("Morph"));
        }

        this.expire = tag.getInt("Expire");
        this.expireOverride = tag.getBoolean("ExpireOverride") || this.expire > 0;
        this.followGuiScale = tag.getBoolean("FollowGuiScale");
        this.followGuiScaleOverride = tag.getBoolean("FollowGuiScaleOverride") || tag.getInt("ReferenceGuiScale") > 0;
        this.referenceGuiScale = tag.getInt("ReferenceGuiScale");

        NBTUtils.readFloatList(tag.getList("Translate", 5), this.translate);
        NBTUtils.readFloatList(tag.getList("Scale", 5), this.scale);
        NBTUtils.readFloatList(tag.getList("Rotate", 5), this.rotate);
    }

    private void updateFrom(HUDMorph other)
    {
        this.morph = other.morph;
        this.expire = other.expire;
        this.expireOverride = other.expireOverride;
        this.followGuiScale = other.followGuiScale;
        this.followGuiScaleOverride = other.followGuiScaleOverride;
        this.referenceGuiScale = other.referenceGuiScale;
        this.translate.set(other.translate);
        this.scale.set(other.scale);
        this.rotate.set(other.rotate);
    }

    public HUDMorph copy()
    {
        HUDMorph copy = new HUDMorph();
        copy.updateFrom(this);
        return copy;
    }
}

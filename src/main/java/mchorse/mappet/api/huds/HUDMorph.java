package mchorse.mappet.api.huds;

import mchorse.mclib.utils.DummyEntity;
import mchorse.mclib.utils.NBTUtils;
import mchorse.metamorph.api.Morph;
import mchorse.metamorph.client.render.MorphRenderPipeline;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.mappet.compat.client.LegacyGlStateManager;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.entity.EntityType;
import mchorse.mappet.compat.INBTSerializable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import javax.vecmath.Vector3f;

public class HUDMorph implements INBTSerializable<NbtCompound>
{
    public Morph morph = new Morph();
    public boolean ortho = true;
    public float orthoX;
    public float orthoY;
    public int expire;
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
    public void render(float width, float height, float partialTicks)
    {
        if (this.morph.isEmpty())
        {
            return;
        }

        float tx = this.translate.x;
        float ty = this.translate.y;
        float tz = this.translate.z;
        float sx = this.scale.x;
        float sy = this.scale.y;
        float sz = this.scale.z;
        float rx = this.rotate.x;
        float ry = this.rotate.y;
        float rz = this.rotate.z;

        if (this.ortho)
        {
            tx = width * this.orthoX + tx;
            ty = height * this.orthoY + ty;
        }

        LegacyGlStateManager.pushMatrix();
        LegacyGlStateManager.translate(tx, ty, tz);
        LegacyGlStateManager.rotate(rz, 0, 0, 1);
        LegacyGlStateManager.rotate(ry, 0, 1, 0);
        LegacyGlStateManager.rotate(rx, 1, 0, 0);
        LegacyGlStateManager.scale(sx, sy, sz);

        /* Blockbuster/Metamorph 1.20 only renders morphs through an active
         * MorphRenderContext. The legacy direct render call silently does
         * nothing, which made every Mappet HUD invisible. */
        VertexConsumerProvider.Immediate consumers = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
        MorphRenderPipeline.drawEntity(this.morph.get(), this.getEntity(), RenderSystem.getModelViewStack(), consumers, LightmapTextureManager.MAX_LIGHT_COORDINATE, partialTicks);
        consumers.draw();

        LegacyGlStateManager.popMatrix();
    }

    @Environment(EnvType.CLIENT)
    public boolean update(boolean allowExpiring)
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

        return this.expire > 0 && this.tick >= this.expire;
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

        tag.putBoolean("Ortho", this.ortho);
        tag.putFloat("OrthoX", this.orthoX);
        tag.putFloat("OrthoY", this.orthoY);
        tag.putInt("Expire", this.expire);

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

        this.ortho = tag.getBoolean("Ortho");
        this.orthoX = tag.getFloat("OrthoX");
        this.orthoY = tag.getFloat("OrthoY");
        this.expire = tag.getInt("Expire");

        /* Labels are screen text; keep old HUD labels in 2D mode so window
         * resizes and fullscreen do not move them into perspective space. */
        if (!this.ortho && this.morph.get() != null && "label".equals(this.morph.get().name))
        {
            this.ortho = true;
        }

        NBTUtils.readFloatList(tag.getList("Translate", 5), this.translate);
        NBTUtils.readFloatList(tag.getList("Scale", 5), this.scale);
        NBTUtils.readFloatList(tag.getList("Rotate", 5), this.rotate);
    }

    private void updateFrom(HUDMorph other)
    {
        this.morph = other.morph;
        this.ortho = other.ortho;
        this.orthoX = other.orthoX;
        this.orthoY = other.orthoY;
        this.expire = other.expire;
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

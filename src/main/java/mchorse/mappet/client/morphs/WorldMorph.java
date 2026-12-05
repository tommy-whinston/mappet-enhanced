package mchorse.mappet.client.morphs;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.IMessage;
import mchorse.mclib.utils.DummyEntity;
import mchorse.mclib.utils.Interpolations;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.render.MorphRenderPipeline;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.LightType;
import net.minecraft.network.PacketByteBuf;

public class WorldMorph implements IMessage
{
    public AbstractMorph morph;
    public double x, y, z;
    public float yaw, pitch;
    public Entity entity;
    public int expiration;
    public boolean rotate;
    private int entityId = -1;
    private DummyEntity dummy;

    @Environment(EnvType.CLIENT)
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, float tickDelta)
    {
        Entity camera = MinecraftClient.getInstance().getCameraEntity();
        LivingEntity dummy = this.getDummy();

        if (camera == null || dummy == null || this.morph == null)
        {
            return;
        }

        double rx = Interpolations.lerp(dummy.prevX, dummy.getX(), tickDelta) - Interpolations.lerp(camera.prevX, camera.getX(), tickDelta);
        double ry = Interpolations.lerp(dummy.prevY, dummy.getY(), tickDelta) - Interpolations.lerp(camera.prevY, camera.getY(), tickDelta);
        double rz = Interpolations.lerp(dummy.prevZ, dummy.getZ(), tickDelta) - Interpolations.lerp(camera.prevZ, camera.getZ(), tickDelta);
        int block = dummy.getWorld().getLightLevel(LightType.BLOCK, dummy.getBlockPos());
        int sky = dummy.getWorld().getLightLevel(LightType.SKY, dummy.getBlockPos());

        matrices.push();
        matrices.translate(rx, ry, rz);
        MorphRenderPipeline.drawEntity(this.morph, dummy, matrices, consumers, LightmapTextureManager.pack(block, sky), tickDelta);
        matrices.pop();
    }

    @Environment(EnvType.CLIENT)
    public boolean update()
    {
        LivingEntity dummy = this.getDummy();

        if (dummy == null || this.morph == null)
        {
            return true;
        }

        this.morph.update(dummy);
        dummy.age++;
        return dummy.age > this.expiration;
    }

    @Environment(EnvType.CLIENT)
    private LivingEntity getDummy()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world == null)
        {
            return null;
        }

        if (this.dummy == null)
        {
            this.dummy = new DummyEntity(EntityType.PLAYER, mc.world);
        }

        Entity attached = this.getEntity();
        double px = attached == null ? this.x : attached.getX() + this.x;
        double py = attached == null ? this.y : attached.getY() + this.y;
        double pz = attached == null ? this.z : attached.getZ() + this.z;
        this.dummy.setPosition(px, py, pz);
        this.dummy.prevX = attached == null || attached.isRemoved() ? px : attached.prevX + this.x;
        this.dummy.prevY = attached == null || attached.isRemoved() ? py : attached.prevY + this.y;
        this.dummy.prevZ = attached == null || attached.isRemoved() ? pz : attached.prevZ + this.z;

        float currentYaw = this.yaw + (attached != null && this.rotate ? attached.getYaw() : 0F);
        float currentPitch = this.pitch + (attached != null && this.rotate ? attached.getPitch() : 0F);
        this.dummy.setYaw(currentYaw);
        this.dummy.setPitch(currentPitch);
        this.dummy.prevYaw = this.yaw + (attached != null && this.rotate ? attached.prevYaw : 0F);
        this.dummy.prevPitch = this.pitch + (attached != null && this.rotate ? attached.prevPitch : 0F);

        if (attached instanceof LivingEntity living && this.rotate)
        {
            this.dummy.setHeadYaw(living.getHeadYaw() + this.yaw);
            this.dummy.prevHeadYaw = living.prevHeadYaw + this.yaw;
            this.dummy.bodyYaw = living.bodyYaw + this.yaw;
            this.dummy.prevBodyYaw = living.prevBodyYaw + this.yaw;
        }
        else
        {
            this.dummy.setHeadYaw(currentYaw);
            this.dummy.prevHeadYaw = this.dummy.prevYaw;
            this.dummy.bodyYaw = currentYaw;
            this.dummy.prevBodyYaw = this.dummy.prevYaw;
        }

        return this.dummy;
    }

    @Environment(EnvType.CLIENT)
    private Entity getEntity()
    {
        if (this.entityId >= 0 && this.entity == null && MinecraftClient.getInstance().world != null)
        {
            this.entity = MinecraftClient.getInstance().world.getEntityById(this.entityId);
        }

        return this.entity;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.morph = MorphUtils.morphFromBuf(new PacketByteBuf(buf));
        this.x = buf.readDouble(); this.y = buf.readDouble(); this.z = buf.readDouble();
        this.yaw = buf.readFloat(); this.pitch = buf.readFloat(); this.expiration = buf.readInt();
        this.rotate = buf.readBoolean(); this.entityId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        MorphUtils.morphToBuf(new PacketByteBuf(buf), this.morph);
        buf.writeDouble(this.x); buf.writeDouble(this.y); buf.writeDouble(this.z);
        buf.writeFloat(this.yaw); buf.writeFloat(this.pitch); buf.writeInt(this.expiration);
        buf.writeBoolean(this.rotate); buf.writeInt(this.entity == null ? -1 : this.entity.getId());
    }
}

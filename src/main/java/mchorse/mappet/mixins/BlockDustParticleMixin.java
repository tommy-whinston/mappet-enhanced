package mchorse.mappet.mixins;

import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.blocks.IFacadeBlock;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.client.renders.block.FacadeParticleContext;
import mchorse.mappet.client.renders.block.FacadeParticles;
import mchorse.mappet.tile.TileFacade;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.BlockDustParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.shape.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla block crumb particles resolve their sprite through the fallback
 * block model, which has no position and points at the plain facade texture.
 * This injection swaps the particle to the face painted on the facade block
 * under the particle: either its atlas sprite, or a custom direct texture
 * rendered through a per-texture particle sheet. The face is chosen from the
 * actual shape bounds so corners and partial forms use the right material.
 */
@Mixin(BlockDustParticle.class)
public abstract class BlockDustParticleMixin
{
    @Shadow
    @Final
    private float sampleU;

    @Shadow
    @Final
    private float sampleV;

    @Unique
    private Identifier mappet$customTexture;

    @Inject(
        method = "<init>(Lnet/minecraft/client/world/ClientWorld;DDDDDDLnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;)V",
        at = @At("TAIL")
    )
    private void mappet$facadeParticles(ClientWorld world, double x, double y, double z,
        double velocityX, double velocityY, double velocityZ, BlockState state, BlockPos pos, CallbackInfo ci)
    {
        if (state.getBlock() instanceof BlockCustom customBlock)
        {
            this.mappet$customBlockParticles(world, state, pos, customBlock, x, y, z);
            return;
        }

        if (!(state.getBlock() instanceof IFacadeBlock) && !state.isAir())
        {
            return;
        }

        TileFacade tile = null;
        Direction face = null;
        BlockPos sprintLanding = FacadeParticleContext.getSprintLanding();

        /*
         * Sprint particles use the landing block state, but their offset spawn
         * position can land in a neighboring column. Resolve them through the
         * actual landing block and always sample its top face.
         */
        if (sprintLanding != null
            && state.getBlock() instanceof IFacadeBlock
            && world.getBlockState(sprintLanding).equals(state)
            && world.getBlockEntity(sprintLanding) instanceof TileFacade sprintTile)
        {
            tile = sprintTile;
            face = Direction.UP;
        }
        else
        {
            tile = this.mappet$findFacade(world, pos, state, x, y, z);

            if (tile != null)
            {
                face = this.mappet$findFace(world, tile, x, y, z);
            }
        }

        if (tile == null)
        {
            return;
        }

        FacadeBakedModel.FacadeParticle particle = FacadeBakedModel.getFacadeParticle(tile, face);

        if (particle == null)
        {
            return;
        }

        if (particle.texture() != null)
        {
            this.mappet$customTexture = particle.texture();
        }
        else
        {
            ((SpriteBillboardParticleAccessor) (Object) this).setSprite(particle.sprite());
        }

        this.mappet$applyFacadeTint(particle.tint());
    }

    /** Uses the broken custom block's face material/texture instead of the model particle sprite. */
    private void mappet$customBlockParticles(ClientWorld world, BlockState state, BlockPos pos, BlockCustom block,
        double x, double y, double z)
    {
        Direction face = this.mappet$findShapeFace(world, pos, state, x, y, z);
        FacadeBakedModel.FacadeParticle particle = FacadeBakedModel.getCustomBlockParticle(block, face, world, pos);

        if (particle == null)
        {
            return;
        }

        if (particle.texture() != null)
        {
            this.mappet$customTexture = particle.texture();
        }
        else if (particle.sprite() != null)
        {
            ((SpriteBillboardParticleAccessor) (Object) this).setSprite(particle.sprite());
        }

        this.mappet$applyFacadeTint(particle.tint());
    }

    @Inject(method = "getType", at = @At("HEAD"), cancellable = true)
    private void mappet$facadeParticleType(CallbackInfoReturnable<ParticleTextureSheet> cir)
    {
        if (this.mappet$customTexture != null)
        {
            cir.setReturnValue(FacadeParticles.sheet(this.mappet$customTexture));
        }
    }

    @Inject(method = "getMinU", at = @At("HEAD"), cancellable = true)
    private void mappet$facadeMinU(CallbackInfoReturnable<Float> cir)
    {
        if (this.mappet$customTexture != null)
        {
            cir.setReturnValue((this.sampleU + 1F) / 4F);
        }
    }

    @Inject(method = "getMaxU", at = @At("HEAD"), cancellable = true)
    private void mappet$facadeMaxU(CallbackInfoReturnable<Float> cir)
    {
        if (this.mappet$customTexture != null)
        {
            cir.setReturnValue(this.sampleU / 4F);
        }
    }

    @Inject(method = "getMinV", at = @At("HEAD"), cancellable = true)
    private void mappet$facadeMinV(CallbackInfoReturnable<Float> cir)
    {
        if (this.mappet$customTexture != null)
        {
            cir.setReturnValue((this.sampleV + 1F) / 4F);
        }
    }

    @Inject(method = "getMaxV", at = @At("HEAD"), cancellable = true)
    private void mappet$facadeMaxV(CallbackInfoReturnable<Float> cir)
    {
        if (this.mappet$customTexture != null)
        {
            cir.setReturnValue(this.sampleV / 4F);
        }
    }

    /** Matches vanilla block crumb brightness while applying the face's biome/block tint. */
    private void mappet$applyFacadeTint(int tint)
    {
        float shade = 0.6F;

        if (tint == -1)
        {
            ((Particle) (Object) this).setColor(shade, shade, shade);
            return;
        }

        float red = shade * ((tint >> 16) & 0xFF) / 255F;
        float green = shade * ((tint >> 8) & 0xFF) / 255F;
        float blue = shade * (tint & 0xFF) / 255F;

        ((Particle) (Object) this).setColor(red, green, blue);
    }

    /**
     * Finds the facade block the particle belongs to. Sprint particles at a
     * block edge are clamped to the boundary, so their floored position can be
     * the neighbouring column; only candidates whose horizontal bounds contain
     * the particle are considered and exact boundary ties prefer the lower
     * column, which is the block the particle was clamped against.
     */
    private TileFacade mappet$findFacade(ClientWorld world, BlockPos pos, BlockState state, double x, double y, double z)
    {
        boolean air = state.isAir();

        /* Break particles carry the exact block position, so skip the neighbourhood scan. */
        if (!air && world.getBlockState(pos).equals(state)
            && world.getBlockEntity(pos) instanceof TileFacade exact)
        {
            return exact;
        }

        BlockPos anchor = air ? pos.down() : pos;
        TileFacade best = null;
        double bestDistance = Double.MAX_VALUE;

        for (int dy = 0; dy >= -1; dy--)
        {
            BlockPos layer = anchor.add(0, dy, 0);

            for (int dx = -1; dx <= 1; dx++)
            {
                for (int dz = -1; dz <= 1; dz++)
                {
                    BlockPos candidate = layer.add(dx, 0, dz);

                    if (x < candidate.getX() - 0.0001D || x > candidate.getX() + 1.0001D
                        || z < candidate.getZ() - 0.0001D || z > candidate.getZ() + 1.0001D)
                    {
                        continue;
                    }

                    if (!(world.getBlockEntity(candidate) instanceof TileFacade tile))
                    {
                        continue;
                    }

                    BlockState candidateState = world.getBlockState(candidate);

                    if (!air && !candidateState.equals(state))
                    {
                        continue;
                    }

                    VoxelShape shape = candidateState.getOutlineShape(world, candidate);
                    Box box = shape.isEmpty() ? new Box(0, 0, 0, 1, 1, 1) : shape.getBoundingBox();
                    double centerX = candidate.getX() + (box.minX + box.maxX) * 0.5D;
                    double centerY = candidate.getY() + (box.minY + box.maxY) * 0.5D;
                    double centerZ = candidate.getZ() + (box.minZ + box.maxZ) * 0.5D;
                    double px = centerX - x;
                    double py = centerY - y;
                    double pz = centerZ - z;
                    double distance = px * px + py * py + pz * pz;

                    if (distance < bestDistance - 1.0E-7D)
                    {
                        bestDistance = distance;
                        best = tile;
                    }
                }
            }
        }

        return best;
    }

    /** Closest face of the facade shape bounds to the particle position. */
    private Direction mappet$findFace(ClientWorld world, TileFacade tile, double x, double y, double z)
    {
        return this.mappet$findShapeFace(world, tile.getPos(), tile.getCachedState(), x, y, z);
    }

    private Direction mappet$findShapeFace(ClientWorld world, BlockPos pos, BlockState state, double x, double y, double z)
    {
        /*
         * Breaking a block spawns crumbs across its whole volume. Using each
         * crumb's nearest box face would mix textures of all six faces, so most
         * crumbs of a facade whose front face carries a custom texture would
         * still show the material faces and only a few would show the face the
         * player actually mines. Use the mined face for the whole burst.
         */
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc != null && mc.crosshairTarget instanceof BlockHitResult hit
            && hit.getBlockPos().equals(pos) && hit.getSide() != null)
        {
            return hit.getSide();
        }

        Box box;

        try
        {
            VoxelShape shape = state.getOutlineShape(world, pos);
            box = shape.isEmpty() ? new Box(0, 0, 0, 1, 1, 1) : shape.getBoundingBox();
        }
        catch (Exception ignored)
        {
            box = new Box(0, 0, 0, 1, 1, 1);
        }

        double lx = Math.max(box.minX, Math.min(box.maxX, x - pos.getX()));
        double ly = Math.max(box.minY, Math.min(box.maxY, y - pos.getY()));
        double lz = Math.max(box.minZ, Math.min(box.maxZ, z - pos.getZ()));
        Direction face = Direction.UP;
        double best = Math.abs(box.maxY - ly);

        double distance = Math.abs(ly - box.minY);

        if (distance < best - 1.0E-7D)
        {
            best = distance;
            face = Direction.DOWN;
        }

        distance = Math.abs(box.minZ - lz);

        if (distance < best - 1.0E-7D)
        {
            best = distance;
            face = Direction.NORTH;
        }

        distance = Math.abs(box.maxZ - lz);

        if (distance < best - 1.0E-7D)
        {
            best = distance;
            face = Direction.SOUTH;
        }

        distance = Math.abs(box.minX - lx);

        if (distance < best - 1.0E-7D)
        {
            best = distance;
            face = Direction.WEST;
        }

        distance = Math.abs(box.maxX - lx);

        if (distance < best - 1.0E-7D)
        {
            face = Direction.EAST;
        }

        return face;
    }
}

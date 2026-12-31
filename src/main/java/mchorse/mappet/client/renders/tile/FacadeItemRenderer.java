package mchorse.mappet.client.renders.tile;

import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.client.renders.block.FacadeBakedModel;
import mchorse.mappet.client.renders.block.FacadeMeshRenderer;
import mchorse.mappet.client.renders.block.FacadeTextures;
import mchorse.mappet.utils.FacadeForm;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import org.joml.Matrix4f;

import java.util.List;

/**
 * Draws custom-texture facade faces of item stacks. The normal item mesh only
 * has the block atlas available, so direct textures (Blockbuster, Chameleon,
 * resource packs) are rendered here with their own render layers.
 */
public final class FacadeItemRenderer
{
    private FacadeItemRenderer() {}

    public static void render(ItemStack stack, ModelTransformationMode mode, boolean leftHanded,
        MatrixStack matrices, VertexConsumerProvider consumers, int light, int overlay, BakedModel model)
    {
        NbtCompound tag = BlockItem.getBlockEntityNbt(stack);

        if (tag == null)
        {
            return;
        }

        String modelName = tag.getString("Model");

        if (!modelName.isEmpty() && FacadeMeshRenderer.getMesh(modelName) != null)
        {
            renderMesh(stack, tag, modelName, mode, leftHanded, matrices, consumers, light, overlay, model);
            return;
        }

        boolean custom = false;

        for (Direction side : Direction.values())
        {
            net.minecraft.nbt.NbtCompound faceTag = tag.getCompound(side.getName());

            if (faceTag.contains("Texture"))
            {
                Identifier texture = Identifier.tryParse(faceTag.getString("Texture"));

                if (texture != null && !FacadeBakedModel.isDirectTextureBaked(texture))
                {
                    custom = true;
                    break;
                }
            }
        }

        if (!custom)
        {
            /* All custom textures are baked into the item model through the block atlas. */
            return;
        }

        FacadeForm form = BlockFacade.formOf(stack);
        BlockState template = form == FacadeForm.FULL
            ? Blocks.STONE.getDefaultState() : FacadeBakedModel.itemTemplate(form);
        List<BakedQuad> quads = FacadeCustomTextureRenderer.templateQuads(template);

        matrices.push();

        if (mode != null)
        {
            model.getTransformation().getTransformation(mode).apply(leftHanded, matrices);
        }

        matrices.translate(-0.5F, -0.5F, -0.5F);

        MatrixStack.Entry entry = matrices.peek();
        Matrix4f matrix = entry.getPositionMatrix();

        for (BakedQuad quad : quads)
        {
            Direction face = FacadeBakedModel.quadDirection(quad);

            if (face == null)
            {
                continue;
            }

            NbtCompound faceTag = tag.getCompound(face.getName());

            if (!faceTag.contains("Texture"))
            {
                continue;
            }

            Identifier texture = Identifier.tryParse(faceTag.getString("Texture"));

            if (texture == null || FacadeBakedModel.isDirectTextureBaked(texture))
            {
                continue;
            }

            RenderLayer layer = FacadeTextures.layerFor(texture, false);
            VertexConsumer buffer = consumers.getBuffer(layer);
            float shade = FacadeBakedModel.faceShade(face);
            float[] uv = FacadeCustomTextureRenderer.uv(quad, form, face);
            float nx = face.getOffsetX();
            float ny = face.getOffsetY();
            float nz = face.getOffsetZ();

            boolean doorGui = form == FacadeForm.DOOR && mode == ModelTransformationMode.GUI;

            if (form.rotatesItem())
            {
                float rx = 1F - nz;
                nz = nx;
                nx = rx;
            }
            else if (doorGui)
            {
                float diagonal = 0.70710678F;
                float tx = nx;
                float tz = nz;

                nx = diagonal * (tx - tz);
                nz = diagonal * (tx + tz);
            }

            for (int i = 0; i < 4; i++)
            {
                float x = FacadeBakedModel.quadX(quad, i);
                float y = FacadeBakedModel.quadY(quad, i);
                float z = FacadeBakedModel.quadZ(quad, i);

                if (form.rotatesItem())
                {
                    float rx = 1F - z;
                    z = x;
                    x = rx;
                }
                else if (doorGui)
                {
                    float diagonal = 0.70710678F;
                    float rz = z - 0.40625F;
                    float rx = 0.5F + diagonal * (x - rz);
                    float tz = 0.5F + diagonal * (x + rz - 1F);

                    x = rx;
                    z = tz;
                }

                buffer.vertex(matrix, x, y, z)
                    .color(shade, shade, shade, 1F)
                    .texture(uv[i * 2], uv[i * 2 + 1])
                    .overlay(overlay)
                    .light(light)
                    .normal(entry.getNormalMatrix(), nx, ny, nz)
                    .next();
            }
        }

        matrices.pop();
    }

    private static void renderMesh(ItemStack stack, NbtCompound tag, String modelName,
        ModelTransformationMode mode, boolean leftHanded, MatrixStack matrices,
        VertexConsumerProvider consumers, int light, int overlay, BakedModel model)
    {
        FacadeForm form = BlockFacade.formOf(stack);
        net.minecraft.util.math.Direction front = mchorse.mappet.utils.FacadeRotation.directionByName(
            tag.getString("RotationFront"));
        net.minecraft.util.math.Direction up = mchorse.mappet.utils.FacadeRotation.directionByName(
            tag.getString("RotationUp"));
        List<FacadeMeshRenderer.PreviewQuad> quads = FacadeMeshRenderer.rawQuads(modelName, form, front, up);

        if (quads.isEmpty())
        {
            return;
        }

        matrices.push();

        if (mode != null)
        {
            model.getTransformation().getTransformation(mode).apply(leftHanded, matrices);
        }

        matrices.translate(-0.5F, -0.5F, -0.5F);

        MatrixStack.Entry entry = matrices.peek();
        Matrix4f matrix = entry.getPositionMatrix();

        for (FacadeMeshRenderer.PreviewQuad quad : quads)
        {
            Direction slot = quad.slot();

            if (slot == null)
            {
                continue;
            }

            NbtCompound faceTag = tag.getCompound(slot.getName());

            if (!faceTag.contains("Texture"))
            {
                continue;
            }

            Identifier texture = Identifier.tryParse(faceTag.getString("Texture"));

            if (texture == null || FacadeBakedModel.isDirectTextureBaked(texture))
            {
                continue;
            }

            RenderLayer layer = FacadeTextures.layerFor(texture, false);
            VertexConsumer buffer = consumers.getBuffer(layer);
            float[] positions = quad.positions();
            float[] uvs = quad.uvs();
            Direction lightFace = quad.face() == null ? Direction.UP : quad.face();
            float shade = FacadeBakedModel.faceShade(lightFace);
            float nx = lightFace.getOffsetX();
            float ny = lightFace.getOffsetY();
            float nz = lightFace.getOffsetZ();

            for (int i = 0; i < 4; i++)
            {
                buffer.vertex(matrix, positions[i * 3], positions[i * 3 + 1], positions[i * 3 + 2])
                    .color(shade, shade, shade, 1F)
                    .texture(uvs[i * 2], uvs[i * 2 + 1])
                    .overlay(overlay)
                    .light(light)
                    .normal(entry.getNormalMatrix(), nx, ny, nz)
                    .next();
            }
        }

        matrices.pop();
    }
}

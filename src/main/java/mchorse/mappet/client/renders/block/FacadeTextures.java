package mchorse.mappet.client.renders.block;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime textures picked through McLib's texture picker. They are not part of
 * the block atlas (Blockbuster and Chameleon serve their images from config
 * folders), so they can only be drawn through a render layer that binds the
 * image directly, never baked into chunk meshes.
 */
public final class FacadeTextures
{
    private static final Map<Identifier, FacadeBakedModel.FaceLayer> LAYER_CACHE = new ConcurrentHashMap<>();
    private static final Map<Identifier, Dimensions> DIMENSION_CACHE = new ConcurrentHashMap<>();

    public record Dimensions(int width, int height) {}

    private FacadeTextures() {}

    public static void clearCache()
    {
        LAYER_CACHE.clear();
        DIMENSION_CACHE.clear();
    }

    public static Dimensions dimensions(Identifier texture)
    {
        if (texture == null)
        {
            return new Dimensions(256, 256);
        }

        return DIMENSION_CACHE.computeIfAbsent(texture, key -> {
            LoadedImage loaded = readImage(key);

            if (loaded != null)
            {
                try
                {
                    return new Dimensions(Math.max(1, loaded.image().getWidth()), Math.max(1, loaded.image().getHeight()));
                }
                finally
                {
                    loaded.close();
                }
            }

            return new Dimensions(256, 256);
        });
    }

    public static AbstractTexture get(Identifier texture)
    {
        if (texture == null)
        {
            return null;
        }

        try
        {
            return MinecraftClient.getInstance().getTextureManager().getTexture(texture);
        }
        catch (Exception ignored)
        {
            return null;
        }
    }

    public static boolean isOpaque(Identifier texture)
    {
        return layer(texture) == FacadeBakedModel.FaceLayer.OPAQUE;
    }

    public static RenderLayer layerFor(Identifier texture, boolean cull)
    {
        return switch (layer(texture))
        {
            case OPAQUE, CUTOUT -> RenderLayer.getEntityCutoutNoCull(texture);
            case TRANSLUCENT -> RenderLayer.getEntityTranslucent(texture);
        };
    }

    public static FacadeBakedModel.FaceLayer layer(Identifier texture)
    {
        if (texture == null)
        {
            return FacadeBakedModel.FaceLayer.CUTOUT;
        }

        return LAYER_CACHE.computeIfAbsent(texture, FacadeTextures::scan);
    }

    private static FacadeBakedModel.FaceLayer scan(Identifier texture)
    {
        LoadedImage loaded = readImage(texture);

        if (loaded == null)
        {
            /* Unknown textures are treated as cutout so they never hide neighbours. */
            return FacadeBakedModel.FaceLayer.CUTOUT;
        }

        NativeImage image = loaded.image();

        try
        {
            boolean transparent = false;

            for (int y = 0; y < image.getHeight(); y++)
            {
                for (int x = 0; x < image.getWidth(); x++)
                {
                    int alpha = (image.getColor(x, y) >>> 24) & 0xFF;

                    if (alpha == 0)
                    {
                        transparent = true;
                    }
                    else if (alpha < 0xFF)
                    {
                        return FacadeBakedModel.FaceLayer.TRANSLUCENT;
                    }
                }
            }

            return transparent ? FacadeBakedModel.FaceLayer.CUTOUT : FacadeBakedModel.FaceLayer.OPAQUE;
        }
        finally
        {
            loaded.close();
        }
    }

    private record LoadedImage(NativeImage image, boolean owned)
    {
        void close()
        {
            if (this.owned)
            {
                this.image.close();
            }
        }
    }

    private static LoadedImage readImage(Identifier texture)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        try
        {
            java.util.Optional<Resource> found = mc.getResourceManager().getResource(texture);

            if (found.isPresent())
            {
                Resource resource = found.get();

                try (InputStream stream = resource.getInputStream())
                {
                    return new LoadedImage(NativeImage.read(stream), true);
                }
            }
        }
        catch (Exception ignored)
        {
            /* Config-served images may only exist as a loaded texture, not as a resource. */
        }

        try
        {
            AbstractTexture loaded = mc.getTextureManager().getTexture(texture);

            if (loaded instanceof NativeImageBackedTexture backed && backed.getImage() != null)
            {
                return new LoadedImage(backed.getImage(), false);
            }
        }
        catch (Exception ignored)
        {
        }

        return null;
    }
}

package mchorse.mappet.api.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.blocks.FacadeBlockSupport;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Runtime glue between config definitions, registered blocks/items and creative tabs. */
public final class CustomContentHelper
{
    private static final Map<String, BlockSoundGroup> SOUND_GROUPS = new HashMap<String, BlockSoundGroup>();

    private CustomContentHelper() {}

    public static CustomBlockData getBlock(String id)
    {
        return Mappet.customBlocks == null ? null : Mappet.customBlocks.getDefinition(id);
    }

    public static CustomBlockData getBlockByRegistryId(String registryId)
    {
        return Mappet.customBlocks == null ? null : Mappet.customBlocks.getByRegistryId(registryId);
    }

    /** True when the state belongs to a custom block with the given base form. */
    public static boolean isCustomForm(BlockState state, CustomBlockForm form)
    {
        if (state == null || !(state.getBlock() instanceof BlockCustom custom))
        {
            return false;
        }

        CustomBlockData data = custom.getDefinition();

        return data != null && CustomBlockForm.byName(data.form) == form;
    }

    public static CreativeTabData getTab(String id)
    {
        return Mappet.creativeTabs == null ? null : Mappet.creativeTabs.getTab(id);
    }

    public static CreativeTabData getTabByRegistryId(String registryId)
    {
        return Mappet.creativeTabs == null ? null : Mappet.creativeTabs.getByRegistryId(registryId);
    }

    /** Registry identifier of a custom block/item, e.g. {@code mappet:custom/foo}. */
    public static Identifier registryIdentifier(String registryId)
    {
        return new Identifier(Mappet.MOD_ID, "custom/" + registryId);
    }

    /** Model/blockstate path suffix of a custom block, e.g. {@code custom/foo}. */
    public static String registryPath(String registryId)
    {
        return "custom/" + registryId;
    }

    public static Item itemFor(String registryId)
    {
        Item item = Mappet.customBlocks == null ? null : Mappet.customBlocks.getItemInstance(registryId);

        return item == null ? Items.STONE : item;
    }

    public static ItemStack stackFor(String registryId)
    {
        return new ItemStack(itemFor(registryId));
    }

    public static BlockSoundGroup soundGroup(String id)
    {
        if (id == null || id.isEmpty())
        {
            return null;
        }

        return SOUND_GROUPS.computeIfAbsent(id, key -> {
            Identifier rl = Identifier.tryParse(key);

            if (rl == null)
            {
                return Blocks.STONE.getSoundGroup(Blocks.STONE.getDefaultState());
            }

            SoundEvent event = SoundEvent.of(rl);

            return new BlockSoundGroup(1.0F, 1.0F, event, event, event, event, event);
        });
    }

    public static VoxelShape hitboxShape(CustomBlockData data)
    {
        if (data == null)
        {
            return VoxelShapes.fullCube();
        }

        if (!data.boxes.isEmpty())
        {
            VoxelShape shape = VoxelShapes.empty();

            for (mchorse.mappet.api.blocks.BoundingBoxData box : data.boxes)
            {
                box.normalize();

                double minX = Math.min(box.minX, box.maxX);
                double minY = Math.min(box.minY, box.maxY);
                double minZ = Math.min(box.minZ, box.maxZ);
                double maxX = Math.max(box.minX, box.maxX);
                double maxY = Math.max(box.minY, box.maxY);
                double maxZ = Math.max(box.minZ, box.maxZ);

                if (maxX > minX && maxY > minY && maxZ > minZ)
                {
                    shape = VoxelShapes.union(shape, VoxelShapes.cuboid(minX, minY, minZ, maxX, maxY, maxZ));
                }
            }

            return shape;
        }

        Vec3d a = data.hitboxPos1;
        Vec3d b = data.hitboxPos2;
        double minX = Math.min(a.x, b.x);
        double minY = Math.min(a.y, b.y);
        double minZ = Math.min(a.z, b.z);
        double maxX = Math.max(a.x, b.x);
        double maxY = Math.max(a.y, b.y);
        double maxZ = Math.max(a.z, b.z);

        if (minX >= maxX || minY >= maxY || minZ >= maxZ)
        {
            return VoxelShapes.empty();
        }

        return VoxelShapes.cuboid(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /** Blocks assigned to a creative tab through the block editor, sorted by config id. */
    public static List<CustomBlockData> getTabBlocks(String registryId)
    {
        List<CustomBlockData> result = new ArrayList<CustomBlockData>();

        if (registryId == null || registryId.isEmpty() || Mappet.customBlocks == null)
        {
            return result;
        }

        for (CustomBlockData block : Mappet.customBlocks.getDefinitions())
        {
            if (block != null && registryId.equals(block.creativeTab))
            {
                result.add(block);
            }
        }

        result.sort((a, b) -> String.valueOf(a.getId()).compareTo(String.valueOf(b.getId())));

        return result;
    }

    public static ItemStack getTabIcon(String registryId)
    {
        CreativeTabData tab = getTabByRegistryId(registryId);

        if (tab != null)
        {
            if (!tab.icon.isEmpty())
            {
                CustomBlockData block = getBlock(tab.icon);

                if (block != null)
                {
                    return stackFor(block.registryId);
                }

                Identifier itemId = Identifier.tryParse(tab.icon);

                if (itemId != null)
                {
                    Item item = Registries.ITEM.get(itemId);

                    if (item != Items.AIR)
                    {
                        return new ItemStack(item);
                    }
                }
            }

            List<CustomBlockData> assigned = getTabBlocks(registryId);

            if (!assigned.isEmpty())
            {
                return stackFor(assigned.get(0).registryId);
            }

            for (String id : tab.blocks)
            {
                CustomBlockData block = getBlock(id);

                if (block != null)
                {
                    return stackFor(block.registryId);
                }
            }
        }

        return new ItemStack(Blocks.STONE);
    }

    public static void addTabEntries(String registryId, ItemGroup.Entries entries)
    {
        CreativeTabData tab = getTabByRegistryId(registryId);

        if (tab == null)
        {
            return;
        }

        Set<String> added = new HashSet<String>();

        for (CustomBlockData block : getTabBlocks(registryId))
        {
            if (block != null && block.registryId != null && added.add(block.registryId))
            {
                entries.add(stackFor(block.registryId));
            }
        }

        /* Backwards compatibility for configs saved before membership moved to blocks. */
        for (String id : tab.blocks)
        {
            CustomBlockData block = getBlock(id);

            if (block != null && block.registryId != null && added.add(block.registryId))
            {
                entries.add(stackFor(block.registryId));
            }
        }
    }

    /** Moves old creative tab block lists into the blocks' creative tab field. */
    public static void migrateLegacyCreativeTabMembership()
    {
        if (Mappet.customBlocks == null || Mappet.creativeTabs == null)
        {
            return;
        }

        for (CreativeTabData tab : Mappet.creativeTabs.getTabs())
        {
            if (tab == null || tab.blocks.isEmpty())
            {
                continue;
            }

            for (String blockId : new ArrayList<String>(tab.blocks))
            {
                CustomBlockData block = Mappet.customBlocks.getDefinition(blockId);

                if (block != null && (block.creativeTab == null || block.creativeTab.isEmpty()))
                {
                    block.creativeTab = tab.registryId;
                    Mappet.customBlocks.save(blockId, block.serializeNBT());
                }
            }

            tab.blocks.clear();

            if (tab.getId() != null)
            {
                Mappet.creativeTabs.save(tab.getId(), tab.serializeNBT());
            }
        }
    }

    /**
     * Builds a Mappet data context for conditions and triggers attached to a
     * custom block. Exposes position, block id, form, custom id and the current
     * state properties as {@code state_<name>} variables.
     */
    public static DataContext createContext(World world, BlockPos pos, PlayerEntity player, BlockState state,
        CustomBlockData data)
    {
        DataContext context = player != null ? new DataContext(player) : new DataContext(world);

        context.world = world;
        context.pos = pos;
        context.set("x", pos.getX()).set("y", pos.getY()).set("z", pos.getZ());

        if (data != null)
        {
            context.set("form", data.form == null ? "full" : data.form);

            if (data.getId() != null)
            {
                context.set("custom_id", data.getId());
            }
        }

        if (state != null)
        {
            context.set("block", Registries.BLOCK.getId(state.getBlock()).toString());

            for (Map.Entry<Property<?>, Comparable<?>> entry : state.getEntries().entrySet())
            {
                Object value = entry.getValue();
                String key = "state_" + entry.getKey().getName();

                if (value instanceof Boolean bool)
                {
                    context.set(key, bool ? 1D : 0D);
                }
                else if (value instanceof Number number)
                {
                    context.set(key, number.doubleValue());
                }
                else
                {
                    context.set(key, String.valueOf(value));
                }
            }
        }
        else if (data != null && data.registryId != null)
        {
            context.set("block", Mappet.MOD_ID + ":custom/" + data.registryId);
        }

        return context;
    }

    public static void fireEvent(CustomBlockData data, boolean place, boolean breakEvent, boolean interact,
        boolean click, World world, BlockPos pos, net.minecraft.entity.player.PlayerEntity player,
        net.minecraft.util.Hand hand, Direction face, BlockState state)
    {
        if (data == null || world == null || world.isClient || pos == null)
        {
            return;
        }

        if (place)
        {
            FacadeBlockSupport.fireEvent(data.triggerPlace, world, pos, player, hand, face, state);
        }

        if (breakEvent)
        {
            FacadeBlockSupport.fireEvent(data.triggerBreak, world, pos, player, hand, face, state);
        }

        if (interact)
        {
            FacadeBlockSupport.fireEvent(data.triggerInteract, world, pos, player, hand, face, state);
        }

        if (click)
        {
            FacadeBlockSupport.fireEvent(data.triggerClick, world, pos, player, hand, face, state);
        }
    }
}

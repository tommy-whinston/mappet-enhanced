package mchorse.mappet.api.blocks;

import mchorse.mappet.Mappet;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.api.utils.DataContext;
import mchorse.mappet.blocks.BlockCustom;
import mchorse.mappet.blocks.FacadeBlockSupport;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

/** Runtime glue between config definitions, the registered block pool and creative tabs. */
public final class CustomContentHelper
{
    private static final Map<String, BlockSoundGroup> SOUND_GROUPS = new HashMap<String, BlockSoundGroup>();

    private CustomContentHelper() {}

    public static CustomBlockData getBlock(int slot)
    {
        if (Mappet.customBlocks == null || slot < 0 || slot >= CustomBlockManager.POOL_SIZE)
        {
            return null;
        }

        return Mappet.customBlocks.getDefinition(slot);
    }

    public static CustomBlockData getBlock(String id)
    {
        return Mappet.customBlocks == null ? null : Mappet.customBlocks.getDefinition(id);
    }

    public static CreativeTabData getTab(int slot)
    {
        if (Mappet.creativeTabs == null || slot < 0 || slot >= CreativeTabManager.POOL_SIZE)
        {
            return null;
        }

        return Mappet.creativeTabs.getTab(slot);
    }

    public static Item itemFor(int slot)
    {
        if (Mappet.customBlockItemPool == null || slot < 0 || slot >= Mappet.customBlockItemPool.length)
        {
            return Items.STONE;
        }

        return Mappet.customBlockItemPool[slot] == null ? Items.STONE : Mappet.customBlockItemPool[slot];
    }

    public static ItemStack stackFor(int slot)
    {
        return new ItemStack(itemFor(slot));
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

    public static ItemStack getTabIcon(int slot)
    {
        CreativeTabData tab = getTab(slot);

        if (tab != null)
        {
            if (!tab.icon.isEmpty())
            {
                CustomBlockData block = getBlock(tab.icon);

                if (block != null)
                {
                    return stackFor(block.slot);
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

            for (String id : tab.blocks)
            {
                CustomBlockData block = getBlock(id);

                if (block != null)
                {
                    return stackFor(block.slot);
                }
            }
        }

        return new ItemStack(Blocks.STONE);
    }

    public static void addTabEntries(int slot, ItemGroup.Entries entries)
    {
        CreativeTabData tab = getTab(slot);

        if (tab == null)
        {
            return;
        }

        for (String id : tab.blocks)
        {
            CustomBlockData block = getBlock(id);

            if (block != null)
            {
                entries.add(stackFor(block.slot));
            }
        }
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

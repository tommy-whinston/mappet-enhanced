package mchorse.mappet;

import mchorse.mappet.blocks.BlockConditionModel;
import mchorse.mappet.blocks.BlockEmitter;
import mchorse.mappet.blocks.BlockFacade;
import mchorse.mappet.blocks.BlockFacadeBars;
import mchorse.mappet.blocks.BlockFacadeButton;
import mchorse.mappet.blocks.BlockFacadeChain;
import mchorse.mappet.blocks.BlockFacadeDoor;
import mchorse.mappet.blocks.BlockFacadeFence;
import mchorse.mappet.blocks.BlockFacadeFenceGate;
import mchorse.mappet.blocks.BlockFacadePressurePlate;
import mchorse.mappet.blocks.BlockFacadeSlab;
import mchorse.mappet.blocks.BlockFacadeStairs;
import mchorse.mappet.blocks.BlockFacadeTrapdoor;
import mchorse.mappet.blocks.BlockFacadeWall;
import mchorse.mappet.blocks.BlockRegion;
import mchorse.mappet.blocks.BlockTrigger;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.items.ItemNpcTool;
import mchorse.mappet.items.ItemFacadeTool;
import mchorse.mappet.items.ItemFacadeBlock;
import mchorse.mappet.tile.TileConditionModel;
import mchorse.mappet.tile.TileCustomBlock;
import mchorse.mappet.tile.TileEmitter;
import mchorse.mappet.tile.TileFacade;
import mchorse.mappet.tile.TileRegion;
import mchorse.mappet.tile.TileTrigger;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Calendar;

/** Fabric registry bootstrap for all Mappet content. */
public final class RegisterHandler
{
    private RegisterHandler() {}

    public static void registerContent()
    {
        Mappet.emitterBlock = block("emitter", new BlockEmitter());
        Mappet.triggerBlock = block("trigger", new BlockTrigger());
        Mappet.regionBlock = block("region", new BlockRegion());
        Mappet.conditionModelBlock = block("condition_model", new BlockConditionModel());
        Mappet.facadeBlock = block("facade", new BlockFacade());
        Mappet.facadeSlabBlock = block("facade_slab", new BlockFacadeSlab(BlockFacade.settings()));
        Mappet.facadeStairsBlock = block("facade_stairs", new BlockFacadeStairs(BlockFacade.settings()));
        Mappet.facadeFenceBlock = block("facade_fence", new BlockFacadeFence(BlockFacade.settings()));
        Mappet.facadeFenceGateBlock = block("facade_fence_gate", new BlockFacadeFenceGate(BlockFacade.settings()));
        Mappet.facadeWallBlock = block("facade_wall", new BlockFacadeWall(BlockFacade.settings()));
        Mappet.facadeChainBlock = block("facade_chain", new BlockFacadeChain(BlockFacade.settings()));
        Mappet.facadeBarsBlock = block("facade_bars", new BlockFacadeBars(BlockFacade.settings()));
        Mappet.facadeTrapdoorBlock = block("facade_trapdoor", new BlockFacadeTrapdoor(BlockFacade.settings()));
        Mappet.facadePressurePlateBlock = block("facade_pressure_plate", new BlockFacadePressurePlate(BlockFacade.settings()));
        Mappet.facadeButtonBlock = block("facade_button", new BlockFacadeButton(BlockFacade.settings()));
        Mappet.facadeDoorBlock = block("facade_door", new BlockFacadeDoor(BlockFacade.settings()));

        Mappet.npcTool = Registry.register(Registries.ITEM, id("npc_tool"), new ItemNpcTool());
        Mappet.facadeTool = Registry.register(Registries.ITEM, id("facade_tool"), new ItemFacadeTool());
        Registry.register(Registries.ITEM, id("emitter"), new BlockItem(Mappet.emitterBlock, new Item.Settings()));
        Registry.register(Registries.ITEM, id("trigger"), new BlockItem(Mappet.triggerBlock, new Item.Settings()));
        Registry.register(Registries.ITEM, id("region"), new BlockItem(Mappet.regionBlock, new Item.Settings()));
        Registry.register(Registries.ITEM, id("condition_model"), new BlockItem(Mappet.conditionModelBlock, new Item.Settings()));
        Registry.register(Registries.ITEM, id("facade"), new ItemFacadeBlock(Mappet.facadeBlock, new Item.Settings()));

        Mappet.npcEntity = Registry.register(Registries.ENTITY_TYPE, id("npc"),
            EntityType.Builder.create(EntityNpc::new, SpawnGroup.CREATURE)
                .setDimensions(0.6F, 1.8F).maxTrackingRange(EntityNpc.RENDER_DISTANCE).trackingTickInterval(3)
                .build(id("npc").toString()));
        FabricDefaultAttributeRegistry.register(Mappet.npcEntity, EntityNpc.createNpcAttributes());

        Mappet.emitterTile = tile("emitter", FabricBlockEntityTypeBuilder.create(TileEmitter::new, Mappet.emitterBlock));
        Mappet.triggerTile = tile("trigger", FabricBlockEntityTypeBuilder.create(TileTrigger::new, Mappet.triggerBlock));
        Mappet.regionTile = tile("region", FabricBlockEntityTypeBuilder.create(TileRegion::new, Mappet.regionBlock));
        Mappet.conditionModelTile = tile("condition_model", FabricBlockEntityTypeBuilder.create(TileConditionModel::new, Mappet.conditionModelBlock));
        Mappet.facadeTile = tile("facade", FabricBlockEntityTypeBuilder.create(TileFacade::new,
            Mappet.facadeBlock, Mappet.facadeSlabBlock, Mappet.facadeStairsBlock,
            Mappet.facadeFenceBlock, Mappet.facadeFenceGateBlock, Mappet.facadeWallBlock,
            Mappet.facadeChainBlock, Mappet.facadeBarsBlock, Mappet.facadeTrapdoorBlock,
            Mappet.facadePressurePlateBlock, Mappet.facadeButtonBlock, Mappet.facadeDoorBlock));

        Registry.register(Registries.ITEM_GROUP, id("main"), FabricItemGroup.builder()
            .displayName(Text.translatable("itemGroup.mappet"))
            .icon(() -> new ItemStack(Mappet.emitterBlock))
            .entries((context, entries) -> {
                entries.add(Mappet.npcTool);
                entries.add(Mappet.emitterBlock);
                entries.add(Mappet.triggerBlock);
                entries.add(Mappet.regionBlock);
                entries.add(Mappet.conditionModelBlock);
                entries.add(Mappet.facadeBlock);
                entries.add(Mappet.facadeTool);
            }).build());

        registerCustomContent();
    }

    /** Registers only the blocks/tabs that actually exist in config. */
    private static void registerCustomContent()
    {
        if (Mappet.customBlocks != null)
        {
            java.util.List<mchorse.mappet.blocks.BlockCustom> customBlocks = new java.util.ArrayList<mchorse.mappet.blocks.BlockCustom>();

            for (String configId : Mappet.customBlocks.getDefinitionIds())
            {
                mchorse.mappet.api.blocks.CustomBlockData data = Mappet.customBlocks.getDefinition(configId);

                if (data == null || data.registryId == null || data.registryId.isEmpty())
                {
                    continue;
                }

                String path = mchorse.mappet.api.blocks.CustomContentHelper.registryPath(data.registryId);
                final String registryId = data.registryId;
                mchorse.mappet.blocks.BlockCustom block;

                mchorse.mappet.blocks.BlockCustom.PENDING_STATE_PROPERTIES.set(
                    mchorse.mappet.blocks.BlockCustom.createStateProperties(data));
                mchorse.mappet.blocks.BlockCustom.PENDING_ROTATION_MODE.set(data.rotationMode == null ? "none" : data.rotationMode);
                mchorse.mappet.blocks.BlockCustom.PENDING_CAN_TILT.set(data.canTilt);
                mchorse.mappet.blocks.BlockCustom.PENDING_FORM.set(data.form == null ? "full" : data.form);

                try
                {
                    net.minecraft.block.AbstractBlock.Settings blockSettings = Block.Settings.create().mapColor(state ->
                        {
                            mchorse.mappet.api.blocks.CustomBlockData current =
                                mchorse.mappet.api.blocks.CustomContentHelper.getBlockByRegistryId(registryId);

                            return mchorse.mappet.blocks.BlockCustom.resolveMapColor(
                                current == null ? "default" : current.mapColor);
                        })
                            .offset("XZ".equals(data.randomOffset) ? net.minecraft.block.AbstractBlock.OffsetType.XZ
                                : "XYZ".equals(data.randomOffset) ? net.minecraft.block.AbstractBlock.OffsetType.XYZ
                                : net.minecraft.block.AbstractBlock.OffsetType.NONE)
                            .strength(1.5F, 6.0F).dynamicBounds().nonOpaque();

                    if (data.burnable)
                    {
                        blockSettings.burnable();
                    }

                    block = new mchorse.mappet.blocks.BlockCustom(registryId, blockSettings);
                    block.applyStateDefaults(data);
                }
                finally
                {
                    mchorse.mappet.blocks.BlockCustom.PENDING_STATE_PROPERTIES.remove();
                    mchorse.mappet.blocks.BlockCustom.PENDING_ROTATION_MODE.remove();
                    mchorse.mappet.blocks.BlockCustom.PENDING_CAN_TILT.remove();
                    mchorse.mappet.blocks.BlockCustom.PENDING_FORM.remove();
                }

                block = block(path, block);
                mchorse.mappet.items.BlockItemCustom item = Registry.register(Registries.ITEM, id(path),
                    new mchorse.mappet.items.BlockItemCustom(block, new Item.Settings()));

                customBlocks.add(block);
                Mappet.customBlocks.registerRuntime(data, block, item);
            }

            if (!customBlocks.isEmpty())
            {
                Mappet.customBlockTile = tile("custom_block",
                    FabricBlockEntityTypeBuilder.create(TileCustomBlock::new,
                        customBlocks.toArray(new mchorse.mappet.blocks.BlockCustom[0])));
            }
        }

        if (Mappet.creativeTabs != null)
        {
            for (String configId : Mappet.creativeTabs.getTabIds())
            {
                mchorse.mappet.api.blocks.CreativeTabData data = Mappet.creativeTabs.getTab(configId);

                if (data == null || data.registryId == null || data.registryId.isEmpty())
                {
                    continue;
                }

                final String registryId = data.registryId;
                String path = "tab/" + registryId;
                ItemGroup group = Registry.register(Registries.ITEM_GROUP, id(path),
                    FabricItemGroup.builder()
                        .displayName(new mchorse.mappet.api.blocks.CustomTabText(registryId))
                        .icon(() -> mchorse.mappet.api.blocks.CustomContentHelper.getTabIcon(registryId))
                        .entries((context, entries) -> mchorse.mappet.api.blocks.CustomContentHelper
                            .addTabEntries(registryId, entries))
                        .build());

                Mappet.creativeTabs.registerRuntimeTab(data, group);
            }
        }
    }

    private static <T extends Block> T block(String name, T block) { return Registry.register(Registries.BLOCK, id(name), block); }
    private static <T extends net.minecraft.block.entity.BlockEntity> BlockEntityType<T> tile(String name, FabricBlockEntityTypeBuilder<T> builder)
    {
        return Registry.register(Registries.BLOCK_ENTITY_TYPE, id(name), builder.build());
    }
    private static Identifier id(String path) { return new Identifier(Mappet.MOD_ID, path); }

    public static String getNpcToolModelPath(Calendar calendar)
    {
        String postfix = isWinter(calendar) ? "_winter" : "";
        if (isChristmas(calendar)) postfix = "_christmas";
        else if (isEaster(calendar)) postfix = "_easter";
        else if (isAprilFoolsDay(calendar)) postfix = "_april";
        else if (isHalloween(calendar)) postfix = "_halloween";
        return "npc_tool" + postfix;
    }

    public static boolean isChristmas(Calendar c) { return c.get(Calendar.MONTH) == Calendar.DECEMBER && c.get(Calendar.DATE) >= 24 && c.get(Calendar.DATE) <= 26; }
    public static boolean isAprilFoolsDay(Calendar c) { return c.get(Calendar.MONTH) == Calendar.APRIL && c.get(Calendar.DATE) <= 2; }
    public static boolean isWinter(Calendar c) { int m = c.get(Calendar.MONTH); return m == Calendar.DECEMBER || m == Calendar.JANUARY || m == Calendar.FEBRUARY; }
    public static boolean isHalloween(Calendar c) { return c.get(Calendar.MONTH) == Calendar.OCTOBER && c.get(Calendar.DATE) >= 24; }
    public static boolean isEaster(Calendar c) { Calendar e = getEasterDate(c.get(Calendar.YEAR)); return c.get(Calendar.MONTH) == e.get(Calendar.MONTH) && c.get(Calendar.DATE) == e.get(Calendar.DATE); }
    public static Calendar getEasterDate(int year)
    {
        int a=year%19,b=year/100,c=year%100,d=b/4,e=b%4,f=(b+8)/25,g=(b-f+1)/3,h=(19*a+b-d-g+15)%30,i=c/4,k=c%4,l=(32+2*e+2*i-h-k)%7;
        Calendar result=Calendar.getInstance(); result.set(year,(h+l+114)/31-1,(h+l+114)%31+1); return result;
    }
}

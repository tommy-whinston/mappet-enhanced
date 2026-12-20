package mchorse.mappet.utils;

import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.StringIdentifiable;

/** Selectable sound group for a texture block; AUTO follows the applied faces. */
public enum FacadeSound implements StringIdentifiable
{
    AUTO("auto", null),
    STONE("stone", BlockSoundGroup.STONE),
    WOOD("wood", BlockSoundGroup.WOOD),
    GRASS("grass", BlockSoundGroup.GRASS),
    GRAVEL("gravel", BlockSoundGroup.GRAVEL),
    SAND("sand", BlockSoundGroup.SAND),
    SNOW("snow", BlockSoundGroup.SNOW),
    POWDER_SNOW("powder_snow", BlockSoundGroup.POWDER_SNOW),
    GLASS("glass", BlockSoundGroup.GLASS),
    WOOL("wool", BlockSoundGroup.WOOL),
    METAL("metal", BlockSoundGroup.METAL),
    LADDER("ladder", BlockSoundGroup.LADDER),
    ANVIL("anvil", BlockSoundGroup.ANVIL),
    SLIME("slime", BlockSoundGroup.SLIME),
    HONEY("honey", BlockSoundGroup.HONEY),
    WET_GRASS("wet_grass", BlockSoundGroup.WET_GRASS),
    CORAL("coral", BlockSoundGroup.CORAL),
    LILY_PAD("lily_pad", BlockSoundGroup.LILY_PAD),
    BAMBOO("bamboo", BlockSoundGroup.BAMBOO),
    SCAFFOLDING("scaffolding", BlockSoundGroup.SCAFFOLDING),
    CROP("crop", BlockSoundGroup.CROP),
    VINE("vine", BlockSoundGroup.VINE),
    NETHER_WART("nether_wart", BlockSoundGroup.NETHER_WART),
    LANTERN("lantern", BlockSoundGroup.LANTERN),
    NYLIUM("nylium", BlockSoundGroup.NYLIUM),
    FUNGUS("fungus", BlockSoundGroup.FUNGUS),
    SOUL_SAND("soul_sand", BlockSoundGroup.SOUL_SAND),
    SOUL_SOIL("soul_soil", BlockSoundGroup.SOUL_SOIL),
    BASALT("basalt", BlockSoundGroup.BASALT),
    NETHERRACK("netherrack", BlockSoundGroup.NETHERRACK),
    NETHER_BRICKS("nether_bricks", BlockSoundGroup.NETHER_BRICKS),
    BONE("bone", BlockSoundGroup.BONE),
    NETHERITE("netherite", BlockSoundGroup.NETHERITE),
    ANCIENT_DEBRIS("ancient_debris", BlockSoundGroup.ANCIENT_DEBRIS),
    LODESTONE("lodestone", BlockSoundGroup.LODESTONE),
    CHAIN("chain", BlockSoundGroup.CHAIN),
    CANDLE("candle", BlockSoundGroup.CANDLE),
    AMETHYST_BLOCK("amethyst_block", BlockSoundGroup.AMETHYST_BLOCK),
    AMETHYST_CLUSTER("amethyst_cluster", BlockSoundGroup.AMETHYST_CLUSTER),
    TUFF("tuff", BlockSoundGroup.TUFF),
    CALCITE("calcite", BlockSoundGroup.CALCITE),
    DRIPSTONE_BLOCK("dripstone_block", BlockSoundGroup.DRIPSTONE_BLOCK),
    COPPER("copper", BlockSoundGroup.COPPER),
    MOSS_BLOCK("moss_block", BlockSoundGroup.MOSS_BLOCK),
    SCULK("sculk", BlockSoundGroup.SCULK),
    SCULK_SENSOR("sculk_sensor", BlockSoundGroup.SCULK_SENSOR),
    SCULK_CATALYST("sculk_catalyst", BlockSoundGroup.SCULK_CATALYST),
    SCULK_SHRIEKER("sculk_shrieker", BlockSoundGroup.SCULK_SHRIEKER),
    DEEPSLATE("deepslate", BlockSoundGroup.DEEPSLATE),
    DEEPSLATE_BRICKS("deepslate_bricks", BlockSoundGroup.DEEPSLATE_BRICKS),
    DEEPSLATE_TILES("deepslate_tiles", BlockSoundGroup.DEEPSLATE_TILES),
    POLISHED_DEEPSLATE("polished_deepslate", BlockSoundGroup.POLISHED_DEEPSLATE),
    MUD("mud", BlockSoundGroup.MUD),
    MUD_BRICKS("mud_bricks", BlockSoundGroup.MUD_BRICKS),
    PACKED_MUD("packed_mud", BlockSoundGroup.PACKED_MUD),
    BAMBOO_WOOD("bamboo_wood", BlockSoundGroup.BAMBOO_WOOD),
    NETHER_WOOD("nether_wood", BlockSoundGroup.NETHER_WOOD),
    CHERRY_WOOD("cherry_wood", BlockSoundGroup.CHERRY_WOOD),
    CHISELED_BOOKSHELF("chiseled_bookshelf", BlockSoundGroup.CHISELED_BOOKSHELF),
    DECORATED_POT("decorated_pot", BlockSoundGroup.DECORATED_POT),
    SUSPICIOUS_SAND("suspicious_sand", BlockSoundGroup.SUSPICIOUS_SAND),
    SUSPICIOUS_GRAVEL("suspicious_gravel", BlockSoundGroup.SUSPICIOUS_GRAVEL),
    FROGLIGHT("froglight", BlockSoundGroup.FROGLIGHT),
    NETHER_ORE("nether_ore", BlockSoundGroup.NETHER_ORE),
    NETHER_GOLD_ORE("nether_gold_ore", BlockSoundGroup.NETHER_GOLD_ORE),
    GILDED_BLACKSTONE("gilded_blackstone", BlockSoundGroup.GILDED_BLACKSTONE),
    WART_BLOCK("wart_block", BlockSoundGroup.WART_BLOCK);

    private final String id;
    private final BlockSoundGroup group;

    FacadeSound(String id, BlockSoundGroup group)
    {
        this.id = id;
        this.group = group;
    }

    @Override
    public String asString()
    {
        return this.id;
    }

    public boolean isAuto()
    {
        return this.group == null;
    }

    public BlockSoundGroup getGroup()
    {
        return this.group;
    }

    public static FacadeSound byName(String name)
    {
        if (name != null && !name.isEmpty())
        {
            for (FacadeSound sound : values())
            {
                if (sound.id.equals(name))
                {
                    return sound;
                }
            }
        }

        return AUTO;
    }
}

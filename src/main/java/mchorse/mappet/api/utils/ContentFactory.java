package mchorse.mappet.api.utils;

import mchorse.mappet.api.factions.Faction;
import mchorse.mappet.api.huds.HUDScene;
import mchorse.mappet.api.npcs.Npc;
import mchorse.mappet.api.npcs.NpcState;
import mchorse.mappet.api.scripts.Script;
import net.minecraft.nbt.NbtCompound;

/** Creates content models without touching the server-only file managers. */
public final class ContentFactory
{
    private ContentFactory()
    {}

    public static AbstractData create(IContentType type, String id, NbtCompound tag)
    {
        AbstractData data;

        switch (ContentType.valueOf(type.getName()))
        {
            case NPC ->
            {
                Npc npc = new Npc();
                if (tag == null) npc.states.put("default", new NpcState());
                data = npc;
            }
            case FACTION -> data = new Faction();
            case SCRIPTS, CLIENT_SCRIPTS -> data = new Script();
            case HUDS -> data = new HUDScene();
            case BLOCKS -> data = new mchorse.mappet.api.blocks.CustomBlockData();
            case PLANTS ->
            {
                mchorse.mappet.api.blocks.CustomBlockData block = new mchorse.mappet.api.blocks.CustomBlockData();
                block.form = "plant";
                data = block;
            }
            case CREATIVE_TABS -> data = new mchorse.mappet.api.blocks.CreativeTabData();
            case ITEMS -> data = new mchorse.mappet.api.items.CustomItemData();
            case TOOLS ->
            {
                mchorse.mappet.api.items.CustomItemData item = new mchorse.mappet.api.items.CustomItemData();
                item.toolType = "pickaxe";
                data = item;
            }
            case ARMOR ->
            {
                mchorse.mappet.api.items.CustomItemData item = new mchorse.mappet.api.items.CustomItemData();
                item.armorSet = true;
                item.armorSlot = "none";
                data = item;
            }
            case RECIPES -> data = new mchorse.mappet.api.recipes.RecipeData();
            default -> throw new IllegalArgumentException("Unsupported content type: " + type.getName());
        }

        data.setId(id);
        if (tag != null) data.deserializeNBT(tag);

        return data;
    }
}

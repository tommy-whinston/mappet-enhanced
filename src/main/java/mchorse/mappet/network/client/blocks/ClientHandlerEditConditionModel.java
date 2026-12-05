package mchorse.mappet.network.client.blocks;

import mchorse.mappet.client.gui.GuiMappetDashboard;
import mchorse.mappet.network.common.blocks.PacketEditConditionModel;
import mchorse.mappet.tile.TileConditionModel;
import mchorse.mappet.utils.WorldUtils;
import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.block.entity.BlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ClientHandlerEditConditionModel extends ClientMessageHandler<PacketEditConditionModel>
{
    @Override
    @Environment(EnvType.CLIENT)
    public void run(ClientPlayerEntity player, PacketEditConditionModel message)
    {
        BlockEntity tile = WorldUtils.getBlockEntity(player.getWorld(), message.pos);

        if (!(tile instanceof TileConditionModel))
        {
            return;
        }

        TileConditionModel tileConditionModel = (TileConditionModel) tile;

        GuiMappetDashboard dashboard = GuiMappetDashboard.get(MinecraftClient.getInstance());
        Screen screen = MinecraftClient.getInstance().currentScreen;

        if (message.isEdit)
        {
            tileConditionModel.fill(message.tag);

            dashboard.panels.setPanel(dashboard.conditionModel);
            dashboard.conditionModel.fill(tileConditionModel, true);

            MinecraftClient.getInstance().setScreen(dashboard);
        }
        else if (!dashboard.equals(screen) || !dashboard.panels.view.delegate.equals(dashboard.conditionModel))
        {
            AbstractMorph morph = MorphManager.INSTANCE.morphFromNBT(message.tag.getCompound("morph"));

            tileConditionModel.isGlobal = message.tag.getBoolean("global");
            tileConditionModel.isShadow = message.tag.getBoolean("shadow");

            if (tileConditionModel.entity == null)
            {
                tileConditionModel.createEntity(player.getWorld());
            }

            if (tileConditionModel.entity.morph.get() == null || !tileConditionModel.entity.morph.get().equals(morph))
            {
                tileConditionModel.entity.morph.set(null);
                tileConditionModel.entity.morph(morph, true);
                tileConditionModel.entity.age = 0;
            }
        }
    }
}
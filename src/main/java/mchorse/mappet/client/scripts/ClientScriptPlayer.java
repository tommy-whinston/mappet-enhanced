package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptPlayer;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.code.mappet.MappetStates;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIContext;
import mchorse.mappet.api.scripts.code.mappet.MappetUIContext;
import mchorse.mappet.api.ui.UIContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;

public class ClientScriptPlayer implements IScriptPlayer
{
    private final ClientPlayerEntity player;
    private final String script;
    private final String function;
    private final UIContext uiContext;

    public ClientScriptPlayer(ClientPlayerEntity player)
    {
        this(player, "", "", null);
    }

    public ClientScriptPlayer(ClientPlayerEntity player, String script, String function, UIContext uiContext)
    {
        this.player = player;
        this.script = script == null ? "" : script;
        this.function = function == null ? "" : function;
        this.uiContext = uiContext;
    }

    @Override
    public String getName()
    {
        return this.player.getName().getString();
    }

    @Override
    public String getUUID()
    {
        return this.player.getUuidAsString();
    }

    @Override
    public ScriptVector getPosition()
    {
        return new ScriptVector(this.player.getX(), this.player.getY(), this.player.getZ());
    }

    @Override
    public float getYaw()
    {
        return this.player.getYaw();
    }

    @Override
    public float getPitch()
    {
        return this.player.getPitch();
    }

    @Override
    public IScriptWorld getWorld()
    {
        return new ClientScriptWorld((ClientWorld) this.player.getWorld());
    }

    @Override
    public void send(String message)
    {
        this.player.sendMessage(Text.literal(message), false);
    }

    @Override
    public int getGameMode()
    {
        return net.minecraft.client.MinecraftClient.getInstance().interactionManager.getCurrentGameMode().getId();
    }

    @Override
    public IMappetUIContext getUIContext()
    {
        return this.uiContext == null ? null : new MappetUIContext(this.uiContext);
    }

    @Override
    public void openUI(IMappetUIBuilder builder)
    {
        ClientUI.open(this.player, builder, this.script, this.function);
    }

    @Override
    public void closeUI()
    {
        ClientUI.close();
    }

    @Override
    public IMappetStates getStates()
    {
        return new MappetStates(ClientScriptManager.get().getStates());
    }
}

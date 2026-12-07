package mchorse.mappet.client.scripts;

import mchorse.mappet.api.scripts.client.user.IScriptPlayer;
import mchorse.mappet.api.scripts.client.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;

public class ClientScriptPlayer implements IScriptPlayer
{
    private final ClientPlayerEntity player;

    public ClientScriptPlayer(ClientPlayerEntity player)
    {
        this.player = player;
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
}

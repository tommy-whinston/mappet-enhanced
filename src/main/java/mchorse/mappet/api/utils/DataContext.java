package mchorse.mappet.api.utils;

import mchorse.mappet.Mappet;
import mchorse.mappet.entities.EntityNpc;
import mchorse.mappet.utils.ExpressionRewriter;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class DataContext
{
    public static final ExpressionRewriter REWRITER = new ExpressionRewriter();

    public MinecraftServer server;
    public World world;
    public BlockPos pos;
    public Entity subject;
    public Entity object;

    private boolean canceled;

    private TriggerSender sender;
    private Map<String, Object> values = new HashMap<String, Object>();

    public DataContext(Entity subject, Entity object)
    {
        this(subject.getWorld());

        this.subject = subject;
        this.object = object;

        this.setup();
    }

    public DataContext(Entity subject)
    {
        this(subject.getWorld());

        this.subject = subject;
        this.setup();
    }

    public DataContext(World world)
    {
        this(world.getServer());

        this.world = world;
    }

    public DataContext(World world, BlockPos pos)
    {
        this(world.getServer());

        this.world = world;
        this.pos = pos;
    }

    public DataContext(MinecraftServer server)
    {
        this.server = server;

        this.setup();
    }

    public void cancel()
    {
        this.cancel(true);
    }

    public void cancel(boolean canceled)
    {
        this.canceled = canceled;
    }

    public boolean isCanceled()
    {
        return this.canceled;
    }

    private void setup()
    {
        PlayerEntity player = this.getPlayer();
        EntityNpc npc = this.getNpc();

        this.set("subject", this.subject == null ? "" : this.subject.getUuidAsString());
        this.set("subject_name", this.subject == null ? "" : this.subject.getName().getString());
        this.set("object", this.object == null ? "" : this.object.getUuidAsString());
        this.set("object_name", this.object == null ? "" : this.object.getName().getString());
        this.set("player", player == null ? "" : player.getUuidAsString());
        this.set("player_name", player == null ? "" : player.getName().getString());
        this.set("npc", npc == null ? "" : npc.getUuidAsString());
        this.set("npc_name", npc == null ? "" : npc.getName().getString());

    }

    public DataContext set(String key, double value)
    {
        this.values.put(key, value);

        return this;
    }

    public DataContext set(String key, String value)
    {
        this.values.put(key, value);

        return this;
    }

    public DataContext parse(String nbt)
    {
        try
        {
            this.parse(StringNbtReader.parse(nbt));
        }
        catch (Exception e)
        {}

        return this;
    }

    public DataContext parse(NbtCompound tag)
    {
        for (String key : tag.getKeys())
        {
            NbtElement value = tag.get(key);

            if (value instanceof AbstractNbtNumber)
            {
                this.set(key, ((AbstractNbtNumber) value).doubleValue());
            }
            else if (value instanceof NbtString)
            {
                this.set(key, ((NbtString) value).asString());
            }
        }

        return this;
    }

    public Map<String, Object> getValues()
    {
        return this.values;
    }

    public Object getValue(String key)
    {
        return this.values.get(key);
    }

    public int execute(String command)
    {
        command = this.process(command);

        return this.server.getCommandManager().executeWithPrefix(this.getSender(), command);
    }

    public String process(String text)
    {
        /* Get rid off slash, even though it can be used, server API's like Mohist
         * seem to have problem with that, so this should automatically fix command
         * execution there */
        if (text.startsWith("/"))
        {
            text = text.substring(1);
        }

        if (!text.contains("${"))
        {
            return text;
        }

        return REWRITER.set(this).rewrite(text);
    }

    public PlayerEntity getPlayer()
    {
        if (this.subject instanceof PlayerEntity)
        {
            return (PlayerEntity) this.subject;
        }
        else if (this.object instanceof PlayerEntity)
        {
            return (PlayerEntity) this.object;
        }

        return null;
    }

    public EntityNpc getNpc()
    {
        if (this.subject instanceof EntityNpc)
        {
            return (EntityNpc) this.subject;
        }
        else if (this.object instanceof EntityNpc)
        {
            return (EntityNpc) this.object;
        }

        return null;
    }

    public Set<String> getKeys()
    {
        return this.values.keySet();
    }

    public ServerCommandSource getSender()
    {
        if (Mappet.eventUseServerForCommands.get())
        {
            return this.server.getCommandSource();
        }

        if (this.sender == null)
        {
            this.sender = new TriggerSender();
        }

        if (this.subject == null)
        {
            this.sender.set(this.server, this.world, this.pos);
        }
        else
        {
            this.sender.set(this.subject);
        }

        return this.sender.getSource();
    }

    public DataContext copy()
    {
        DataContext context = new DataContext(this.server);

        context.subject = this.subject;
        context.object = this.object;
        context.pos = this.pos;
        context.world = this.world;
        context.values.putAll(this.values);
        context.setup();

        return context;
    }
}

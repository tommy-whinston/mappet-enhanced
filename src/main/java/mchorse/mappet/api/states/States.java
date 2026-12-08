package mchorse.mappet.api.states;

import mchorse.mappet.Mappet;
import mchorse.mappet.events.StateChangedEvent;
import mchorse.mappet.utils.NBTToJsonLike;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtString;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;

import java.io.File;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * States allow to store values of the world that can be
 * used in events and etc.
 * to control logic and store arbitrary numerical values
 */
public class States implements INBTSerializable<NbtCompound>
{
    public static final String FACTIONS_PREFIX = "factions.";

    public Map<String, Object> values = new HashMap<String, Object>();

    private File file;
    private boolean clientSide;

    public States()
    {}

    public States(File file)
    {
        this.file = file;
    }

    protected void post(String id, Object previous, Object current)
    {
        Mappet.EVENT_BUS.post(new StateChangedEvent(this, id, previous, current));
    }

    public States clientSide()
    {
        this.clientSide = true;

        return this;
    }

    public boolean isClientSide()
    {
        return this.clientSide;
    }

    /* CRUD */

    public void add(String id, double value)
    {
        if (Double.isNaN(value)) return;

        Object previous = this.values.get(id);

        if (previous == null || previous instanceof Number)
        {
            double current = previous == null ? 0 : ((Number) previous).doubleValue();
            double next = current + value;

            if (previous != null && Double.compare(current, next) == 0)
            {
                return;
            }

            this.values.put(id, next);
            this.post(id, previous, value);
        }
    }

    public void setNumber(String id, double value)
    {
        if (Double.isNaN(value)) return;

        Object previous = this.values.get(id);

        if (previous instanceof Number && Double.compare(((Number) previous).doubleValue(), value) == 0)
        {
            return;
        }

        this.values.put(id, value);
        this.post(id, previous, value);
    }

    public void setString(String id, String value)
    {
        Object previous = this.values.get(id);

        if (Objects.equals(previous, value))
        {
            return;
        }

        this.values.put(id, value);
        this.post(id, previous, value);
    }

    public double getNumber(String id)
    {
        Object object = this.values.get(id);

        return object instanceof Number ? ((Number) object).doubleValue() : 0;
    }

    public boolean isNumber(String id)
    {
        Object object = this.values.get(id);

        return object instanceof Number;
    }

    public String getString(String id)
    {
        Object object = this.values.get(id);

        return object instanceof String ? (String) object : "";
    }

    public boolean isString(String id)
    {
        Object object = this.values.get(id);

        return object instanceof String;
    }

    public boolean reset(String id)
    {
        Object previous = this.values.remove(id);

        this.post(id, previous, null);

        return previous != null;
    }

    public boolean resetMasked(String id)
    {
        if (id.trim().equals("*"))
        {
            boolean wasEmpty = this.values.isEmpty();

            if (!wasEmpty)
            {
                this.clear();
            }

            return !wasEmpty;
        }

        if (id.contains("*"))
        {
            id = id.replaceAll("\\*", ".*");

            Pattern pattern = Pattern.compile("^" + id + "$");
            int size = this.values.size();

            this.values.keySet().removeIf(key -> pattern.matcher(key).matches());

            if (this.values.size() != size)
            {
                this.post(null, null, null);

                return true;
            }

            return false;
        }

        return this.reset(id);
    }

    public void clear()
    {
        this.values.clear();
        this.post(null, null, null);
    }

    public void copy(States states)
    {
        this.values.clear();
        this.values.putAll(states.values);

        this.post(null, null, null);
    }

    /* Faction convenience methods */

    public void addFactionScore(String id, int score, int defaultScore)
    {
        if (this.hasFaction(id))
        {
            this.add(FACTIONS_PREFIX + id, score);
        }
        else
        {
            this.setNumber(FACTIONS_PREFIX + id, defaultScore + score);
        }
    }

    public void setFactionScore(String id, int score)
    {
        this.setNumber(FACTIONS_PREFIX + id, score);
    }

    public int getFactionScore(String id)
    {
        return (int) this.getNumber(FACTIONS_PREFIX + id);
    }

    public boolean clearFactionScore(String id)
    {
        return this.reset(FACTIONS_PREFIX + id);
    }

    public void clearAllFactionScores()
    {
        this.values.keySet().removeIf((key) -> key.startsWith(FACTIONS_PREFIX));
    }

    public boolean hasFaction(String id)
    {
        return this.values.containsKey(FACTIONS_PREFIX + id);
    }

    public Set<String> getFactionNames()
    {
        Set<String> factionNames = new HashSet<>();
        for (String key : this.values.keySet())
        {
            if (key.startsWith(FACTIONS_PREFIX))
            {
                factionNames.add(key.replace(FACTIONS_PREFIX, ""));
            }
        }
        return factionNames;
    }

    /* NBT */

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        for (Map.Entry<String, Object> entry : this.values.entrySet())
        {
            if (entry.getValue() instanceof Number)
            {
                tag.putDouble(entry.getKey(), ((Number) entry.getValue()).doubleValue());
            }
            else if (entry.getValue() instanceof String)
            {
                tag.putString(entry.getKey(), (String) entry.getValue());
            }
        }

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.values.clear();

        for (String key : tag.getKeys())
        {
            NbtElement base = tag.get(key);

            if (base.getType() == Constants.NBT.TAG_STRING)
            {
                this.values.put(key, ((NbtString) base).asString());
            }
            else if (base instanceof AbstractNbtNumber)
            {
                this.values.put(key, ((AbstractNbtNumber) base).doubleValue());
            }
        }
    }

    /* Deserialization and serialization */

    public void load()
    {
        if (!this.file.exists())
        {
            return;
        }

        try
        {
            this.deserializeNBT(NBTToJsonLike.read(this.file));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public boolean save()
    {
        try
        {
            File parent = this.file.getAbsoluteFile().getParentFile();
            File temp = new File(parent, this.file.getName() + ".tmp");

            parent.mkdirs();
            NBTToJsonLike.write(temp, this.serializeNBT());

            try
            {
                Files.move(temp.toPath(), this.file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException e)
            {
                Files.move(temp.toPath(), this.file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            return true;
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return false;
    }
}
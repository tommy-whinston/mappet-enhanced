package mchorse.mappet.api.states;

import mchorse.mappet.Mappet;
import mchorse.mappet.events.StateChangedEvent;
import mchorse.mappet.utils.NBTToJsonLike;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import mchorse.mappet.compat.Constants;
import mchorse.mappet.compat.INBTSerializable;

import java.io.File;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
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

    public Map<String, Object> values = new LinkedHashMap<String, Object>();

    private File file;
    private boolean clientSide;

    /* Batched state change notifications */
    private int batchDepth;
    private List<StateChangedEvent> pendingEvents;

    public States()
    {}

    public States(File file)
    {
        this.file = file;
    }

    protected void post(String id, Object previous, Object current)
    {
        if (this.batchDepth > 0)
        {
            if (this.pendingEvents == null)
            {
                this.pendingEvents = new ArrayList<StateChangedEvent>();
            }

            this.pendingEvents.add(new StateChangedEvent(this, id, copyValue(previous), copyValue(current)));

            return;
        }

        Mappet.EVENT_BUS.post(new StateChangedEvent(this, id, previous, current));
    }

    /**
     * Start collecting state change events. All changes made until the matching
     * {@link #endBatch()} call are posted in original order once the outermost
     * batch ends.
     */
    public void beginBatch()
    {
        if (this.batchDepth == 0)
        {
            this.pendingEvents = new ArrayList<StateChangedEvent>();
        }

        this.batchDepth++;
    }

    /**
     * Finish the current batch and flush queued state change events when no
     * more nested batches are active.
     */
    public void endBatch()
    {
        if (this.batchDepth <= 0)
        {
            return;
        }

        this.batchDepth--;

        if (this.batchDepth > 0)
        {
            return;
        }

        List<StateChangedEvent> pending = this.pendingEvents;

        this.pendingEvents = null;

        if (pending != null)
        {
            for (StateChangedEvent event : pending)
            {
                Mappet.EVENT_BUS.post(event);
            }
        }
    }

    /** Whether state change events are currently being batched. */
    public boolean isBatching()
    {
        return this.batchDepth > 0;
    }

    /** Run given action inside a batch and flush changes even when it throws. */
    public void runBatch(Runnable action)
    {
        this.beginBatch();

        try
        {
            if (action != null)
            {
                action.run();
            }
        }
        finally
        {
            this.endBatch();
        }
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
            this.post(id, previous, next);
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

    public void setBoolean(String id, boolean value)
    {
        if (id == null)
        {
            return;
        }

        Object previous = this.values.get(id);

        if (previous instanceof Boolean && ((Boolean) previous) == value)
        {
            return;
        }

        this.values.put(id, value);
        this.post(id, previous, value);
    }

    public boolean getBoolean(String id)
    {
        Object object = this.values.get(id);

        return object instanceof Boolean && (Boolean) object;
    }

    public boolean isBoolean(String id)
    {
        return this.values.get(id) instanceof Boolean;
    }

    public boolean toggle(String id)
    {
        boolean next = !this.getBoolean(id);

        this.setBoolean(id, next);

        return next;
    }

    public String getType(String id)
    {
        Object object = this.values.get(id);

        if (object instanceof Number)
        {
            return "number";
        }
        else if (object instanceof String)
        {
            return "string";
        }
        else if (object instanceof Boolean)
        {
            return "boolean";
        }
        else if (object instanceof List)
        {
            return "array";
        }
        else if (object instanceof Map)
        {
            return "object";
        }

        return "null";
    }

    /**
     * Sets a state value dispatching by runtime type. Passing {@code null}
     * removes the state.
     */
    public void setValue(String id, Object value)
    {
        if (id == null)
        {
            return;
        }

        if (value == null)
        {
            this.reset(id);
        }
        else if (value instanceof Boolean)
        {
            this.setBoolean(id, (Boolean) value);
        }
        else if (value instanceof Number)
        {
            this.setNumber(id, ((Number) value).doubleValue());
        }
        else if (value instanceof String)
        {
            this.setString(id, (String) value);
        }
        else if (value instanceof List)
        {
            this.setArray(id, (List<?>) value);
        }
        else if (value instanceof Map)
        {
            this.setObject(id, (Map<?, ?>) value);
        }
        else
        {
            this.setString(id, String.valueOf(value));
        }
    }

    public Map<String, Object> getAll()
    {
        Map<String, Object> copy = new LinkedHashMap<String, Object>();

        for (Map.Entry<String, Object> entry : this.values.entrySet())
        {
            copy.put(entry.getKey(), copyValue(entry.getValue()));
        }

        return copy;
    }

    public void setString(String id, String value)
    {
        if (value == null)
        {
            this.reset(id);

            return;
        }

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

    public void setArray(String id, List<?> value)
    {
        if (id == null || value == null)
        {
            return;
        }

        Object previous = this.values.get(id);
        Object copy = copyValue(value);

        if (Objects.equals(previous, copy))
        {
            return;
        }

        this.values.put(id, copy);
        this.post(id, previous, copy);
    }

    public void setObject(String id, Map<?, ?> value)
    {
        if (id == null || value == null)
        {
            return;
        }

        Object previous = this.values.get(id);
        Object copy = copyValue(value);

        if (Objects.equals(previous, copy))
        {
            return;
        }

        this.values.put(id, copy);
        this.post(id, previous, copy);
    }

    public List<Object> getArray(String id)
    {
        Object object = this.values.get(id);

        if (object instanceof List)
        {
            List<Object> copy = new ArrayList<Object>();

            for (Object item : (List<?>) object)
            {
                copy.add(copyValue(item));
            }

            return copy;
        }

        return new ArrayList<Object>();
    }

    public Map<String, Object> getObject(String id)
    {
        Object object = this.values.get(id);

        if (object instanceof Map)
        {
            Map<String, Object> copy = new LinkedHashMap<String, Object>();

            for (Map.Entry<?, ?> entry : ((Map<?, ?>) object).entrySet())
            {
                copy.put(String.valueOf(entry.getKey()), copyValue(entry.getValue()));
            }

            return copy;
        }

        return new LinkedHashMap<String, Object>();
    }

    public boolean isArray(String id)
    {
        return this.values.get(id) instanceof List;
    }

    public boolean isObject(String id)
    {
        return this.values.get(id) instanceof Map;
    }

    public boolean reset(String id)
    {
        if (!this.values.containsKey(id))
        {
            return false;
        }

        Object previous = this.values.remove(id);

        this.post(id, previous, null);

        return true;
    }

    private static Pattern maskPattern(String mask)
    {
        StringBuilder builder = new StringBuilder("^");
        String[] parts = mask.split("\\*", -1);

        for (int i = 0; i < parts.length; i++)
        {
            if (i > 0)
            {
                builder.append(".*");
            }

            builder.append(Pattern.quote(parts[i]));
        }

        builder.append("$");

        return Pattern.compile(builder.toString());
    }

    public Set<String> keysMasked(String mask)
    {
        Set<String> matched = new java.util.LinkedHashSet<String>();

        if (mask == null)
        {
            return matched;
        }

        Pattern pattern = maskPattern(mask);

        for (String key : this.values.keySet())
        {
            if (pattern.matcher(key).matches())
            {
                matched.add(key);
            }
        }

        return matched;
    }

    public boolean resetMasked(String id)
    {
        if (id == null)
        {
            return false;
        }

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
            Pattern pattern = maskPattern(id);
            List<String> matched = new ArrayList<String>();

            for (String key : this.values.keySet())
            {
                if (pattern.matcher(key).matches())
                {
                    matched.add(key);
                }
            }

            for (String key : matched)
            {
                Object previous = this.values.remove(key);

                this.post(key, previous, null);
            }

            return !matched.isEmpty();
        }

        return this.reset(id);
    }

    public void clear()
    {
        if (this.values.isEmpty())
        {
            return;
        }

        this.values.clear();
        this.post(null, null, null);
    }

    public void copy(States states)
    {
        this.values.clear();

        for (Map.Entry<String, Object> entry : states.values.entrySet())
        {
            this.values.put(entry.getKey(), copyValue(entry.getValue()));
        }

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
        List<String> keys = new ArrayList<String>();

        for (String key : this.values.keySet())
        {
            if (key.startsWith(FACTIONS_PREFIX))
            {
                keys.add(key);
            }
        }

        for (String key : keys)
        {
            Object previous = this.values.remove(key);

            this.post(key, previous, null);
        }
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
            Object value = entry.getValue();

            if (value instanceof Number)
            {
                tag.putDouble(entry.getKey(), ((Number) value).doubleValue());
            }
            else if (value instanceof String)
            {
                tag.putString(entry.getKey(), (String) value);
            }
            else if (value instanceof List || value instanceof Map || value instanceof Boolean)
            {
                tag.put(entry.getKey(), valueToNbt(value));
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
            Object value = decodeValue(base);

            if (value != null)
            {
                this.values.put(key, value);
            }
        }
    }

    /** Convert a state value to its NBT representation. */
    public static NbtElement valueToNbt(Object value)
    {
        if (value == null)
        {
            NbtCompound tag = new NbtCompound();
            tag.putString("$type", "null");
            return tag;
        }
        else if (value instanceof String)
        {
            return NbtString.of((String) value);
        }
        else if (value instanceof Boolean)
        {
            return NbtByte.of(((Boolean) value) ? (byte) 1 : (byte) 0);
        }
        else if (value instanceof Number)
        {
            return NbtDouble.of(((Number) value).doubleValue());
        }
        else if (value instanceof List)
        {
            NbtCompound tag = new NbtCompound();
            NbtList list = new NbtList();

            tag.putString("$type", "arr");

            for (Object item : (List<?>) value)
            {
                NbtCompound wrapper = new NbtCompound();
                wrapper.put("v", valueToNbt(item));
                list.add(wrapper);
            }

            tag.put("v", list);

            return tag;
        }
        else if (value instanceof Map)
        {
            NbtCompound tag = new NbtCompound();
            NbtCompound values = new NbtCompound();

            tag.putString("$type", "obj");

            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet())
            {
                values.put(String.valueOf(entry.getKey()), valueToNbt(entry.getValue()));
            }

            tag.put("v", values);

            return tag;
        }

        return NbtString.of(String.valueOf(value));
    }

    /** Decode a nested state value from NBT. */
    private static Object decodeValue(NbtElement base)
    {
        if (base == null)
        {
            return null;
        }
        if (base instanceof NbtString)
        {
            return ((NbtString) base).asString();
        }
        else if (base instanceof NbtByte)
        {
            byte value = ((NbtByte) base).byteValue();

            return value == 0 ? Boolean.FALSE : (value == 1 ? Boolean.TRUE : (double) value);
        }
        else if (base instanceof AbstractNbtNumber)
        {
            return ((AbstractNbtNumber) base).doubleValue();
        }
        else if (base instanceof NbtCompound)
        {
            NbtCompound tag = (NbtCompound) base;

            if (tag.contains("$type", Constants.NBT.TAG_STRING))
            {
                String type = tag.getString("$type");

                if ("null".equals(type))
                {
                    return null;
                }
                else if ("arr".equals(type))
                {
                    NbtList list = tag.getList("v", Constants.NBT.TAG_COMPOUND);
                    List<Object> result = new ArrayList<Object>(list.size());

                    for (int i = 0; i < list.size(); i++)
                    {
                        NbtCompound wrapper = list.getCompound(i);

                        result.add(wrapper.contains("v") ? decodeValue(wrapper.get("v")) : null);
                    }

                    return result;
                }
                else if ("obj".equals(type))
                {
                    NbtCompound values = tag.getCompound("v");
                    Map<String, Object> result = new LinkedHashMap<String, Object>();

                    for (String key : values.getKeys())
                    {
                        result.put(key, decodeValue(values.get(key)));
                    }

                    return result;
                }
            }

            Map<String, Object> result = new LinkedHashMap<String, Object>();

            for (String key : tag.getKeys())
            {
                result.put(key, decodeValue(tag.get(key)));
            }

            return result;
        }
        else if (base instanceof NbtList)
        {
            NbtList list = (NbtList) base;
            List<Object> result = new ArrayList<Object>(list.size());

            for (int i = 0; i < list.size(); i++)
            {
                result.add(decodeValue(list.get(i)));
            }

            return result;
        }

        return null;
    }

    /** Decode a raw NBT value into a plain Java state value. */
    public static Object valueFromNbt(NbtElement element)
    {
        return decodeValue(element);
    }

    public static Object copyValue(Object value)
    {
        if (value instanceof List)
        {
            List<Object> copy = new ArrayList<Object>();

            for (Object item : (List<?>) value)
            {
                copy.add(copyValue(item));
            }

            return copy;
        }
        else if (value instanceof Map)
        {
            Map<String, Object> copy = new LinkedHashMap<String, Object>();

            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet())
            {
                copy.put(String.valueOf(entry.getKey()), copyValue(entry.getValue()));
            }

            return copy;
        }
        else if (value instanceof Number)
        {
            return ((Number) value).doubleValue();
        }

        return value;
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
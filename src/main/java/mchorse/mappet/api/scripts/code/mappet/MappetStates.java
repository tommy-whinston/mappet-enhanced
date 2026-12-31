package mchorse.mappet.api.scripts.code.mappet;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import mchorse.mappet.api.scripts.code.ScriptNbtJS;
import mchorse.mappet.api.scripts.code.nbt.ScriptNBTCompound;
import mchorse.mappet.api.scripts.user.mappet.IMappetStates;
import mchorse.mappet.api.scripts.user.nbt.INBTCompound;
import mchorse.mappet.api.states.StateWatchManager;
import mchorse.mappet.api.states.States;
import mchorse.mappet.utils.ScriptUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MappetStates implements IMappetStates
{
    public States states;

    public MappetStates(States states)
    {
        this.states = states;
    }

    private static Object toJS(Object value)
    {
        return ScriptNbtJS.toJSValue(ScriptUtils.currentEngine(), value);
    }

    private static Object fromJS(Object value)
    {
        return ScriptNbtJS.fromJSValue(value);
    }

    @Override
    public double add(String id, double value)
    {
        this.states.add(id, value);

        return this.states.getNumber(id);
    }

    @Override
    public void setNumber(String id, double value)
    {
        this.states.setNumber(id, value);
    }

    @Override
    public void setString(String id, String value)
    {
        this.states.setString(id, value);
    }

    @Override
    public double getNumber(String id)
    {
        return this.states.getNumber(id);
    }

    @Override
    public boolean isNumber(String id)
    {
        return this.states.isNumber(id);
    }

    @Override
    public String getString(String id)
    {
        return this.states.getString(id);
    }

    @Override
    public boolean isString(String id)
    {
        return this.states.isString(id);
    }

    @Override
    public void setArr(String id, Object value)
    {
        Object converted = fromJS(value);

        if (converted instanceof List)
        {
            this.states.setArray(id, (List<?>) converted);
        }
    }

    @Override
    public Object getArr(String id)
    {
        return toJS(this.states.getArray(id));
    }

    @Override
    public boolean isArray(String id)
    {
        return this.states.isArray(id);
    }

    @Override
    public void setObj(String id, Object value)
    {
        Object converted = fromJS(value);

        if (converted instanceof Map)
        {
            this.states.setObject(id, (Map<?, ?>) converted);
        }
    }

    @Override
    public Object getObj(String id)
    {
        return toJS(this.states.getObject(id));
    }

    @Override
    public boolean isObject(String id)
    {
        return this.states.isObject(id);
    }

    @Override
    public void setBoolean(String id, boolean value)
    {
        this.states.setBoolean(id, value);
    }

    @Override
    public boolean getBoolean(String id)
    {
        return this.states.getBoolean(id);
    }

    @Override
    public boolean isBoolean(String id)
    {
        return this.states.isBoolean(id);
    }

    @Override
    public void set(String id, Object value)
    {
        this.states.setValue(id, fromJS(value));
    }

    @Override
    public Object get(String id)
    {
        Object value = this.states.values.get(id);

        return value == null ? null : toJS(value);
    }

    @Override
    public String getType(String id)
    {
        return this.states.getType(id);
    }

    @Override
    public Object getOr(String id, Object defaultValue)
    {
        return this.states.values.containsKey(id) ? this.get(id) : defaultValue;
    }

    @Override
    public void setIfAbsent(String id, Object value)
    {
        if (id != null && !this.states.values.containsKey(id))
        {
            this.set(id, value);
        }
    }

    @Override
    public boolean toggle(String id)
    {
        return this.states.toggle(id);
    }

    /* Array operations */

    private List<Object> editableArray(String id, boolean create)
    {
        if (id == null)
        {
            return null;
        }

        Object existing = this.states.values.get(id);

        if (existing == null)
        {
            return create ? new ArrayList<Object>() : null;
        }

        return existing instanceof List ? this.states.getArray(id) : null;
    }

    @Override
    public int arrLength(String id)
    {
        Object existing = this.states.values.get(id);

        return existing instanceof List ? ((List<?>) existing).size() : 0;
    }

    @Override
    public void push(String id, Object value)
    {
        List<Object> list = this.editableArray(id, true);

        if (list != null)
        {
            list.add(fromJS(value));
            this.states.setArray(id, list);
        }
    }

    @Override
    public Object pop(String id)
    {
        List<Object> list = this.editableArray(id, false);

        if (list == null || list.isEmpty())
        {
            return null;
        }

        Object removed = list.remove(list.size() - 1);

        this.states.setArray(id, list);

        return toJS(removed);
    }

    @Override
    public void unshift(String id, Object value)
    {
        List<Object> list = this.editableArray(id, true);

        if (list != null)
        {
            list.add(0, fromJS(value));
            this.states.setArray(id, list);
        }
    }

    @Override
    public Object shift(String id)
    {
        List<Object> list = this.editableArray(id, false);

        if (list == null || list.isEmpty())
        {
            return null;
        }

        Object removed = list.remove(0);

        this.states.setArray(id, list);

        return toJS(removed);
    }

    @Override
    public void removeAt(String id, int index)
    {
        List<Object> list = this.editableArray(id, false);

        if (list != null && index >= 0 && index < list.size())
        {
            list.remove(index);
            this.states.setArray(id, list);
        }
    }

    @Override
    public void insertAt(String id, int index, Object value)
    {
        if (index < 0)
        {
            return;
        }

        List<Object> list = this.editableArray(id, true);

        if (list != null)
        {
            list.add(Math.min(index, list.size()), fromJS(value));
            this.states.setArray(id, list);
        }
    }

    @Override
    public boolean arrContains(String id, Object value)
    {
        return this.arrIndexOf(id, value) >= 0;
    }

    @Override
    public int arrIndexOf(String id, Object value)
    {
        List<Object> list = this.editableArray(id, false);

        return list == null ? -1 : list.indexOf(fromJS(value));
    }

    @Override
    public void arrAddAll(String id, Object values)
    {
        Object converted = fromJS(values);

        if (!(converted instanceof List))
        {
            return;
        }

        List<Object> list = this.editableArray(id, true);

        if (list != null)
        {
            list.addAll((List<?>) converted);
            this.states.setArray(id, list);
        }
    }

    @Override
    public void arrSet(String id, int index, Object value)
    {
        List<Object> list = this.editableArray(id, false);

        if (list != null && index >= 0 && index < list.size())
        {
            list.set(index, fromJS(value));
            this.states.setArray(id, list);
        }
    }

    @Override
    public Object arrGet(String id, int index)
    {
        List<Object> list = this.editableArray(id, false);

        if (list == null || index < 0 || index >= list.size())
        {
            return null;
        }

        return toJS(list.get(index));
    }

    /* Object operations */

    private Map<String, Object> editableObject(String id, boolean create)
    {
        if (id == null)
        {
            return null;
        }

        Object existing = this.states.values.get(id);

        if (existing == null)
        {
            return create ? new LinkedHashMap<String, Object>() : null;
        }

        return existing instanceof Map ? this.states.getObject(id) : null;
    }

    @Override
    public boolean objHas(String id, String key)
    {
        Map<String, Object> map = this.editableObject(id, false);

        return map != null && key != null && map.containsKey(key);
    }

    @Override
    public Object objGet(String id, String key)
    {
        Map<String, Object> map = this.editableObject(id, false);

        if (map == null || key == null || !map.containsKey(key))
        {
            return null;
        }

        return toJS(map.get(key));
    }

    @Override
    public void objSet(String id, String key, Object value)
    {
        if (key == null)
        {
            return;
        }

        Map<String, Object> map = this.editableObject(id, true);

        if (map != null)
        {
            map.put(key, fromJS(value));
            this.states.setObject(id, map);
        }
    }

    @Override
    public void objRemove(String id, String key)
    {
        Map<String, Object> map = this.editableObject(id, false);

        if (map != null && key != null && map.containsKey(key))
        {
            map.remove(key);
            this.states.setObject(id, map);
        }
    }

    @Override
    public Set<String> objKeys(String id)
    {
        Map<String, Object> map = this.editableObject(id, false);

        return map == null ? new LinkedHashSet<String>() : new LinkedHashSet<String>(map.keySet());
    }

    @Override
    public int objSize(String id)
    {
        Map<String, Object> map = this.editableObject(id, false);

        return map == null ? 0 : map.size();
    }

    @Override
    public void objMerge(String id, Object values)
    {
        Object converted = fromJS(values);

        if (!(converted instanceof Map))
        {
            return;
        }

        Map<String, Object> map = this.editableObject(id, true);

        if (map != null)
        {
            mergeMaps(map, (Map<?, ?>) converted);
            this.states.setObject(id, map);
        }
    }

    private static void mergeMaps(Map<String, Object> target, Map<?, ?> source)
    {
        for (Map.Entry<?, ?> entry : source.entrySet())
        {
            String key = String.valueOf(entry.getKey());
            Object value = entry.getValue();
            Object existing = target.get(key);

            if (existing instanceof Map && value instanceof Map)
            {
                Map<String, Object> child = new LinkedHashMap<String, Object>();

                for (Map.Entry<?, ?> childEntry : ((Map<?, ?>) existing).entrySet())
                {
                    child.put(String.valueOf(childEntry.getKey()), childEntry.getValue());
                }

                mergeMaps(child, (Map<?, ?>) value);
                target.put(key, child);
            }
            else
            {
                target.put(key, States.copyValue(value));
            }
        }
    }

    /* Path operations */

    private static List<String> parsePath(String path)
    {
        List<String> segments = new ArrayList<String>();
        StringBuilder current = new StringBuilder();

        if (path == null)
        {
            return segments;
        }

        for (int i = 0; i < path.length(); i++)
        {
            char c = path.charAt(i);

            if (c == '.')
            {
                if (current.length() > 0)
                {
                    segments.add(current.toString());
                    current.setLength(0);
                }
            }
            else if (c == '[')
            {
                if (current.length() > 0)
                {
                    segments.add(current.toString());
                    current.setLength(0);
                }

                int end = path.indexOf(']', i);

                if (end < 0)
                {
                    current.append(path.substring(i));
                    break;
                }

                String inner = path.substring(i + 1, end).trim();

                if (!inner.isEmpty())
                {
                    segments.add(inner);
                }

                i = end;
            }
            else
            {
                current.append(c);
            }
        }

        if (current.length() > 0)
        {
            segments.add(current.toString());
        }

        return segments;
    }

    private static int indexOfSegment(String segment)
    {
        try
        {
            int index = Integer.parseInt(segment);

            return index >= 0 ? index : -1;
        }
        catch (NumberFormatException e)
        {
            return -1;
        }
    }

    private static Object newContainer(List<String> segments, int depth)
    {
        if (depth < segments.size() && indexOfSegment(segments.get(depth)) >= 0)
        {
            return new ArrayList<Object>();
        }

        return new LinkedHashMap<String, Object>();
    }

    private static Object getPathRaw(Object node, List<String> segments, int depth, boolean[] found)
    {
        if (depth == segments.size())
        {
            found[0] = true;

            return node;
        }

        String segment = segments.get(depth);

        if (node instanceof Map)
        {
            Map<?, ?> map = (Map<?, ?>) node;

            if (!map.containsKey(segment))
            {
                return null;
            }

            return getPathRaw(map.get(segment), segments, depth + 1, found);
        }
        else if (node instanceof List)
        {
            List<?> list = (List<?>) node;
            int index = indexOfSegment(segment);

            if (index < 0 || index >= list.size())
            {
                return null;
            }

            return getPathRaw(list.get(index), segments, depth + 1, found);
        }

        return null;
    }

    @SuppressWarnings("unchecked")
    private static boolean setPathInto(Object node, List<String> segments, int depth, Object value)
    {
        if (depth >= segments.size())
        {
            return false;
        }

        String segment = segments.get(depth);
        boolean last = depth == segments.size() - 1;

        if (node instanceof Map)
        {
            Map<String, Object> map = (Map<String, Object>) node;

            if (last)
            {
                map.put(segment, value);

                return true;
            }

            Object child = map.get(segment);

            if (child == null)
            {
                child = newContainer(segments, depth + 1);
                map.put(segment, child);
            }
            else if (!(child instanceof Map) && !(child instanceof List))
            {
                return false;
            }

            return setPathInto(child, segments, depth + 1, value);
        }
        else if (node instanceof List)
        {
            List<Object> list = (List<Object>) node;
            int index = indexOfSegment(segment);

            if (index < 0)
            {
                return false;
            }

            if (last)
            {
                while (list.size() <= index)
                {
                    list.add(null);
                }

                list.set(index, value);

                return true;
            }

            Object child;

            if (index < list.size())
            {
                child = list.get(index);

                if (!(child instanceof Map) && !(child instanceof List))
                {
                    return false;
                }
            }
            else
            {
                while (list.size() < index)
                {
                    list.add(null);
                }

                child = newContainer(segments, depth + 1);
                list.add(child);
            }

            return setPathInto(child, segments, depth + 1, value);
        }

        return false;
    }

    @SuppressWarnings("unchecked")
    private static boolean removePathFrom(Object node, List<String> segments, int depth)
    {
        if (depth >= segments.size())
        {
            return false;
        }

        String segment = segments.get(depth);
        boolean last = depth == segments.size() - 1;

        if (node instanceof Map)
        {
            Map<String, Object> map = (Map<String, Object>) node;

            if (!map.containsKey(segment))
            {
                return false;
            }

            if (last)
            {
                map.remove(segment);

                return true;
            }

            Object child = map.get(segment);

            return (child instanceof Map || child instanceof List) && removePathFrom(child, segments, depth + 1);
        }
        else if (node instanceof List)
        {
            List<Object> list = (List<Object>) node;
            int index = indexOfSegment(segment);

            if (index < 0 || index >= list.size())
            {
                return false;
            }

            if (last)
            {
                list.remove(index);

                return true;
            }

            Object child = list.get(index);

            return (child instanceof Map || child instanceof List) && removePathFrom(child, segments, depth + 1);
        }

        return false;
    }

    @Override
    public boolean hasPath(String id, String path)
    {
        List<String> segments = parsePath(path);

        if (segments.isEmpty())
        {
            return this.states.values.containsKey(id);
        }

        Object root = this.states.values.get(id);

        if (!(root instanceof Map) && !(root instanceof List))
        {
            return false;
        }

        boolean[] found = new boolean[] {false};

        getPathRaw(root, segments, 0, found);

        return found[0];
    }

    @Override
    public Object getPath(String id, String path)
    {
        List<String> segments = parsePath(path);

        if (segments.isEmpty())
        {
            return this.get(id);
        }

        Object root = this.states.values.get(id);

        if (!(root instanceof Map) && !(root instanceof List))
        {
            return null;
        }

        boolean[] found = new boolean[] {false};
        Object value = getPathRaw(root, segments, 0, found);

        return found[0] ? toJS(value) : null;
    }

    @Override
    public void setPath(String id, String path, Object value)
    {
        if (id == null)
        {
            return;
        }

        List<String> segments = parsePath(path);

        if (segments.isEmpty())
        {
            this.set(id, value);

            return;
        }

        Object raw = this.states.values.get(id);
        Object root;

        if (raw == null)
        {
            root = newContainer(segments, 0);
        }
        else if (raw instanceof Map || raw instanceof List)
        {
            root = States.copyValue(raw);
        }
        else
        {
            return;
        }

        if (setPathInto(root, segments, 0, fromJS(value)))
        {
            this.states.setValue(id, root);
        }
    }

    @Override
    public void removePath(String id, String path)
    {
        List<String> segments = parsePath(path);

        if (segments.isEmpty())
        {
            this.states.reset(id);

            return;
        }

        Object raw = this.states.values.get(id);

        if (!(raw instanceof Map) && !(raw instanceof List))
        {
            return;
        }

        Object root = States.copyValue(raw);

        if (removePathFrom(root, segments, 0))
        {
            this.states.setValue(id, root);
        }
    }

    /* Factions */

    @Override
    public int getFactionScore(String id)
    {
        return this.states.getFactionScore(id);
    }

    @Override
    public void setFactionScore(String id, int score)
    {
        this.states.setFactionScore(id, score);
    }

    @Override
    public void addFactionScore(String id, int score, int defaultScore)
    {
        this.states.addFactionScore(id, score, defaultScore);
    }

    @Override
    public boolean hasFaction(String id)
    {
        return this.states.hasFaction(id);
    }

    @Override
    public boolean clearFactionScore(String id)
    {
        return this.states.clearFactionScore(id);
    }

    @Override
    public Set<String> getFactions()
    {
        return new LinkedHashSet<String>(this.states.getFactionNames());
    }

    @Override
    public void clearAllFactionScores()
    {
        this.states.clearAllFactionScores();
    }

    @Override
    public Set<String> getFactionNames()
    {
        return new LinkedHashSet<String>(this.states.getFactionNames());
    }

    /* Bulk operations */

    @Override
    public int size()
    {
        return this.states.values.size();
    }

    @Override
    public boolean isEmpty()
    {
        return this.states.values.isEmpty();
    }

    @Override
    public Map<String, Object> getAll()
    {
        return this.states.getAll();
    }

    @Override
    public void setAll(Map<String, Object> values)
    {
        if (values == null)
        {
            return;
        }

        Object converted = fromJS(values);

        if (!(converted instanceof Map))
        {
            return;
        }

        this.states.beginBatch();

        try
        {
            this.states.clear();

            for (Map.Entry<?, ?> entry : ((Map<?, ?>) converted).entrySet())
            {
                this.states.setValue(String.valueOf(entry.getKey()), entry.getValue());
            }
        }
        finally
        {
            this.states.endBatch();
        }
    }

    @Override
    public void mergeAll(Map<String, Object> values)
    {
        if (values == null)
        {
            return;
        }

        Object converted = fromJS(values);

        if (!(converted instanceof Map))
        {
            return;
        }

        this.states.beginBatch();

        try
        {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) converted).entrySet())
            {
                this.states.setValue(String.valueOf(entry.getKey()), entry.getValue());
            }
        }
        finally
        {
            this.states.endBatch();
        }
    }

    @Override
    public Object copy(String id)
    {
        Object value = this.states.values.get(id);

        return value == null ? null : toJS(States.copyValue(value));
    }

    @Override
    public void copy(String fromId, String toId)
    {
        if (fromId == null || toId == null || fromId.equals(toId) || !this.states.values.containsKey(fromId))
        {
            return;
        }

        Object value = this.states.values.get(fromId);

        this.states.setValue(toId, States.copyValue(value));
    }

    @Override
    public void rename(String fromId, String toId)
    {
        if (fromId == null || toId == null || fromId.equals(toId) || !this.states.values.containsKey(fromId))
        {
            return;
        }

        Object value = this.states.values.get(fromId);

        this.states.reset(fromId);
        this.states.setValue(toId, value);
    }

    @Override
    public Set<String> keysMasked(String mask)
    {
        return this.states.keysMasked(mask);
    }

    /* Serialization */

    @Override
    public INBTCompound toNBT()
    {
        return new ScriptNBTCompound(this.states.serializeNBT());
    }

    @Override
    public void fromNBT(INBTCompound tag, boolean clear)
    {
        if (tag == null)
        {
            return;
        }

        States loaded = new States();

        loaded.deserializeNBT(tag.getNbtCompound());

        this.states.beginBatch();

        try
        {
            if (clear)
            {
                this.states.clear();
            }

            for (Map.Entry<String, Object> entry : loaded.values.entrySet())
            {
                this.states.setValue(entry.getKey(), entry.getValue());
            }
        }
        finally
        {
            this.states.endBatch();
        }
    }

    @Override
    public String toJson()
    {
        JsonObject object = new JsonObject();

        for (Map.Entry<String, Object> entry : this.states.values.entrySet())
        {
            object.add(entry.getKey(), toJsonElement(entry.getValue()));
        }

        return object.toString();
    }

    private static JsonElement toJsonElement(Object value)
    {
        if (value == null)
        {
            return JsonNull.INSTANCE;
        }
        else if (value instanceof Boolean)
        {
            return new JsonPrimitive((Boolean) value);
        }
        else if (value instanceof Number)
        {
            return new JsonPrimitive(((Number) value).doubleValue());
        }
        else if (value instanceof String)
        {
            return new JsonPrimitive((String) value);
        }
        else if (value instanceof List)
        {
            JsonArray array = new JsonArray();

            for (Object item : (List<?>) value)
            {
                array.add(toJsonElement(item));
            }

            return array;
        }
        else if (value instanceof Map)
        {
            JsonObject object = new JsonObject();

            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet())
            {
                object.add(String.valueOf(entry.getKey()), toJsonElement(entry.getValue()));
            }

            return object;
        }

        return new JsonPrimitive(String.valueOf(value));
    }

    private static Object fromJsonElement(JsonElement element)
    {
        if (element == null || element.isJsonNull())
        {
            return null;
        }
        else if (element.isJsonArray())
        {
            JsonArray array = element.getAsJsonArray();
            List<Object> list = new ArrayList<Object>(array.size());

            for (JsonElement item : array)
            {
                list.add(fromJsonElement(item));
            }

            return list;
        }
        else if (element.isJsonObject())
        {
            JsonObject object = element.getAsJsonObject();
            Map<String, Object> map = new LinkedHashMap<String, Object>();

            for (String key : object.keySet())
            {
                map.put(key, fromJsonElement(object.get(key)));
            }

            return map;
        }

        JsonPrimitive primitive = element.getAsJsonPrimitive();

        if (primitive.isBoolean())
        {
            return primitive.getAsBoolean();
        }
        else if (primitive.isNumber())
        {
            return primitive.getAsDouble();
        }

        return primitive.getAsString();
    }

    @Override
    public void fromJson(String json, boolean clear)
    {
        if (json == null)
        {
            return;
        }

        try
        {
            JsonElement parsed = JsonParser.parseString(json);

            if (parsed == null || !parsed.isJsonObject())
            {
                return;
            }

            JsonObject object = parsed.getAsJsonObject();
            Map<String, Object> values = new LinkedHashMap<String, Object>();

            for (String key : object.keySet())
            {
                values.put(key, fromJsonElement(object.get(key)));
            }

            this.states.beginBatch();

            try
            {
                if (clear)
                {
                    this.states.clear();
                }

                for (Map.Entry<String, Object> entry : values.entrySet())
                {
                    this.states.setValue(entry.getKey(), entry.getValue());
                }
            }
            finally
            {
                this.states.endBatch();
            }
        }
        catch (Exception ignored)
        {
        }
    }

    @Override
    public void reset(String id)
    {
        this.states.reset(id);
    }

    @Override
    public void resetMasked(String id)
    {
        this.states.resetMasked(id);
    }

    @Override
    public void clear()
    {
        this.states.clear();
    }

    @Override
    public boolean has(String id)
    {
        return this.states.values.containsKey(id);
    }

    @Override
    public Set<String> keys()
    {
        return new LinkedHashSet<String>(this.states.values.keySet());
    }

    @Override
    public int watch(String mask, String script, String function)
    {
        return StateWatchManager.watch(this.states, mask, script, function);
    }

    @Override
    public void unwatch(int handle)
    {
        StateWatchManager.unwatch(handle);
    }

    @Override
    public void beginBatch()
    {
        this.states.beginBatch();
    }

    @Override
    public void endBatch()
    {
        this.states.endBatch();
    }

    @Override
    public void runBatch(Runnable action)
    {
        this.states.runBatch(action);
    }
}

package mchorse.mappet.api.scripts.user.mappet;

import mchorse.mappet.api.scripts.user.nbt.INBTCompound;

import java.util.Map;
import java.util.Set;

/**
 * This interface represents Mappet states.
 *
 * <p>Depending on the side, states can belong to the server, a player, an NPC,
 * or the local client. Client states are stored locally in
 * {@code config/mappet/states/}, separately for every server and singleplayer
 * world. Server scripts can request values from the client using
 * {@code sendToClient} and receive them through the {@code client_data}
 * trigger with {@code sendToServer}.</p>
 *
 * <!-- SERVER -->
 * <pre>{@code
 *    function main(c)
 *    {
 *        var states = c.getServer().getStates();
 *
 *        // Do something with global states...
 *    }
 * }</pre>
 * <!-- /SERVER -->
 * <!-- CLIENT -->
 * <pre>{@code
 *    function main(c)
 *    {
 *        var states = c.getClient().getStates();
 *
 *        // Do something with client states...
 *    }
 * }</pre>
 * <!-- /CLIENT -->
 */
public interface IMappetStates
{
    /**
     * Add some value to existing state by ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getServer().getStates();
     *
     *    states.add("total_spending", 20);
     *    c.send("Total spending is now " + states.getNumber("total_spending"));
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates();
     *
     *    states.add("total_spending", 20);
     *    c.send("Total spending is now " + states.getNumber("total_spending"));
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return original value plus the provided value
     */
    public double add(String id, double value);

    /**
     * Set numeric value to existing state by ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getServer().getStates();
     *
     *    states.setNumber("total_spending", 1000000001);
     *    c.send("Total spending is now " + states.getNumber("total_spending"));
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates();
     *
     *    states.setNumber("total_spending", 1000000001);
     *    c.send("Total spending is now " + states.getNumber("total_spending"));
     * }</pre>
     * <!-- /CLIENT -->
     */
    public void setNumber(String id, double value);

    /**
     * Set string value to existing state by ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getSubject().getStates();
     *
     *    states.setString("name", "Jeff");
     *    c.getSubject().send("Your name is " + states.getString("name"));
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates();
     *
     *    states.setString("name", "Jeff");
     *    c.send("Your name is " + states.getString("name"));
     * }</pre>
     * <!-- /CLIENT -->
     */
    public void setString(String id, String value);

    /**
     * Get a numeric value of a state by given ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getServer().getStates();
     *
     *    c.send("Total spending is " + states.getNumber("total_spending"));
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates();
     *
     *    c.send("Total spending is " + states.getNumber("total_spending"));
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return state value, or 0 if no state found
     */
    public double getNumber(String id);

    /**
     * Check if a state instance of number.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getServer().getStates();
     *
     *    c.send("State is number: " + states.isNumber("state_number"));
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates();
     *
     *    c.send("State is number: " + states.isNumber("state_number"));
     * }</pre>
     * <!-- /CLIENT -->
     */
    public boolean isNumber(String id);

    /**
     * Get a string value of a state by given ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getSubject().getStates();
     *
     *    c.send("Your RPG class is: " + states.getString("class"));
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates();
     *
     *    c.send("Your RPG class is: " + states.getString("class"));
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return state value, or empty string if no state found
     */
    public String getString(String id);

    /**
     * Check if a state instance of string.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getServer().getStates();
     *
     *    c.send("State is string: " + states.isString("state_string"));
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates();
     *
     *    c.send("State is string: " + states.isString("state_string"));
     * }</pre>
     * <!-- /CLIENT -->
     */
    public boolean isString(String id);

    /**
     * Set an array (JavaScript array, list or NBT list) value to existing state by ID.
     *
     * <pre>{@code
     *    var states = c.getServer().getStates();
     *
     *    states.setArr("party", ["Steve", "Alex"])
     *    c.send(states.getArr("party")[0])
     * }</pre>
     */
    public void setArr(String id, Object value);

    /**
     * Get an array value of a state by given ID. Returns an empty array if the
     * state is missing or is not an array.
     */
    public Object getArr(String id);

    /**
     * Check if a state is an array.
     */
    public boolean isArray(String id);

    /**
     * Set an object (JavaScript object, map or NBT compound) value to existing state by ID.
     *
     * <pre>{@code
     *    var states = c.getServer().getStates();
     *
     *    states.setObj("player_stats", {kills: 3, deaths: 1})
     *    c.send(states.getObj("player_stats").kills)
     * }</pre>
     */
    public void setObj(String id, Object value);

    /**
     * Get an object value of a state by given ID. Returns an empty object if the
     * state is missing or is not an object.
     */
    public Object getObj(String id);

    /**
     * Check if a state is an object.
     */
    public boolean isObject(String id);

    /** Set a boolean value to state by ID. */
    public void setBoolean(String id, boolean value);

    /** Get a boolean value of state by ID, or false if it is not a boolean. */
    public boolean getBoolean(String id);

    /** Check if a state is a boolean. */
    public boolean isBoolean(String id);

    /**
     * Set state value of any supported type. Passing {@code null} removes the state.
     */
    public void set(String id, Object value);

    /** Get a state value converted to a JavaScript value, or null if missing. */
    public Object get(String id);

    /** Get state value type: "number", "string", "boolean", "array", "object" or "null". */
    public String getType(String id);

    /** Get state value or the provided default value when state is missing. */
    public Object getOr(String id, Object defaultValue);

    /** Set state value only when state with given ID doesn't exist. */
    public void setIfAbsent(String id, Object value);

    /** Toggle a boolean state and return its new value. */
    public boolean toggle(String id);

    /** Get length of an array state, or 0 when state is missing or not an array. */
    public int arrLength(String id);

    /** Append a value to the end of an array state. */
    public void push(String id, Object value);

    /** Remove and return the last value of an array state, or null when empty. */
    public Object pop(String id);

    /** Insert a value at the beginning of an array state. */
    public void unshift(String id, Object value);

    /** Remove and return the first value of an array state, or null when empty. */
    public Object shift(String id);

    /** Remove an array element at given index. */
    public void removeAt(String id, int index);

    /** Insert a value into an array state at given index. */
    public void insertAt(String id, int index, Object value);

    /** Check whether an array state contains the given value. */
    public boolean arrContains(String id, Object value);

    /** Get index of a value in an array state, or -1 when not found. */
    public int arrIndexOf(String id, Object value);

    /** Append all values from another array to an array state. */
    public void arrAddAll(String id, Object values);

    /** Set an array element at given index. */
    public void arrSet(String id, int index, Object value);

    /** Get an array element at given index, or null when out of bounds. */
    public Object arrGet(String id, int index);

    /** Check whether an object state has the given key. */
    public boolean objHas(String id, String key);

    /** Get an object state's value by key, or null when missing. */
    public Object objGet(String id, String key);

    /** Set an object state's value by key. */
    public void objSet(String id, String key, Object value);

    /** Remove a key from an object state. */
    public void objRemove(String id, String key);

    /** Get a copy of all keys of an object state. */
    public Set<String> objKeys(String id);

    /** Get number of keys in an object state. */
    public int objSize(String id);

    /** Merge values into an object state, recursively for nested objects. */
    public void objMerge(String id, Object values);

    /** Check whether a nested value exists at given path like "stats.kills" or "party.0.name". */
    public boolean hasPath(String id, String path);

    /** Get a nested value at given path, or null when missing. */
    public Object getPath(String id, String path);

    /** Set a nested value at given path, creating missing containers. */
    public void setPath(String id, String path, Object value);

    /** Remove a nested value at given path. */
    public void removePath(String id, String path);

    /** Get faction score of a faction state, or 0 when missing. */
    public int getFactionScore(String id);

    /** Set faction score of a faction state. */
    public void setFactionScore(String id, int score);

    /** Add to a faction score, using default score when faction state is missing. */
    public void addFactionScore(String id, int score, int defaultScore);

    /** Check whether a faction state exists. */
    public boolean hasFaction(String id);

    /** Remove a faction state and return whether it existed. */
    public boolean clearFactionScore(String id);

    /** Get names of all faction states. */
    public Set<String> getFactions();

    /** Remove all faction states. */
    public void clearAllFactionScores();

    /** Get names of all faction states (alias for getFactions()). */
    public Set<String> getFactionNames();

    /** Get number of states. */
    public int size();

    /** Check whether there are no states. */
    public boolean isEmpty();

    /** Get a copy of all states as a map. */
    public Map<String, Object> getAll();

    /** Replace all states with provided values. */
    public void setAll(Map<String, Object> values);

    /** Set or replace provided states without removing other states. */
    public void mergeAll(Map<String, Object> values);

    /** Get a copy of a state value. */
    public Object copy(String id);

    /** Copy a state value to another state ID. */
    public void copy(String fromId, String toId);

    /** Rename a state ID. */
    public void rename(String fromId, String toId);

    /** Get IDs of states matching given mask. */
    public Set<String> keysMasked(String mask);

    /** Serialize all states into an NBT compound. */
    public INBTCompound toNBT();

    /** Load states from NBT compound; clear replaces all states when true. */
    public void fromNBT(INBTCompound tag, boolean clear);

    /** Serialize all states into a JSON object string. */
    public String toJson();

    /** Load states from JSON string; clear replaces all states when true. */
    public void fromJson(String json, boolean clear);

    /**
     * Removes a state by given ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getServer().getStates();
     *
     *    // The city has been defaulted
     *    states.reset("total_spendings");
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates();
     *
     *    // The city has been defaulted
     *    states.reset("total_spendings");
     * }</pre>
     * <!-- /CLIENT -->
     */
    public void reset(String id);

    /**
     * Removes multiple states by using mask.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getServer().getStates();
     *
     *    // Remove all states that start with "regions."
     *    states.resetMasked("regions.*");
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates();
     *
     *    // Remove all states that start with "regions."
     *    states.resetMasked("regions.*");
     * }</pre>
     * <!-- /CLIENT -->
     */
    public void resetMasked(String id);

    /**
     * Remove all states.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getServer().getStates();
     *
     *    // Game over
     *    states.clear();
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates();
     *
     *    // Game over
     *    states.clear();
     * }</pre>
     * <!-- /CLIENT -->
     */
    public void clear();

    /**
     * Check whether state by given ID exists.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getSubject().getStates();
     *    var name = states.has("name") ? states.getString("name") : "Jeff";
     *
     *    c.getSubject().send("Your name is " + name);
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates();
     *    var name = states.has("name") ? states.getString("name") : "Jeff";
     *
     *    c.send("Your name is " + name);
     * }</pre>
     * <!-- /CLIENT -->
     */
    public boolean has(String id);

    /**
     * Get IDs of all states.
     *
     * <!-- SERVER -->
     * <pre>{@code
     *    var states = c.getSubject().getStates().keys();
     *
     *    for each (var key in states)
     *    {
     *        c.send("Server has state: " + key);
     *    }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     *    var states = c.getClient().getStates().keys();
     *
     *    for each (var key in states)
     *    {
     *        c.send("Client has state: " + key);
     *    }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public Set<String> keys();

    /**
     * Subscribe a script function to changes of states matching given mask
     * (for example {@code "quest.*"} or {@code "*"}).
     *
     * <p>When a matching state changes, given script function is called with a
     * normal event whose {@code key}, {@code previous} and {@code current}
     * values can be read with {@code c.getValue(...)}.</p>
     *
     * @return handle that can be passed to {@link #unwatch(int)}
     */
    public int watch(String mask, String script, String function);

    /** Remove a state change subscription by handle returned from {@link #watch(String, String, String)}. */
    public void unwatch(int handle);

    /**
     * Start collecting state change events. All changes made before
     * {@link #endBatch()} are dispatched when the outermost batch ends.
     */
    public void beginBatch();

    /** Finish the current batch and dispatch queued state change events. */
    public void endBatch();

    /** Run given callback inside a batch, flushing events afterwards even on error. */
    public void runBatch(Runnable action);
}

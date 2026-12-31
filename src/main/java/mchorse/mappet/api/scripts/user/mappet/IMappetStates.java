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
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *     var party = states.getArr("party");
     *
     *     for (var i = 0; i < party.length; i++)
     *     {
     *         c.send("Member: " + party[i]);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *     var party = states.getArr("party");
     *
     *     for (var i = 0; i < party.length; i++)
     *     {
     *         c.send("Member: " + party[i]);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return array state value converted to a JavaScript array
     */
    public Object getArr(String id);

    /**
     * Check if a state is an array.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     c.send("party is array: " + states.isArray("party"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     c.send("party is array: " + states.isArray("party"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return true if the state holds an array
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
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *
     *     var stats = states.getObj("player_stats");
     *
     *     c.send("Kills: " + stats.kills + ", deaths: " + stats.deaths);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *
     *     var stats = states.getObj("player_stats");
     *
     *     c.send("Kills: " + stats.kills + ", deaths: " + stats.deaths);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return object state value converted to a JavaScript object
     */
    public Object getObj(String id);

    /**
     * Check if a state is an object.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *     c.send("player_stats is object: " + states.isObject("player_stats"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *     c.send("player_stats is object: " + states.isObject("player_stats"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return true if the state holds an object
     */
    public boolean isObject(String id);

    /**
     * Set a boolean value to state by ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setBoolean("has_key", true);
     *     c.send("has_key: " + states.getBoolean("has_key"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setBoolean("has_key", true);
     *     c.send("has_key: " + states.getBoolean("has_key"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param value boolean value to store
     */
    public void setBoolean(String id, boolean value);

    /**
     * Get a boolean value of state by ID, or false if it is not a boolean.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setBoolean("has_key", true);
     *     c.send("has_key: " + states.getBoolean("has_key"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setBoolean("has_key", true);
     *     c.send("has_key: " + states.getBoolean("has_key"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return boolean state value, or false when missing or not a boolean
     */
    public boolean getBoolean(String id);

    /**
     * Check if a state is a boolean.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setBoolean("has_key", true);
     *     c.send("has_key is boolean: " + states.isBoolean("has_key"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setBoolean("has_key", true);
     *     c.send("has_key is boolean: " + states.isBoolean("has_key"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return true if the state holds a boolean
     */
    public boolean isBoolean(String id);

    /**
     * Set state value of any supported type. Passing {@code null} removes the state.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.set("coins", 250);
     *     states.set("class", "warrior");
     *     c.send("Coins: " + states.get("coins"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.set("coins", 250);
     *     states.set("class", "warrior");
     *     c.send("Coins: " + states.get("coins"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param value value to store, or {@code null} to remove the state
     */
    public void set(String id, Object value);

    /**
     * Get a state value converted to a JavaScript value, or null if missing.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.set("coins", 250);
     *     c.send("Coins: " + states.get("coins"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.set("coins", 250);
     *     c.send("Coins: " + states.get("coins"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return state value as a JavaScript value, or null when missing
     */
    public Object get(String id);

    /**
     * Get state value type: "number", "string", "boolean", "array", "object" or "null".
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.set("coins", 250);
     *     states.set("class", "warrior");
     *     c.send("coins: " + states.getType("coins") + ", class: " + states.getType("class"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.set("coins", 250);
     *     states.set("class", "warrior");
     *     c.send("coins: " + states.getType("coins") + ", class: " + states.getType("class"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return state type name
     */
    public String getType(String id);

    /**
     * Get state value or the provided default value when state is missing.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setNumber("coins", 250);
     *     c.send("Coins: " + states.getOr("coins", 0));
     *     c.send("Gems: " + states.getOr("gems", 0));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setNumber("coins", 250);
     *     c.send("Coins: " + states.getOr("coins", 0));
     *     c.send("Gems: " + states.getOr("gems", 0));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param defaultValue value returned when the state is missing
     * @return state value or the default value
     */
    public Object getOr(String id, Object defaultValue);

    /**
     * Set state value only when state with given ID doesn't exist.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setNumber("coins", 250);
     *     states.setIfAbsent("coins", 0);
     *     c.send("Coins: " + states.getNumber("coins")); // 250
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setNumber("coins", 250);
     *     states.setIfAbsent("coins", 0);
     *     c.send("Coins: " + states.getNumber("coins")); // 250
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param value value to store when the state is missing
     */
    public void setIfAbsent(String id, Object value);

    /**
     * Toggle a boolean state and return its new value.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setBoolean("lamp_on", false);
     *
     *     var enabled = states.toggle("lamp_on");
     *
     *     c.send("Lamp on: " + enabled); // true
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setBoolean("lamp_on", false);
     *
     *     var enabled = states.toggle("lamp_on");
     *
     *     c.send("Lamp on: " + enabled); // true
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return new boolean value after toggling
     */
    public boolean toggle(String id);

    /**
     * Get length of an array state, or 0 when state is missing or not an array.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     c.send("Party length: " + states.arrLength("party"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     c.send("Party length: " + states.arrLength("party"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return number of elements in the array state
     */
    public int arrLength(String id);

    /**
     * Append a value to the end of an array state.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve"]);
     *     states.push("party", "Alex");
     *
     *     c.send("Party size: " + states.arrLength("party")); // 2
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve"]);
     *     states.push("party", "Alex");
     *
     *     c.send("Party size: " + states.arrLength("party")); // 2
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param value value to append
     */
    public void push(String id, Object value);

    /**
     * Remove and return the last value of an array state, or null when empty.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *
     *     var last = states.pop("party");
     *
     *     c.send("Removed: " + last + ", left: " + states.arrLength("party"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *
     *     var last = states.pop("party");
     *
     *     c.send("Removed: " + last + ", left: " + states.arrLength("party"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return removed last value, or null when the array is empty or missing
     */
    public Object pop(String id);

    /**
     * Insert a value at the beginning of an array state.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Alex"]);
     *     states.unshift("party", "Steve");
     *
     *     c.send("First member: " + states.arrGet("party", 0)); // Steve
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Alex"]);
     *     states.unshift("party", "Steve");
     *
     *     c.send("First member: " + states.arrGet("party", 0)); // Steve
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param value value to insert at the beginning
     */
    public void unshift(String id, Object value);

    /**
     * Remove and return the first value of an array state, or null when empty.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *
     *     var first = states.shift("party");
     *
     *     c.send("Removed: " + first + ", left: " + states.arrLength("party"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *
     *     var first = states.shift("party");
     *
     *     c.send("Removed: " + first + ", left: " + states.arrLength("party"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return removed first value, or null when the array is empty or missing
     */
    public Object shift(String id);

    /**
     * Remove an array element at given index.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex", "Diana"]);
     *     states.removeAt("party", 1);
     *
     *     c.send("Second member: " + states.arrGet("party", 1)); // Diana
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex", "Diana"]);
     *     states.removeAt("party", 1);
     *
     *     c.send("Second member: " + states.arrGet("party", 1)); // Diana
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param index zero-based index of the element to remove
     */
    public void removeAt(String id, int index);

    /**
     * Insert a value into an array state at given index.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve", "Diana"]);
     *     states.insertAt("party", 1, "Alex");
     *
     *     c.send("Second member: " + states.arrGet("party", 1)); // Alex
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve", "Diana"]);
     *     states.insertAt("party", 1, "Alex");
     *
     *     c.send("Second member: " + states.arrGet("party", 1)); // Alex
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param index zero-based insertion index
     * @param value value to insert
     */
    public void insertAt(String id, int index, Object value);

    /**
     * Check whether an array state contains the given value.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     c.send("Has Alex: " + states.arrContains("party", "Alex"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     c.send("Has Alex: " + states.arrContains("party", "Alex"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param value value to search for
     * @return true if the array contains the value
     */
    public boolean arrContains(String id, Object value);

    /**
     * Get index of a value in an array state, or -1 when not found.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     c.send("Alex index: " + states.arrIndexOf("party", "Alex")); // 1
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     c.send("Alex index: " + states.arrIndexOf("party", "Alex")); // 1
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param value value to search for
     * @return zero-based index, or -1 when not found
     */
    public int arrIndexOf(String id, Object value);

    /**
     * Append all values from another array to an array state.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve"]);
     *     states.arrAddAll("party", ["Alex", "Diana"]);
     *
     *     c.send("Party size: " + states.arrLength("party")); // 3
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve"]);
     *     states.arrAddAll("party", ["Alex", "Diana"]);
     *
     *     c.send("Party size: " + states.arrLength("party")); // 3
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param values array whose values should be appended
     */
    public void arrAddAll(String id, Object values);

    /**
     * Set an array element at given index.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     states.arrSet("party", 1, "Diana");
     *
     *     c.send("Second member: " + states.arrGet("party", 1)); // Diana
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     states.arrSet("party", 1, "Diana");
     *
     *     c.send("Second member: " + states.arrGet("party", 1)); // Diana
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param index zero-based index of the element to replace
     * @param value new value for the element
     */
    public void arrSet(String id, int index, Object value);

    /**
     * Get an array element at given index, or null when out of bounds.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     c.send("First member: " + states.arrGet("party", 0));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *     c.send("First member: " + states.arrGet("party", 0));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param index zero-based element index
     * @return element at the given index, or null when out of bounds
     */
    public Object arrGet(String id, int index);

    /**
     * Check whether an object state has the given key.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *     c.send("Has kills: " + states.objHas("player_stats", "kills"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *     c.send("Has kills: " + states.objHas("player_stats", "kills"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param key object key to check
     * @return true if the object contains the key
     */
    public boolean objHas(String id, String key);

    /**
     * Get an object state's value by key, or null when missing.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *     c.send("Kills: " + states.objGet("player_stats", "kills"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *     c.send("Kills: " + states.objGet("player_stats", "kills"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param key object key
     * @return value under the key, or null when missing
     */
    public Object objGet(String id, String key);

    /**
     * Set an object state's value by key.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3 });
     *     states.objSet("player_stats", "deaths", 1);
     *
     *     c.send("Deaths: " + states.objGet("player_stats", "deaths"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3 });
     *     states.objSet("player_stats", "deaths", 1);
     *
     *     c.send("Deaths: " + states.objGet("player_stats", "deaths"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param key object key
     * @param value value to store under the key
     */
    public void objSet(String id, String key, Object value);

    /**
     * Remove a key from an object state.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *     states.objRemove("player_stats", "deaths");
     *
     *     c.send("Has deaths: " + states.objHas("player_stats", "deaths")); // false
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *     states.objRemove("player_stats", "deaths");
     *
     *     c.send("Has deaths: " + states.objHas("player_stats", "deaths")); // false
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param key object key to remove
     */
    public void objRemove(String id, String key);

    /**
     * Get a copy of all keys of an object state.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *
     *     var keys = states.objKeys("player_stats");
     *
     *     for each (var key in keys)
     *     {
     *         c.send("Key: " + key);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *
     *     var keys = states.objKeys("player_stats");
     *
     *     for each (var key in keys)
     *     {
     *         c.send("Key: " + key);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return set of object keys
     */
    public Set<String> objKeys(String id);

    /**
     * Get number of keys in an object state.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *     c.send("Keys in player_stats: " + states.objSize("player_stats"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, deaths: 1 });
     *     c.send("Keys in player_stats: " + states.objSize("player_stats"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return number of keys, or 0 when the state is missing or not an object
     */
    public int objSize(String id);

    /**
     * Merge values into an object state, recursively for nested objects.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, stats: { speed: 1 } });
     *     states.objMerge("player_stats", { deaths: 1, stats: { luck: 2 } });
     *
     *     c.send("Deaths: " + states.objGet("player_stats", "deaths"));
     *     c.send("Luck: " + states.getPath("player_stats", "stats.luck"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, stats: { speed: 1 } });
     *     states.objMerge("player_stats", { deaths: 1, stats: { luck: 2 } });
     *
     *     c.send("Deaths: " + states.objGet("player_stats", "deaths"));
     *     c.send("Luck: " + states.getPath("player_stats", "stats.luck"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param values object whose values should be merged into the state
     */
    public void objMerge(String id, Object values);

    /**
     * Check whether a nested value exists at given path like "stats.kills" or "party.0.name".
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, stats: { speed: 1 } });
     *
     *     c.send("Has stats.speed: " + states.hasPath("player_stats", "stats.speed"));
     *     c.send("Has stats.luck: " + states.hasPath("player_stats", "stats.luck"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, stats: { speed: 1 } });
     *
     *     c.send("Has stats.speed: " + states.hasPath("player_stats", "stats.speed"));
     *     c.send("Has stats.luck: " + states.hasPath("player_stats", "stats.luck"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param path dot/bracket-separated path to the nested value
     * @return true if the nested value exists
     */
    public boolean hasPath(String id, String path);

    /**
     * Get a nested value at given path, or null when missing.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, stats: { speed: 1 } });
     *     c.send("Speed: " + states.getPath("player_stats", "stats.speed"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, stats: { speed: 1 } });
     *     c.send("Speed: " + states.getPath("player_stats", "stats.speed"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param path dot/bracket-separated path to the nested value
     * @return nested value, or null when missing
     */
    public Object getPath(String id, String path);

    /**
     * Set a nested value at given path, creating missing containers.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3 });
     *     states.setPath("player_stats", "stats.speed", 1.5);
     *
     *     c.send("Speed: " + states.getPath("player_stats", "stats.speed"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3 });
     *     states.setPath("player_stats", "stats.speed", 1.5);
     *
     *     c.send("Speed: " + states.getPath("player_stats", "stats.speed"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param path dot/bracket-separated path to the nested value
     * @param value value to store
     */
    public void setPath(String id, String path, Object value);

    /**
     * Remove a nested value at given path.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, stats: { speed: 1 } });
     *     states.removePath("player_stats", "stats.speed");
     *
     *     c.send("Has stats.speed: " + states.hasPath("player_stats", "stats.speed")); // false
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setObj("player_stats", { kills: 3, stats: { speed: 1 } });
     *     states.removePath("player_stats", "stats.speed");
     *
     *     c.send("Has stats.speed: " + states.hasPath("player_stats", "stats.speed")); // false
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @param path dot/bracket-separated path to the nested value
     */
    public void removePath(String id, String path);

    /**
     * Get faction score of a faction state, or 0 when missing.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     c.send("Guards score: " + states.getFactionScore("guards"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     c.send("Guards score: " + states.getFactionScore("guards"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id faction ID
     * @return faction score, or 0 when the faction state is missing
     */
    public int getFactionScore(String id);

    /**
     * Set faction score of a faction state.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     c.send("Guards score: " + states.getFactionScore("guards"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     c.send("Guards score: " + states.getFactionScore("guards"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id faction ID
     * @param score faction score to store
     */
    public void setFactionScore(String id, int score);

    /**
     * Add to a faction score, using default score when faction state is missing.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     states.addFactionScore("guards", 10, 0);
     *
     *     c.send("Guards score: " + states.getFactionScore("guards")); // 35
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     states.addFactionScore("guards", 10, 0);
     *
     *     c.send("Guards score: " + states.getFactionScore("guards")); // 35
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id faction ID
     * @param score amount to add
     * @param defaultScore starting score used when the faction state doesn't exist
     */
    public void addFactionScore(String id, int score, int defaultScore);

    /**
     * Check whether a faction state exists.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     c.send("Has guards: " + states.hasFaction("guards"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     c.send("Has guards: " + states.hasFaction("guards"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id faction ID
     * @return true if the faction state exists
     */
    public boolean hasFaction(String id);

    /**
     * Remove a faction state and return whether it existed.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *
     *     var removed = states.clearFactionScore("guards");
     *
     *     c.send("Removed guards: " + removed); // true
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *
     *     var removed = states.clearFactionScore("guards");
     *
     *     c.send("Removed guards: " + removed); // true
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id faction ID
     * @return true if the faction state existed and was removed
     */
    public boolean clearFactionScore(String id);

    /**
     * Get names of all faction states.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     states.setFactionScore("merchants", 10);
     *
     *     for each (var faction in states.getFactions())
     *     {
     *         c.send(faction + ": " + states.getFactionScore(faction));
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     states.setFactionScore("merchants", 10);
     *
     *     for each (var faction in states.getFactions())
     *     {
     *         c.send(faction + ": " + states.getFactionScore(faction));
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return set of faction IDs
     */
    public Set<String> getFactions();

    /**
     * Remove all faction states.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     states.clearAllFactionScores();
     *
     *     c.send("Has guards: " + states.hasFaction("guards")); // false
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *     states.clearAllFactionScores();
     *
     *     c.send("Has guards: " + states.hasFaction("guards")); // false
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public void clearAllFactionScores();

    /**
     * Get names of all faction states (alias for getFactions()).
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *
     *     for each (var name in states.getFactionNames())
     *     {
     *         c.send("Faction: " + name);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setFactionScore("guards", 25);
     *
     *     for each (var name in states.getFactionNames())
     *     {
     *         c.send("Faction: " + name);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return set of faction IDs
     */
    public Set<String> getFactionNames();

    /**
     * Get number of states.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.setString("class", "warrior");
     *
     *     c.send("State count: " + states.size());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.setString("class", "warrior");
     *
     *     c.send("State count: " + states.size());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return number of stored states
     */
    public int size();

    /**
     * Check whether there are no states.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.clear();
     *     c.send("States empty: " + states.isEmpty());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.clear();
     *     c.send("States empty: " + states.isEmpty());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return true if there are no states
     */
    public boolean isEmpty();

    /**
     * Get a copy of all states as a map.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.setString("class", "warrior");
     *
     *     var all = states.getAll();
     *
     *     for each (var key in all.keySet())
     *     {
     *         c.send(key + " = " + all.get(key));
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.setString("class", "warrior");
     *
     *     var all = states.getAll();
     *
     *     for each (var key in all.keySet())
     *     {
     *         c.send(key + " = " + all.get(key));
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return map containing copies of all states
     */
    public Map<String, Object> getAll();

    /**
     * Replace all states with provided values.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setAll({ coins: 100, class: "warrior" });
     *     c.send("Coins: " + states.getNumber("coins"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setAll({ coins: 100, class: "warrior" });
     *     c.send("Coins: " + states.getNumber("coins"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param values map or JavaScript object with new state values
     */
    public void setAll(Map<String, Object> values);

    /**
     * Set or replace provided states without removing other states.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.mergeAll({ class: "warrior", level: 2 });
     *
     *     c.send("Coins: " + states.getNumber("coins") + ", class: " + states.getString("class"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.mergeAll({ class: "warrior", level: 2 });
     *
     *     c.send("Coins: " + states.getNumber("coins") + ", class: " + states.getString("class"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param values map or JavaScript object with state values to merge
     */
    public void mergeAll(Map<String, Object> values);

    /**
     * Get a copy of a state value.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *
     *     var copy = states.copy("party");
     *
     *     states.push("party", "Diana");
     *     c.send("Original: " + states.arrLength("party") + ", copy: " + copy.length);
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setArr("party", ["Steve", "Alex"]);
     *
     *     var copy = states.copy("party");
     *
     *     states.push("party", "Diana");
     *     c.send("Original: " + states.arrLength("party") + ", copy: " + copy.length);
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param id state ID
     * @return deep copy of the state value, or null when missing
     */
    public Object copy(String id);

    /**
     * Copy a state value to another state ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.copy("coins", "coins_backup");
     *
     *     c.send("Backup: " + states.getNumber("coins_backup"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.copy("coins", "coins_backup");
     *
     *     c.send("Backup: " + states.getNumber("coins_backup"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param fromId source state ID
     * @param toId destination state ID
     */
    public void copy(String fromId, String toId);

    /**
     * Rename a state ID.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.rename("coins", "gold");
     *
     *     c.send("Has coins: " + states.has("coins") + ", gold: " + states.getNumber("gold"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.rename("coins", "gold");
     *
     *     c.send("Has coins: " + states.has("coins") + ", gold: " + states.getNumber("gold"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param fromId existing state ID
     * @param toId new state ID
     */
    public void rename(String fromId, String toId);

    /**
     * Get IDs of states matching given mask.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setNumber("region.spawn", 1);
     *     states.setNumber("region.market", 2);
     *
     *     var keys = states.keysMasked("region.*");
     *
     *     for each (var key in keys)
     *     {
     *         c.send("Matching key: " + key);
     *     }
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setNumber("region.spawn", 1);
     *     states.setNumber("region.market", 2);
     *
     *     var keys = states.keysMasked("region.*");
     *
     *     for each (var key in keys)
     *     {
     *         c.send("Matching key: " + key);
     *     }
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param mask key mask where {@code *} matches any sequence of characters
     * @return set of matching state IDs
     */
    public Set<String> keysMasked(String mask);

    /**
     * Serialize all states into an NBT compound.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setNumber("coins", 100);
     *
     *     var tag = states.toNBT();
     *
     *     c.send(tag.stringify());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setNumber("coins", 100);
     *
     *     var tag = states.toNBT();
     *
     *     c.send(tag.stringify());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return NBT compound containing all states
     */
    public INBTCompound toNBT();

    /**
     * Load states from NBT compound; clear replaces all states when true.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *     var snapshot = states.toNBT();
     *
     *     states.setNumber("coins", 0);
     *     states.fromNBT(snapshot, true);
     *
     *     c.send("Restored coins: " + states.getNumber("coins"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *     var snapshot = states.toNBT();
     *
     *     states.setNumber("coins", 0);
     *     states.fromNBT(snapshot, true);
     *
     *     c.send("Restored coins: " + states.getNumber("coins"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param tag NBT compound produced by {@link #toNBT()}
     * @param clear true to remove existing states before loading
     */
    public void fromNBT(INBTCompound tag, boolean clear);

    /**
     * Serialize all states into a JSON object string.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.setString("class", "warrior");
     *
     *     c.send(states.toJson());
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.setNumber("coins", 100);
     *     states.setString("class", "warrior");
     *
     *     c.send(states.toJson());
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @return JSON object string containing all states
     */
    public String toJson();

    /**
     * Load states from JSON string; clear replaces all states when true.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.fromJson('{"coins": 250, "class": "warrior"}', true);
     *     c.send("Coins: " + states.getNumber("coins"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.fromJson('{"coins": 250, "class": "warrior"}', true);
     *     c.send("Coins: " + states.getNumber("coins"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param json JSON object string to load
     * @param clear true to remove existing states before loading
     */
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
     * Start collecting state change events. All changes made before
     * {@link #endBatch()} are dispatched when the outermost batch ends.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.beginBatch();
     *     states.setNumber("coins", 100);
     *     states.setNumber("gems", 50);
     *     states.endBatch();
     *
     *     c.send("Batch finished");
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.beginBatch();
     *     states.setNumber("coins", 100);
     *     states.setNumber("gems", 50);
     *     states.endBatch();
     *
     *     c.send("Batch finished");
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public void beginBatch();

    /**
     * Finish the current batch and dispatch queued state change events.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.beginBatch();
     *     states.setNumber("coins", 100);
     *     states.endBatch();
     *
     *     c.send("Coins: " + states.getNumber("coins"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.beginBatch();
     *     states.setNumber("coins", 100);
     *     states.endBatch();
     *
     *     c.send("Coins: " + states.getNumber("coins"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     */
    public void endBatch();

    /**
     * Run given callback inside a batch, flushing events afterwards even on error.
     *
     * <!-- SERVER -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getServer().getStates();
     *
     *     states.runBatch(function()
     *     {
     *         states.setNumber("coins", 100);
     *         states.setNumber("gems", 50);
     *     });
     *
     *     c.send("Coins: " + states.getNumber("coins"));
     * }
     * }</pre>
     * <!-- /SERVER -->
     * <!-- CLIENT -->
     * <pre>{@code
     * function main(c)
     * {
     *     var states = c.getClient().getStates();
     *
     *     states.runBatch(function()
     *     {
     *         states.setNumber("coins", 100);
     *         states.setNumber("gems", 50);
     *     });
     *
     *     c.send("Coins: " + states.getNumber("coins"));
     * }
     * }</pre>
     * <!-- /CLIENT -->
     *
     * @param action callback to run inside the batch
     */
    public void runBatch(Runnable action);
}

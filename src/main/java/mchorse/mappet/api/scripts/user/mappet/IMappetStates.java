package mchorse.mappet.api.scripts.user.mappet;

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
}

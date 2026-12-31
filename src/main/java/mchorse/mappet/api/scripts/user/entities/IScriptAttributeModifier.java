package mchorse.mappet.api.scripts.user.entities;

/**
 * Read-only view of an entity attribute modifier.
 */
public interface IScriptAttributeModifier
{
    /**
     * Get the modifier UUID as a string.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *
     *     subject.addAttributeModifier("generic.max_health", "armor_bonus", 4, "add");
     *
     *     for each (var modifier in subject.getAttributeModifiers("generic.max_health"))
     *     {
     *         c.send("Modifier UUID: " + modifier.getUuid());
     *     }
     * }
     * }</pre>
     *
     * @return modifier UUID as a string
     */
    public String getUuid();

    /**
     * Get the modifier's display name.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *
     *     subject.addAttributeModifier("generic.max_health", "armor_bonus", 4, "add");
     *
     *     for each (var modifier in subject.getAttributeModifiers("generic.max_health"))
     *     {
     *         c.send("Modifier name: " + modifier.getName());
     *     }
     * }
     * }</pre>
     *
     * @return modifier display name
     */
    public String getName();

    /**
     * Get the numeric amount of this modifier.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *
     *     subject.addAttributeModifier("generic.max_health", "armor_bonus", 4, "add");
     *
     *     for each (var modifier in subject.getAttributeModifiers("generic.max_health"))
     *     {
     *         c.send(modifier.getName() + " = " + modifier.getValue());
     *     }
     * }
     * }</pre>
     *
     * @return numeric modifier value
     */
    public double getValue();

    /**
     * Get the operation name: {@code "add"}, {@code "multiply_base"} or
     * {@code "multiply_total"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var subject = c.getSubject();
     *
     *     subject.addAttributeModifier("generic.max_health", "armor_bonus", 4, "add");
     *
     *     for each (var modifier in subject.getAttributeModifiers("generic.max_health"))
     *     {
     *         c.send(modifier.getName() + " operation: " + modifier.getOperation());
     *     }
     * }
     * }</pre>
     *
     * @return modifier operation name
     */
    public String getOperation();
}

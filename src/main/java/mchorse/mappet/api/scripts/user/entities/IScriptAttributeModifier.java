package mchorse.mappet.api.scripts.user.entities;

/**
 * Read-only view of an entity attribute modifier.
 */
public interface IScriptAttributeModifier
{
    /**
     * Get the modifier UUID as a string.
     */
    public String getUuid();

    /**
     * Get the modifier's display name.
     */
    public String getName();

    /**
     * Get the numeric amount of this modifier.
     */
    public double getValue();

    /**
     * Get the operation name: {@code "add"}, {@code "multiply_base"} or
     * {@code "multiply_total"}.
     */
    public String getOperation();
}

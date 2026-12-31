package mchorse.mappet.api.scripts.user.conditions.utils;

/**
 * Base interface for condition blocks that compare a property against a value
 * or an expression (state, faction score, entity property, etc.).
 */
public interface IScriptPropertyConditionBlock extends IScriptTargetConditionBlock
{
    /** Get comparison mode name, e.g. "equals", "greater", "contains_string", "expression". */
    String getComparison();

    /** Set comparison mode name (case-insensitive). */
    void setComparison(String mode);

    /** Get numeric value used by non-expression comparisons. */
    double getValue();

    /** Set numeric value used by non-expression comparisons. */
    void setValue(double value);

    /** Get expression used by the "expression" comparison mode. */
    String getComparisonExpression();

    /** Set expression used by the "expression" comparison mode. */
    void setComparisonExpression(String expression);

    /** Manually compare given value using the block's comparison settings. */
    boolean compare(double value);
}

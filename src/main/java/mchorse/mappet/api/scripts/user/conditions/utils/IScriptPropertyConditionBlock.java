package mchorse.mappet.api.scripts.user.conditions.utils;

/**
 * Base interface for condition blocks that compare a property against a value
 * or an expression (state, faction score, entity property, etc.).
 *
 * <p>Create concrete blocks through {@code mappet.getConditionFactory()}, for
 * example with {@code createStateConditionBlock()}, configure them and add
 * them to a condition.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getConditionFactory();
 *     var block = factory.createStateConditionBlock();
 *     var condition = factory.createCondition();
 *
 *     block.setTarget("subject");
 *     block.setId("coins");
 *     block.setComparison("greater");
 *     block.setValue(100);
 *     condition.add(block);
 *
 *     c.send("Comparison: " + block.getComparison() + ", passes for 150: " + block.compare(150));
 *     c.send("More than 100 coins: " + condition.test(c));
 * }
 * }</pre>
 */
public interface IScriptPropertyConditionBlock extends IScriptTargetConditionBlock
{
    /**
     * Get comparison mode name, e.g. "equals", "greater", "contains_string", "expression".
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createStateConditionBlock();
     *
     *     block.setId("coins");
     *     block.setComparison("greater");
     *     c.send("Comparison mode: " + block.getComparison());
     * }
     * }</pre>
     *
     * @return lower-case comparison mode name
     */
    String getComparison();

    /**
     * Set comparison mode name (case-insensitive).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createStateConditionBlock();
     *     var condition = factory.createCondition();
     *
     *     block.setTarget("subject");
     *     block.setId("coins");
     *     block.setComparison("greater");
     *     block.setValue(100);
     *     condition.add(block);
     *
     *     c.send("More than 100 coins: " + condition.test(c));
     * }
     * }</pre>
     *
     * @param mode comparison mode name, for example {@code "equals"},
     *             {@code "greater"}, {@code "less"}, {@code "contains_string"}
     *             or {@code "expression"}
     */
    void setComparison(String mode);

    /**
     * Get numeric value used by non-expression comparisons.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createEntityConditionBlock();
     *
     *     block.setId("hp");
     *     block.setValue(20);
     *     c.send("Threshold value: " + block.getValue());
     * }
     * }</pre>
     *
     * @return numeric value used for comparison
     */
    double getValue();

    /**
     * Set numeric value used by non-expression comparisons.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createStateConditionBlock();
     *     var condition = factory.createCondition();
     *
     *     block.setTarget("subject");
     *     block.setId("coins");
     *     block.setComparison("greater");
     *     block.setValue(100);
     *     condition.add(block);
     *
     *     c.send("More than 100 coins: " + condition.test(c));
     * }
     * }</pre>
     *
     * @param value numeric value to compare against
     */
    void setValue(double value);

    /**
     * Get expression used by the "expression" comparison mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createStateConditionBlock();
     *
     *     block.setId("level");
     *     block.setComparison("expression");
     *     block.setComparisonExpression("value >= 10");
     *     c.send("Expression: " + block.getComparisonExpression());
     * }
     * }</pre>
     *
     * @return comparison expression string
     */
    String getComparisonExpression();

    /**
     * Set expression used by the "expression" comparison mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var factory = mappet.getConditionFactory();
     *     var block = factory.createStateConditionBlock();
     *     var condition = factory.createCondition();
     *
     *     block.setTarget("subject");
     *     block.setId("level");
     *     block.setComparison("expression");
     *     block.setComparisonExpression("value >= 10");
     *     condition.add(block);
     *
     *     c.send("Level is at least 10: " + condition.test(c));
     * }
     * }</pre>
     *
     * @param expression expression to evaluate, where the checked value is
     *                   available as {@code value} (and {@code x})
     */
    void setComparisonExpression(String expression);

    /**
     * Manually compare given value using the block's comparison settings.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createStateConditionBlock();
     *
     *     block.setComparison("expression");
     *     block.setComparisonExpression("value >= 10");
     *
     *     c.send("10 passes: " + block.compare(10));
     *     c.send("5 passes: " + block.compare(5));
     * }
     * }</pre>
     *
     * @param value value to test
     * @return true if the value satisfies the comparison settings
     */
    boolean compare(double value);
}

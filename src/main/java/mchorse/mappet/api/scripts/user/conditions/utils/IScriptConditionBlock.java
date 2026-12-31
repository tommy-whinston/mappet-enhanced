package mchorse.mappet.api.scripts.user.conditions.utils;

import mchorse.mappet.api.conditions.blocks.AbstractConditionBlock;

/**
 * Base interface for script wrappers around Mappet condition blocks.
 *
 * <p>Every condition block stores flags controlling whether its result is
 * inverted ({@link #setNot(boolean)}) and whether it is combined with the
 * previous block using OR instead of AND ({@link #setOr(boolean)}). Concrete
 * wrappers can be created through {@code mappet.getConditionFactory()}
 * methods.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var block = mappet.getConditionFactory().createExpressionConditionBlock();
 *
 *     block.setExpression("1 + 1 == 2");
 *     block.setNot(false);
 *     c.send("Inverted: " + block.isNot() + ", OR: " + block.isOr());
 * }
 * }</pre>
 */
public interface IScriptConditionBlock
{
    /**
     * Get the underlying Mappet {@link AbstractConditionBlock} instance wrapped
     * by this script object. Prefer working through the script interface
     * instead of modifying the raw Java object directly.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     c.send("Underlying block: " + block.getConditionBlock());
     * }
     * }</pre>
     *
     * @return wrapped condition block instance
     */
    AbstractConditionBlock getConditionBlock();

    /**
     * Whether this block's result is inverted.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     block.setNot(true);
     *     c.send("Inverted: " + block.isNot());
     * }
     * }</pre>
     *
     * @return true when this block's result is inverted
     */
    boolean isNot();

    /**
     * Invert this block's result.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     block.setNot(true);
     *     c.send("Inverted: " + block.isNot());
     * }
     * }</pre>
     *
     * @param not true to invert this block's result, false for normal evaluation
     */
    void setNot(boolean not);

    /**
     * Whether this block is joined to the previous block using OR instead of AND.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     block.setOr(true);
     *     c.send("Joined with OR: " + block.isOr());
     * }
     * }</pre>
     *
     * @return true when joined with OR, false when joined with AND
     */
    boolean isOr();

    /**
     * Join this block to the previous block using OR (true) or AND (false).
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createExpressionConditionBlock();
     *
     *     block.setExpression("1 + 1 == 2");
     *     block.setOr(true);
     *     c.send("Joined with OR: " + block.isOr());
     * }
     * }</pre>
     *
     * @param or true to join with OR, false to join with AND
     */
    void setOr(boolean or);
}

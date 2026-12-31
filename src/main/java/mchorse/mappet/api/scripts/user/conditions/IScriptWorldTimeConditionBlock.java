package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptConditionBlock;
import mchorse.mappet.api.conditions.blocks.WorldTimeConditionBlock;

/**
 * Script wrapper around a world time condition block.
 *
 * <p>It checks the world's time of day either as a simple day/night check or
 * as a tick range. Create one with
 * {@code mappet.getConditionFactory().createWorldTimeConditionBlock()}.</p>
 *
 * <p>Add the block to an {@code IScriptCondition} to test whether the current
 * world time matches the configured mode and range.</p>
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var factory = mappet.getConditionFactory();
 *     var block = factory.createWorldTimeConditionBlock();
 *     var condition = factory.createCondition();
 *
 *     block.setTime("range");
 *     block.setMin(12000);
 *     block.setMax(23000);
 *     condition.add(block);
 *
 *     c.send("Time mode: " + block.getTime() + " (" + block.getMin() + ".." + block.getMax() + ")");
 *     c.send("Is night time: " + condition.test(c));
 * }
 * }</pre>
 */
public interface IScriptWorldTimeConditionBlock extends IScriptConditionBlock
{
    /**
     * Get the world time check mode name: {@code "DAY"}, {@code "NIGHT"} or
     * {@code "RANGE"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createWorldTimeConditionBlock();
     *
     *     c.send("Time check: " + block.getTime());
     * }
     * }</pre>
     *
     * @return time check mode name
     */
    String getTime();

    /**
     * Set the world time check mode (case-insensitive): {@code "DAY"},
     * {@code "NIGHT"} or {@code "RANGE"}. The range mode uses {@link #getMin()}
     * and {@link #getMax()} ticks of the day.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createWorldTimeConditionBlock();
     *
     *     block.setTime("range");
     *     block.setMin(12000);
     *     block.setMax(23000);
     *     c.send("Time check: " + block.getTime());
     * }
     * }</pre>
     *
     * @param time time check mode name
     */
    void setTime(String time);

    /**
     * Get the minimum time of day in ticks used by the {@code "RANGE"} mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createWorldTimeConditionBlock();
     *
     *     c.send("Min tick: " + block.getMin());
     * }
     * }</pre>
     *
     * @return minimum time of day in ticks
     */
    int getMin();

    /**
     * Set the minimum time of day in ticks used by the {@code "RANGE"} mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createWorldTimeConditionBlock();
     *
     *     block.setTime("range");
     *     block.setMin(12000);
     *     c.send("Min tick: " + block.getMin());
     * }
     * }</pre>
     *
     * @param min minimum time of day in ticks
     */
    void setMin(int min);

    /**
     * Get the maximum time of day in ticks used by the {@code "RANGE"} mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createWorldTimeConditionBlock();
     *
     *     c.send("Max tick: " + block.getMax());
     * }
     * }</pre>
     *
     * @return maximum time of day in ticks
     */
    int getMax();

    /**
     * Set the maximum time of day in ticks used by the {@code "RANGE"} mode.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createWorldTimeConditionBlock();
     *
     *     block.setTime("range");
     *     block.setMax(23000);
     *     c.send("Max tick: " + block.getMax());
     * }
     * }</pre>
     *
     * @param max maximum time of day in ticks
     */
    void setMax(int max);

    /**
     * Get the underlying {@link WorldTimeConditionBlock} instance wrapped by
     * this script object.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createWorldTimeConditionBlock();
     *
     *     c.send("Underlying block: " + block.getConditionBlock());
     * }
     * }</pre>
     *
     * @return wrapped world time condition block
     */
    @Override
    WorldTimeConditionBlock getConditionBlock();
}

package mchorse.mappet.api.scripts.user.conditions;

import mchorse.mappet.api.scripts.user.conditions.utils.IScriptTargetConditionBlock;
import mchorse.metamorph.api.morphs.AbstractMorph;

/**
 * Script wrapper around a morph condition block. It checks whether the target
 * entity is currently morphed into a matching morph, either by full morph
 * equality or by morph name only.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var block = mappet.getConditionFactory().createMorphConditionBlock();
 *
 *     block.setMorph(mappet.createMorph("{Name:\"blockbuster.alex\"}"));
 *     block.setOnlyName(true);
 * }
 * }</pre>
 */
public interface IScriptMorphConditionBlock extends IScriptTargetConditionBlock
{
    /**
     * Whether this condition block only compares morph names instead of full
     * morph data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createMorphConditionBlock();
     *
     *     block.setOnlyName(true);
     *     c.send("Match morph name only: " + block.isOnlyName());
     * }
     * }</pre>
     *
     * @return whether only the morph name is compared
     */
    boolean isOnlyName();

    /**
     * Set whether this condition block only compares morph names instead of
     * full morph data.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createMorphConditionBlock();
     *
     *     block.setMorph(mappet.createMorph("{Name:\"blockbuster.alex\"}"));
     *     block.setOnlyName(true);
     *     c.send("Only name: " + block.isOnlyName());
     * }
     * }</pre>
     *
     * @param onlyName whether only the morph name should be compared
     */
    void setOnlyName(boolean onlyName);

    /**
     * Get the morph that the target entity is expected to have. Returns
     * {@code null} when no morph is configured.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createMorphConditionBlock();
     *
     *     block.setMorph(mappet.createMorph("{Name:\"blockbuster.alex\"}"));
     *     c.send("Has morph: " + (block.getMorph() !== null));
     * }
     * }</pre>
     *
     * @return expected morph, or {@code null} when none is set
     */
    AbstractMorph getMorph();

    /**
     * Set the morph that the target entity is expected to have. Pass
     * {@code null} to clear the expected morph.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getConditionFactory().createMorphConditionBlock();
     *     var morph = mappet.createMorph("{Name:\"blockbuster.alex\"}");
     *
     *     block.setMorph(morph);
     *     c.send("Morph condition updated");
     * }
     * }</pre>
     *
     * @param morph expected morph, or {@code null} to clear it
     */
    void setMorph(AbstractMorph morph);
}

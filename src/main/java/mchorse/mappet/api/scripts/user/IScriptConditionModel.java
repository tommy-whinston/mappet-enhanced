package mchorse.mappet.api.scripts.user;

import mchorse.mappet.api.conditions.Checker;
import mchorse.mappet.api.scripts.user.conditions.IScriptChecker;
import mchorse.metamorph.api.morphs.AbstractMorph;

/**
 * Script wrapper around one morph entry of a condition model block
 * ({@code mappet:condition_model}). It stores the morph to display and a
 * checker that controls when that morph is shown.
 *
 * <pre>{@code
 * function main(c)
 * {
 *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
 *
 *     if (tile !== null && tile.getId() === "mappet:condition_model")
 *     {
 *         var model = tile.addNew();
 *
 *         model.setMorph(mappet.createMorph("{Name:\"blockbuster.alex\"}"));
 *     }
 * }
 * }</pre>
 */
public interface IScriptConditionModel
{
    /**
     * Get the morph configured for this model entry, or {@code null} when none
     * is set.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         var models = tile.getConditionModels();
     *
     *         if (!models.isEmpty())
     *         {
     *             var model = models.get(0);
     *
     *             c.send("Has morph: " + (model.getMorph() !== null));
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return configured morph, or {@code null}
     */
    AbstractMorph getMorph();

    /**
     * Set the morph displayed by this model entry. Pass {@code null} to clear
     * the morph.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         var model = tile.addNew();
     *         var morph = mappet.createMorph("{Name:\"blockbuster.alex\"}");
     *
     *         model.setMorph(morph);
     *     }
     * }
     * }</pre>
     *
     * @param morph morph to display, or {@code null} to clear it
     */
    void setMorph(AbstractMorph morph);

    /**
     * Get wrapped checker that controls when this model is displayed.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         var models = tile.getConditionModels();
     *
     *         if (!models.isEmpty())
     *         {
     *             var checker = models.get(0).getScriptChecker();
     *
     *             c.send("Checker mode: " + checker.getMode());
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return checker controlling when this model is displayed
     */
    IScriptChecker getScriptChecker();

    /**
     * Set wrapped checker that controls when this model is displayed. Passing
     * {@code null} resets the checker to a new empty checker.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         var model = tile.addNew();
     *         var checker = mappet.getConditionFactory().createChecker();
     *
     *         checker.setMode("expression");
     *         checker.setExpression("1 + 1 == 2");
     *         model.setScriptChecker(checker);
     *     }
     * }
     * }</pre>
     *
     * @param checker checker controlling when this model is displayed
     */
    void setScriptChecker(IScriptChecker checker);

    /**
     * Get the underlying Java checker used by this model entry.
     *
     * @deprecated use {@link #getScriptChecker()} instead
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         var models = tile.getConditionModels();
     *
     *         if (!models.isEmpty())
     *         {
     *             var checker = models.get(0).getChecker();
     *
     *             c.send("Checker expression: " + checker.expression);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @return wrapped checker
     */
    @Deprecated
    Checker getChecker();

    /**
     * Replace the underlying Java checker used by this model entry.
     *
     * @deprecated use {@link #setScriptChecker(IScriptChecker)} instead
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var tile = c.getWorld().getBlockEntity(10, 64, 10);
     *
     *     if (tile !== null && tile.getId() === "mappet:condition_model")
     *     {
     *         var model = tile.addNew();
     *         var checker = model.getChecker();
     *
     *         checker.expression = "1 + 1 == 2";
     *         model.setChecker(checker);
     *     }
     * }
     * }</pre>
     *
     * @param checker checker to use
     */
    @Deprecated
    void setChecker(Checker checker);
}

package mchorse.mappet.api.scripts.user.triggers.blocks;

/**
 * Script wrapper around a sound trigger block that plays a sound event when
 * the trigger fires. The sound event ID is stored as the block's string value
 * (see {@link #getString()}/{@link #setString(String)}). Obtain one through
 * {@code mappet.getTriggerFactory().createSoundTriggerBlock()}.
 */
public interface IScriptSoundTriggerBlock extends IScriptStringTriggerBlock
{
    /**
     * Get the target mode used by this trigger block, in upper case:
     * {@code "GLOBAL"}, {@code "SUBJECT"}, {@code "OBJECT"}, {@code "SELECTOR"},
     * {@code "PLAYER"} or {@code "NPC"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createSoundTriggerBlock();
     *
     *     block.setString("minecraft:entity.player.levelup");
     *     block.setTarget("subject");
     *     c.send("Target mode: " + block.getTarget());
     * }
     * }</pre>
     *
     * @return uppercase target mode name
     */
    String getTarget();

    /**
     * Set the target mode used by this trigger block (case-insensitive), for
     * example {@code "subject"}, {@code "player"}, {@code "object"},
     * {@code "selector"}, {@code "npc"} or {@code "global"}.
     *
     * <pre>{@code
     * function main(c)
     * {
     *     var block = mappet.getTriggerFactory().createSoundTriggerBlock();
     *
     *     block.setString("minecraft:entity.player.levelup");
     *     block.setTarget("selector");
     *     c.send("Target: " + block.getTarget());
     * }
     * }</pre>
     *
     * @param target target mode name
     */
    void setTarget(String target);
}

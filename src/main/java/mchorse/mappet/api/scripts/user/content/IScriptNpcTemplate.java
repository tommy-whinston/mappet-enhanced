package mchorse.mappet.api.scripts.user.content;

import java.util.List;

/**
 * Script wrapper around an NPC template stored by {@code NpcManager}.
 */
public interface IScriptNpcTemplate
{
    String getId();

    List<String> getStateIds();

    IScriptNpcState getState(String id);

    IScriptNpcState createState(String id);

    boolean removeState(String id);

    boolean save();

    boolean delete();
}

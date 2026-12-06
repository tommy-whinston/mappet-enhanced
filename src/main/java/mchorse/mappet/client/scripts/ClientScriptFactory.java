package mchorse.mappet.client.scripts;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.scripts.client.user.IScriptEvent;
import mchorse.mappet.api.scripts.code.ScriptFactory;
import mchorse.mappet.api.scripts.code.mappet.MappetUIBuilder;
import mchorse.mappet.api.scripts.user.mappet.IMappetUIBuilder;
import mchorse.mappet.api.ui.UI;
import mchorse.mappet.api.utils.logs.MappetLogger;
import mchorse.mclib.client.gui.utils.IconRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Script factory exposed as {@code mappet} to client scripts. It inherits the
 * common helpers and adds a client-event overload for {@code createUI}.
 */
public class ClientScriptFactory extends ScriptFactory
{
    @Override
    public MappetLogger getLogger()
    {
        return Mappet.clientLogger != null ? Mappet.clientLogger : Mappet.logger;
    }

    public IMappetUIBuilder createUI(IScriptEvent event, String function)
    {
        return new MappetUIBuilder(new UI(), event.getScript(), function == null ? "" : function);
    }

    /** IDs of all registered client icons, sorted alphabetically. */
    public List<String> getIcons()
    {
        if (IconRegistry.icons == null)
        {
            return new ArrayList<String>();
        }

        List<String> icons = new ArrayList<String>(IconRegistry.icons.keySet());

        Collections.sort(icons);

        return icons;
    }
}

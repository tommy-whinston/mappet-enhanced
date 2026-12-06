package mchorse.mappet.client.scripts;

import mchorse.mappet.api.states.States;

import java.io.File;

/**
 * Client states backed by the local file. Every write is persisted
 * immediately and marks the server mirror for synchronization.
 */
public class ClientStates extends States
{
    public ClientStates(File file)
    {
        super(file);

        this.autoSave();
    }

    @Override
    public boolean save()
    {
        boolean result = super.save();

        ClientScriptManager.get().markStatesDirty();

        return result;
    }
}

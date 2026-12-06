package mchorse.mappet.compat;

import mchorse.mappet.api.states.States;

/**
 * Client states stored in the player entity, so they are written into the
 * player data file as a separate {@code clientstates} compound.
 */
public interface ClientStatesHolder
{
    States mappet$getClientStates();
}

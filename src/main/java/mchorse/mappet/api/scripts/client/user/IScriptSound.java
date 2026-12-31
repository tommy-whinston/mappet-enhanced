package mchorse.mappet.api.scripts.client.user;

/**
 * Handle to a locally playing client sound.
 */
public interface IScriptSound
{
    void stop();

    boolean isPlaying();
}

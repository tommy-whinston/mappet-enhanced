package mchorse.mappet.client.api;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/** Result of running a client trigger. */
@Environment(EnvType.CLIENT)
public final class ClientTriggerResult
{
    public static final ClientTriggerResult NOT_CANCELED = new ClientTriggerResult(false, null);

    private final boolean canceled;
    private final String cancelReason;

    public ClientTriggerResult(boolean canceled, String cancelReason)
    {
        this.canceled = canceled;
        this.cancelReason = cancelReason;
    }

    /** Whether a client trigger block canceled the trigger. */
    public boolean isCanceled()
    {
        return this.canceled;
    }

    /** Reason passed to cancel(String), or null when not canceled or canceled without a reason. */
    public String getCancelReason()
    {
        return this.cancelReason;
    }
}

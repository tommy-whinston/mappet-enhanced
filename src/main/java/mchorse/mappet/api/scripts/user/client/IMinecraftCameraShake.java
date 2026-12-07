package mchorse.mappet.api.scripts.user.client;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.data.ScriptVectorAngle;

public interface IMinecraftCameraShake
{
    void setActive(boolean active);

    boolean isActive();

    void setRotate(double angle, double x, double y, double z);

    ScriptVectorAngle getRotate();

    void setRotation(double rotation);

    double getRotation();

    void setZoom(double zoom);

    double getZoom();

    void setSpeed(double minus, double plus);

    void setSpeed(double speed);

    ScriptVector getSpeed();

    void reset();
}

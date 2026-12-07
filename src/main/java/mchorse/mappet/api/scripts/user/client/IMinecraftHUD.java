package mchorse.mappet.api.scripts.user.client;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.data.ScriptVectorAngle;

public interface IMinecraftHUD
{
    void setPosition(double x, double y);

    void setScale(double x, double y);

    void setRotate(double angle, double x, double y, double z);

    ScriptVector getPosition();

    ScriptVector getScale();

    ScriptVectorAngle getRotate();

    boolean isRender();

    void setRender(boolean render);

    void setRotations(float pitch, float yaw, float yawHead);

    ScriptVector getRotations();

    void moveTo(String interpolation, int durationTicks, double x, double y);

    void rotateTo(String interpolation, int durationTicks, double angle, double x, double y, double z);

    void reset();
}

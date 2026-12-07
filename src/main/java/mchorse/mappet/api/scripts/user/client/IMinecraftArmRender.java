package mchorse.mappet.api.scripts.user.client;

import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.data.ScriptVectorAngle;

public interface IMinecraftArmRender
{
    void setRotate(double angle, double x, double y, double z);

    void setRotations(float pitch, float yaw, float yawHead);

    ScriptVector getRotations();

    ScriptVectorAngle getRotate();

    void setPosition(double x, double y, double z);

    void setPosition(ScriptVector pos);

    ScriptVector getPosition();

    boolean isRender();

    void setRender(boolean render);

    void moveTo(String interpolation, int durationTicks, double x, double y, double z);

    void rotateTo(String interpolation, int durationTicks, double angle, double x, double y, double z);

    void reset();
}

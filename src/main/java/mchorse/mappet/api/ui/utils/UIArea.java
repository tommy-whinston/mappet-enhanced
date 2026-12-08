package mchorse.mappet.api.ui.utils;

/**
 * Common (client and server safe) integer rectangle used by UI graphics.
 *
 * <p>McLib's {@code Area} is a client-only class, so using it in UI data
 * classes prevented building UIs on a dedicated server. This class mirrors
 * only the parts that are needed to construct and serialize UI graphics.</p>
 */
public class UIArea
{
    public int x;
    public int y;
    public int w;
    public int h;

    public UIArea()
    {}

    public UIArea(int x, int y, int w, int h)
    {
        this.set(x, y, w, h);
    }

    public void set(int x, int y, int w, int h)
    {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public int ex()
    {
        return this.x + this.w;
    }

    public int ey()
    {
        return this.y + this.h;
    }

    public int x(float value)
    {
        return this.x + (int) (this.w * value);
    }

    public int y(float value)
    {
        return this.y + (int) (this.h * value);
    }

    public boolean isInside(int x, int y)
    {
        return x >= this.x && x < this.ex() && y >= this.y && y < this.ey();
    }
}

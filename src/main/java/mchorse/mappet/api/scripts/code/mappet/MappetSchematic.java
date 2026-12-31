package mchorse.mappet.api.scripts.code.mappet;

import mchorse.mappet.Mappet;
import mchorse.mappet.api.schematics.Schematic;
import mchorse.mappet.api.scripts.user.IScriptWorld;
import mchorse.mappet.api.scripts.user.data.ScriptVector;
import mchorse.mappet.api.scripts.user.mappet.IMappetSchematic;

public class MappetSchematic implements IMappetSchematic
{
    private Schematic schematic;

    private final IScriptWorld world;

    private boolean valid = true;

    public static MappetSchematic create(IScriptWorld world)
    {
        return new MappetSchematic(world);
    }

    public MappetSchematic(IScriptWorld world)
    {
        this.schematic = new Schematic();
        this.world = world;
    }

    public MappetSchematic(IScriptWorld world, Schematic schematic)
    {
        this.schematic = schematic == null ? new Schematic() : schematic;
        this.world = world;
        this.valid = schematic != null;
    }

    public Schematic getSchematic()
    {
        return this.schematic;
    }

    @Override
    public MappetSchematic loadFromWorld(int x1, int y1, int z1, int x2, int y2, int z2)
    {
        if (this.schematic == null)
        {
            this.schematic = new Schematic();
        }

        this.schematic.loadFromWorld(this.world.getMinecraftWorld(), x1, y1, z1, x2, y2, z2);
        this.valid = true;

        return this;
    }

    @Override
    public MappetSchematic place(int x, int y, int z, boolean replaceBlocks, boolean placeAir)
    {
        return this.place(x, y, z, replaceBlocks, placeAir, true);
    }

    @Override
    public MappetSchematic place(int x, int y, int z, boolean replaceBlocks, boolean placeAir, boolean placeEntities)
    {
        if (this.schematic != null && this.valid)
        {
            this.schematic.place(this.world.getMinecraftWorld(), x, y, z, replaceBlocks, placeAir, placeEntities);
        }

        return this;
    }

    @Override
    public IMappetSchematic place(int x, int y, int z, boolean replaceBlocks)
    {
        return this.place(x, y, z, replaceBlocks, true);
    }

    @Override
    public IMappetSchematic place(int x, int y, int z)
    {
        return this.place(x, y, z, true, true);
    }

    @Override
    public MappetSchematic saveToFile(String name)
    {
        if (this.schematic == null)
        {
            this.schematic = new Schematic();
        }

        if (Mappet.schematics != null && isValidName(name))
        {
            Mappet.schematics.save(name, this.schematic);
        }

        return this;
    }

    @Override
    public MappetSchematic loadFromFile(String name)
    {
        Schematic loaded = Mappet.schematics != null && isValidName(name) ? Mappet.schematics.load(name) : null;

        this.schematic = loaded == null ? new Schematic() : loaded;
        this.valid = loaded != null;

        return this;
    }

    private static boolean isValidName(String name)
    {
        return name != null && !name.isEmpty() && !name.contains("..") && !name.startsWith("/")
            && !name.startsWith("\\") && !name.contains(":");
    }

    @Override
    public boolean isValid()
    {
        return this.valid && this.schematic != null
            && this.schematic.getWidth() >= 0 && this.schematic.getHeight() >= 0 && this.schematic.getLength() >= 0
            && (this.schematic.getBlockCount() == 0 || this.schematic.getWidth() > 0);
    }

    @Override
    public IMappetSchematic rotate(int quarterTurns)
    {
        MappetSchematic result = new MappetSchematic(this.world, this.schematic == null ? new Schematic() : this.schematic.rotate(quarterTurns));

        result.valid = this.valid;

        return result;
    }

    @Override
    public IMappetSchematic mirror(String axis)
    {
        MappetSchematic result = new MappetSchematic(this.world, this.schematic == null ? new Schematic() : this.schematic.mirror(axis));

        result.valid = this.valid;

        return result;
    }

    @Override
    public int getWidth()
    {
        return this.schematic == null ? 0 : this.schematic.getWidth();
    }

    @Override
    public int getHeight()
    {
        return this.schematic == null ? 0 : this.schematic.getHeight();
    }

    @Override
    public int getLength()
    {
        return this.schematic == null ? 0 : this.schematic.getLength();
    }

    @Override
    public ScriptVector getSize()
    {
        return new ScriptVector(this.getWidth(), this.getHeight(), this.getLength());
    }

    @Override
    public int getBlockCount()
    {
        return this.schematic == null ? 0 : this.schematic.getBlockCount();
    }

    @Override
    public boolean isEmpty()
    {
        return this.schematic == null || this.schematic.isEmpty();
    }

    @Override
    public IMappetSchematic clear()
    {
        if (this.schematic != null)
        {
            this.schematic.clear();
        }

        return this;
    }

    @Override
    public boolean exists(String name)
    {
        return Mappet.schematics != null && isValidName(name) && Mappet.schematics.exists(name);
    }
}

package mchorse.mappet.api.blocks;

import mchorse.mappet.api.triggers.Trigger;
import mchorse.mappet.api.utils.AbstractData;
import mchorse.mappet.utils.NBTUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Configuration of one custom block stored in config/mappet/blocks. */
public class CustomBlockData extends AbstractData
{
    /** Stable registry slug assigned when the definition is created. */
    public String registryId = "";
    public String name = "Custom block";
    public String model = "";
    public final String[] textures = new String[6];
    public final String[] blocks = new String[6];
    public final int[] sourceFaces = new int[6];
    public String form = "full";
    public boolean locked = false;
    public boolean rotateByView = false;
    public double hardness = 1.5D;
    public double resistance = 6.0D;
    public double slipperiness = 0.6D;
    public double speedFactor = 1.0D;
    public double jumpFactor = 1.0D;
    public int luminance = 0;
    public int lightOpacity = 15;
    public boolean emitsRedstone = false;
    public int redstonePower = 15;
    public String sound = "";
    public boolean collidable = true;
    public boolean dropsSelf = true;
    public boolean customHitbox = false;
    public Vec3d hitboxPos1 = Vec3d.ZERO;
    public Vec3d hitboxPos2 = new Vec3d(1, 1, 1);
    public final Trigger triggerPlace = new Trigger();
    public final Trigger triggerBreak = new Trigger();
    public final Trigger triggerInteract = new Trigger();
    public final Trigger triggerClick = new Trigger();
    public final Trigger triggerEdit = new Trigger();

    public CustomBlockData()
    {
        for (int i = 0; i < this.textures.length; i++)
        {
            this.textures[i] = "";
            this.blocks[i] = "";
            this.sourceFaces[i] = i;
        }
    }

    public String getTexture(Direction side)
    {
        String texture = this.textures[side.getId()];

        return texture == null ? "" : texture;
    }

    public void setTexture(Direction side, String texture)
    {
        this.textures[side.getId()] = texture == null ? "" : texture;
    }

    /** Block id used as face material (when no direct texture is set). */
    public String getBlockMaterial(Direction side)
    {
        String block = this.blocks[side.getId()];

        return block == null ? "" : block;
    }

    public void setBlockMaterial(Direction side, String block)
    {
        this.blocks[side.getId()] = block == null ? "" : block;
    }

    public Direction getSourceFace(Direction side)
    {
        Direction direction = Direction.byId(this.sourceFaces[side.getId()]);

        return direction == null ? side : direction;
    }

    public void setSourceFace(Direction side, Direction source)
    {
        this.sourceFaces[side.getId()] = source == null ? side.getId() : source.getId();
    }

    @Override
    public NbtCompound serializeNBT()
    {
        NbtCompound tag = new NbtCompound();

        tag.putString("RegistryId", this.registryId == null ? "" : this.registryId);
        tag.putString("Name", this.name == null ? "" : this.name);
        tag.putString("Model", this.model == null ? "" : this.model);

        NbtCompound texturesTag = new NbtCompound();

        for (Direction side : Direction.values())
        {
            String texture = this.getTexture(side);

            if (!texture.isEmpty())
            {
                texturesTag.putString(side.getName(), texture);
            }
        }

        tag.put("Textures", texturesTag);

        NbtCompound blocksTag = new NbtCompound();

        for (Direction side : Direction.values())
        {
            String block = this.getBlockMaterial(side);

            if (!block.isEmpty())
            {
                blocksTag.putString(side.getName(), block);
            }
        }

        tag.put("Blocks", blocksTag);

        NbtCompound sourcesTag = new NbtCompound();

        for (Direction side : Direction.values())
        {
            Direction source = this.getSourceFace(side);

            if (source != side)
            {
                sourcesTag.putString(side.getName(), source.getName());
            }
        }

        tag.put("SourceFaces", sourcesTag);
        tag.putString("Form", this.form == null ? "full" : this.form);
        tag.putBoolean("Locked", this.locked);
        tag.putBoolean("RotateByView", this.rotateByView);
        tag.putDouble("Hardness", this.hardness);
        tag.putDouble("Resistance", this.resistance);
        tag.putDouble("Slipperiness", this.slipperiness);
        tag.putDouble("SpeedFactor", this.speedFactor);
        tag.putDouble("JumpFactor", this.jumpFactor);
        tag.putInt("Luminance", this.luminance);
        tag.putInt("LightOpacity", this.lightOpacity);
        tag.putBoolean("EmitsRedstone", this.emitsRedstone);
        tag.putInt("RedstonePower", this.redstonePower);
        tag.putString("Sound", this.sound == null ? "" : this.sound);
        tag.putBoolean("Collidable", this.collidable);
        tag.putBoolean("DropsSelf", this.dropsSelf);
        tag.putBoolean("CustomHitbox", this.customHitbox);
        tag.put("HitboxPos1", NBTUtils.vec3dTo(this.hitboxPos1));
        tag.put("HitboxPos2", NBTUtils.vec3dTo(this.hitboxPos2));
        tag.put("TriggerPlace", this.triggerPlace.serializeNBT());
        tag.put("TriggerBreak", this.triggerBreak.serializeNBT());
        tag.put("TriggerInteract", this.triggerInteract.serializeNBT());
        tag.put("TriggerClick", this.triggerClick.serializeNBT());
        tag.put("TriggerEdit", this.triggerEdit.serializeNBT());

        return tag;
    }

    @Override
    public void deserializeNBT(NbtCompound tag)
    {
        this.registryId = tag.getString("RegistryId");
        this.name = tag.contains("Name") ? tag.getString("Name") : "Custom block";
        this.model = tag.getString("Model");

        NbtCompound texturesTag = tag.getCompound("Textures");

        for (Direction side : Direction.values())
        {
            this.textures[side.getId()] = texturesTag.getString(side.getName());
        }

        NbtCompound blocksTag = tag.getCompound("Blocks");
        NbtCompound sourcesTag = tag.getCompound("SourceFaces");

        for (Direction side : Direction.values())
        {
            this.blocks[side.getId()] = blocksTag.getString(side.getName());
            Direction source = Direction.byId(side.getId());

            if (sourcesTag.contains(side.getName()))
            {
                String name = sourcesTag.getString(side.getName());

                for (Direction candidate : Direction.values())
                {
                    if (candidate.getName().equals(name))
                    {
                        source = candidate;
                        break;
                    }
                }
            }

            this.sourceFaces[side.getId()] = source.getId();
        }

        this.form = tag.contains("Form") ? tag.getString("Form") : "full";
        this.locked = tag.getBoolean("Locked");
        this.rotateByView = tag.getBoolean("RotateByView");
        this.hardness = tag.contains("Hardness") ? tag.getDouble("Hardness") : 1.5D;
        this.resistance = tag.contains("Resistance") ? tag.getDouble("Resistance") : 6.0D;
        this.slipperiness = tag.contains("Slipperiness") ? tag.getDouble("Slipperiness") : 0.6D;
        this.speedFactor = tag.contains("SpeedFactor") ? tag.getDouble("SpeedFactor") : 1.0D;
        this.jumpFactor = tag.contains("JumpFactor") ? tag.getDouble("JumpFactor") : 1.0D;
        this.luminance = Math.max(0, Math.min(15, tag.getInt("Luminance")));
        this.lightOpacity = tag.contains("LightOpacity") ? Math.max(0, Math.min(15, tag.getInt("LightOpacity"))) : 15;
        this.emitsRedstone = tag.getBoolean("EmitsRedstone");
        this.redstonePower = tag.contains("RedstonePower") ? Math.max(0, Math.min(15, tag.getInt("RedstonePower"))) : 15;
        this.sound = tag.getString("Sound");
        this.collidable = !tag.contains("Collidable") || tag.getBoolean("Collidable");
        this.dropsSelf = !tag.contains("DropsSelf") || tag.getBoolean("DropsSelf");
        this.customHitbox = tag.getBoolean("CustomHitbox");
        this.hardness = Math.max(0D, this.hardness);
        this.resistance = Math.max(0D, this.resistance);
        this.slipperiness = Math.max(0.01D, Math.min(5.0D, this.slipperiness));
        this.speedFactor = Math.max(-1000D, Math.min(1000D, this.speedFactor));
        this.jumpFactor = Math.max(-1000D, Math.min(1000D, this.jumpFactor));

        Vec3d pos1 = tag.contains("HitboxPos1") ? NBTUtils.vec3dFrom(tag.get("HitboxPos1")) : null;
        Vec3d pos2 = tag.contains("HitboxPos2") ? NBTUtils.vec3dFrom(tag.get("HitboxPos2")) : null;

        this.hitboxPos1 = pos1 == null ? Vec3d.ZERO : clamp(pos1);
        this.hitboxPos2 = pos2 == null ? new Vec3d(1, 1, 1) : clamp(pos2);

        deserializeTrigger(tag, "TriggerPlace", this.triggerPlace);
        deserializeTrigger(tag, "TriggerBreak", this.triggerBreak);
        deserializeTrigger(tag, "TriggerInteract", this.triggerInteract);
        deserializeTrigger(tag, "TriggerClick", this.triggerClick);
        deserializeTrigger(tag, "TriggerEdit", this.triggerEdit);
    }

    private static void deserializeTrigger(NbtCompound tag, String key, Trigger trigger)
    {
        NbtElement element = tag.get(key);
        trigger.deserializeNBT(element instanceof NbtCompound compound ? compound : new NbtCompound());
    }

    private static Vec3d clamp(Vec3d value)
    {
        return new Vec3d(clamp01(value.x), clamp01(value.y), clamp01(value.z));
    }

    private static double clamp01(double value)
    {
        return Math.max(0D, Math.min(1D, value));
    }
}

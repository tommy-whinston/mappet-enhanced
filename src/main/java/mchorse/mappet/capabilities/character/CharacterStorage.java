package mchorse.mappet.capabilities.character;

import net.minecraft.nbt.NbtCompound;

/** Loader-neutral serializer retained for API compatibility. */
public final class CharacterStorage
{
    public NbtCompound write(ICharacter character) { return character.serializeNBT(); }
    public void read(ICharacter character, NbtCompound nbt) { character.deserializeNBT(nbt); }
}

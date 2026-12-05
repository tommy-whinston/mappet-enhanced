package mchorse.mappet.compat;

/**
 * Loader-neutral form of Forge's old NBT serialization contract.
 * Keeping this contract avoids changing Mappet's persisted data model.
 */
public interface INBTSerializable<T>
{
    T serializeNBT();

    void deserializeNBT(T tag);
}

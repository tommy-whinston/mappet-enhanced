package mchorse.mappet.api.scripts.code.attributes;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Static attribute/modifier helpers for entity extensions. Intended to be
 * called from {@code ScriptEntity} / {@code IScriptEntity} hooks (see report).
 */
public final class AttributeExtras
{
    private AttributeExtras()
    {}

    private static EntityAttribute attribute(String attributeId)
    {
        if (attributeId == null || attributeId.isEmpty())
        {
            return null;
        }

        Identifier id = Identifier.tryParse(attributeId);

        if (id == null)
        {
            return null;
        }

        return Registries.ATTRIBUTE.getOrEmpty(id).orElse(null);
    }

    private static EntityAttributeInstance instance(Entity entity, String attributeId)
    {
        if (!(entity instanceof LivingEntity living))
        {
            return null;
        }

        EntityAttribute attribute = attribute(entity, attributeId);

        return attribute == null ? null : living.getAttributeInstance(attribute);
    }

    private static EntityAttribute attribute(Entity entity, String attributeId)
    {
        return attribute(attributeId);
    }

    public static boolean setAttributeBase(Entity entity, String attributeId, double value)
    {
        EntityAttributeInstance instance = instance(entity, attributeId);

        if (instance == null)
        {
            return false;
        }

        instance.setBaseValue(value);

        return true;
    }

    public static double getAttributeBase(Entity entity, String attributeId)
    {
        EntityAttributeInstance instance = instance(entity, attributeId);

        return instance == null ? 0 : instance.getBaseValue();
    }

    public static double getAttributeValue(Entity entity, String attributeId)
    {
        EntityAttributeInstance instance = instance(entity, attributeId);

        return instance == null ? 0 : instance.getValue();
    }

    private static UUID modifierId(String attributeId, String modifierId)
    {
        return UUID.nameUUIDFromBytes((String.valueOf(attributeId) + ":" + String.valueOf(modifierId)).getBytes(StandardCharsets.UTF_8));
    }

    private static EntityAttributeModifier.Operation operation(String operation)
    {
        if (operation == null)
        {
            return EntityAttributeModifier.Operation.ADDITION;
        }

        return switch (operation.trim().toLowerCase(java.util.Locale.ROOT))
        {
            case "multiply_base", "multiplybase" -> EntityAttributeModifier.Operation.MULTIPLY_BASE;
            case "multiply_total", "multiplytotal" -> EntityAttributeModifier.Operation.MULTIPLY_TOTAL;
            default -> EntityAttributeModifier.Operation.ADDITION;
        };
    }

    public static boolean addAttributeModifier(Entity entity, String attributeId, String modifierId, double value, String operation)
    {
        EntityAttributeInstance instance = instance(entity, attributeId);

        if (instance == null || modifierId == null || modifierId.isEmpty())
        {
            return false;
        }

        UUID id = modifierId(attributeId, modifierId);

        instance.tryRemoveModifier(id);
        instance.addPersistentModifier(new EntityAttributeModifier(id, modifierId, value, operation(operation)));

        return true;
    }

    public static boolean hasAttributeModifier(Entity entity, String attributeId, String modifierId)
    {
        EntityAttributeInstance instance = instance(entity, attributeId);

        if (instance == null || modifierId == null)
        {
            return false;
        }

        UUID id = modifierId(attributeId, modifierId);

        for (EntityAttributeModifier modifier : instance.getModifiers())
        {
            if (id.equals(modifier.getId()))
            {
                return true;
            }
        }

        return false;
    }

    public static boolean removeAttributeModifier(Entity entity, String attributeId, String modifierId)
    {
        EntityAttributeInstance instance = instance(entity, attributeId);

        if (instance == null || modifierId == null)
        {
            return false;
        }

        return instance.tryRemoveModifier(modifierId(attributeId, modifierId));
    }

    public static void clearAttributeModifiers(Entity entity, String attributeId)
    {
        EntityAttributeInstance instance = instance(entity, attributeId);

        if (instance != null)
        {
            instance.clearModifiers();
        }
    }
}

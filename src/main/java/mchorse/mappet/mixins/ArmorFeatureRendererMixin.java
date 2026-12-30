package mchorse.mappet.mixins;

import mchorse.mappet.api.items.CustomItemData;
import mchorse.mappet.items.ItemCustom;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Renders custom armor pieces that use ItemCustom instead of ArmorItem. */
@Mixin(ArmorFeatureRenderer.class)
public abstract class ArmorFeatureRendererMixin<T extends LivingEntity, M extends BipedEntityModel<T>, A extends BipedEntityModel<T>>
{
    @Shadow
    protected abstract void setVisible(A model, EquipmentSlot slot);

    @SuppressWarnings("unchecked")
    @Inject(method = "renderArmor", at = @At("HEAD"), cancellable = true)
    private void mappet$renderCustomArmor(MatrixStack matrices, VertexConsumerProvider vertexConsumers, T entity,
        EquipmentSlot slot, int light, A model, CallbackInfo ci)
    {
        ItemStack stack = entity.getEquippedStack(slot);

        if (!(stack.getItem() instanceof ItemCustom custom))
        {
            return;
        }

        CustomItemData data = custom.getData();
        EquipmentSlot armorSlot = ItemCustom.armorSlotOf(data);

        if (armorSlot == null || armorSlot != slot)
        {
            return;
        }

        ci.cancel();

        Identifier texture = armorTexture(data, slot == EquipmentSlot.LEGS);

        if (texture == null)
        {
            return;
        }

        Object contextModel = ((FeatureRenderer<?, ?>) (Object) this).getContextModel();

        if (!(contextModel instanceof BipedEntityModel<?> raw))
        {
            return;
        }

        ((BipedEntityModel<T>) raw).copyBipedStateTo(model);
        this.setVisible(model, slot);

        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getArmorCutoutNoCull(texture));

        model.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, 1F, 1F, 1F, 1F);

        if (stack.hasGlint())
        {
            model.render(matrices, vertexConsumers.getBuffer(RenderLayer.getArmorEntityGlint()),
                light, OverlayTexture.DEFAULT_UV, 1F, 1F, 1F, 1F);
        }
    }

    private static Identifier armorTexture(CustomItemData data, boolean inner)
    {
        String raw = inner ? data.armorTexture2 : data.armorTexture1;

        if (raw == null || raw.isEmpty())
        {
            raw = inner ? data.armorTexture1 : data.armorTexture2;
        }

        if (raw == null || raw.isEmpty())
        {
            raw = data.texture;
        }

        return raw == null || raw.isEmpty() ? null : Identifier.tryParse(raw);
    }
}

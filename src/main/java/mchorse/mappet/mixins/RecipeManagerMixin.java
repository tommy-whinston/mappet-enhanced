package mchorse.mappet.mixins;

import com.google.gson.JsonElement;
import mchorse.mappet.api.recipes.CustomRecipes;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.profiler.Profiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** Injects custom recipes whenever vanilla reloads its recipe list. */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin
{
    @Inject(
        method = "apply(Ljava/util/Map;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)V",
        at = @At("TAIL")
    )
    private void mappet$injectCustomRecipes(Map<Identifier, JsonElement> map, ResourceManager resourceManager,
        Profiler profiler, CallbackInfo ci)
    {
        CustomRecipes.applyToManager((RecipeManager) (Object) this);
    }
}

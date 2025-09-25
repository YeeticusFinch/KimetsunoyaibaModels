package com.lerdorf.kimetsunoyaibamodels.mixin;

import com.lerdorf.kimetsunoyaibamodels.ModelResourceResolver;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;

@Mixin(value = GeoModel.class, remap = false)
public class GeoModelMixin<T extends GeoAnimatable> {


    @Inject(method = "getModelResource", at = @At("RETURN"), cancellable = true, remap = false)
    private void onGetModelResource(T animatable, GeoRenderer<T> renderer, CallbackInfoReturnable<ResourceLocation> cir) {
        try {
            ResourceLocation originalModel = cir.getReturnValue();

            if (originalModel != null && originalModel.getPath().contains("biped.geo.json")) {
                // Extract entity name from the animatable object
                String entityName = extractEntityName(animatable);

                if (entityName != null && !entityName.isEmpty()) {
                    ResourceLocation resolvedModel = ModelResourceResolver.resolveEntityModel(entityName, originalModel);

                    if (!resolvedModel.equals(originalModel)) {
                        // Double-check that the resource still exists before using it
                        if (ModelResourceResolver.validateResourceExists(resolvedModel)) {
                            cir.setReturnValue(resolvedModel);
                        } else {
                            // Custom model no longer exists, clear cache and use default
                            ModelResourceResolver.clearCache();
                            // Use default model (don't set return value)
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Log error but don't crash the game
            System.err.println("[KimetsunoyaibaModels] Error in GeoModelMixin: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String extractEntityName(T animatable) {
        try {
            String className = animatable.getClass().getSimpleName().toLowerCase();

            // Try to extract meaningful entity name from class name
            // Common patterns: "EntityKanroji", "KanrojiEntity", etc.
            String entityName = className;

            if (entityName.startsWith("entity")) {
                entityName = entityName.substring(6);
            }
            if (entityName.endsWith("entity")) {
                entityName = entityName.substring(0, entityName.length() - 6);
            }

            return entityName;
        } catch (Exception e) {
            return null;
        }
    }
}
package com.lerdorf.kimetsunoyaibamodels;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class ModelResourceResolver {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, ResourceLocation> MODEL_CACHE = new HashMap<>();

    public static ResourceLocation resolveEntityModel(String entityName, ResourceLocation defaultModel) {
        if (MODEL_CACHE.containsKey(entityName)) {
            return MODEL_CACHE.get(entityName);
        }

        ResourceLocation specificModel = tryResolveSpecificModel(entityName, defaultModel);
        MODEL_CACHE.put(entityName, specificModel);
        return specificModel;
    }

    private static ResourceLocation tryResolveSpecificModel(String entityName, ResourceLocation defaultModel) {
        if (defaultModel == null) {
            return null;
        }

        // Extract the base filename without extension
        String defaultPath = defaultModel.getPath();
        String directory = defaultPath.substring(0, defaultPath.lastIndexOf('/') + 1);
        String fileName = defaultPath.substring(defaultPath.lastIndexOf('/') + 1);

        // Handle .geo.json extension properly
        String baseName;
        String extension;
        if (fileName.endsWith(".geo.json")) {
            baseName = fileName.substring(0, fileName.length() - ".geo.json".length());
            extension = ".geo.json";
        } else {
            int lastDot = fileName.lastIndexOf('.');
            baseName = fileName.substring(0, lastDot);
            extension = fileName.substring(lastDot);
        }

        // Try entity-specific model first (e.g., biped_kanroji.geo.json)
        String specificFileName = baseName + "_" + entityName + extension;
        ResourceLocation specificModel = ResourceLocation.fromNamespaceAndPath(defaultModel.getNamespace(), directory + specificFileName);

        if (resourceExists(specificModel)) {
            LOGGER.info("Using specific model for entity {}: {}", entityName, specificModel);
            return specificModel;
        }

        // Fall back to default model
        LOGGER.debug("No specific model found for entity {}, using default: {}", entityName, defaultModel);
        return defaultModel;
    }

    private static boolean resourceExists(ResourceLocation location) {
        try {
            ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
            return resourceManager.getResource(location).isPresent();
        } catch (Exception e) {
            LOGGER.debug("Resource check failed for {}: {}", location, e.getMessage());
            return false;
        }
    }

    public static boolean validateResourceExists(ResourceLocation location) {
        return resourceExists(location);
    }

    public static void clearCache() {
        MODEL_CACHE.clear();
        LOGGER.info("Model cache cleared");
    }
}
package me.vulkidium;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Vulkidium implements ClientModInitializer {
    public static final String MOD_ID = "vulkidium";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final String MOD_VERSION;
    public static final String COMMIT;

    private static volatile boolean enabled;
    private static volatile boolean compatible;

    static {
        ModContainer container = FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .orElseThrow(() -> new IllegalStateException(
                        "Vulkidium was loaded without a mod container"
                ));

        MOD_VERSION = container.getMetadata()
                .getVersion()
                .getFriendlyString();

        var commitValue = container.getMetadata()
                .getCustomValue("commit");

        COMMIT = commitValue == null
                ? "unknown"
                : commitValue.getAsString();
    }

    @Override
    public void onInitializeClient() {
        LOGGER.info("Starting Vulkidium {} ({})", MOD_VERSION, COMMIT);

        compatible = detectBaseCompatibility();

        if (!compatible) {
            enabled = false;
            LOGGER.warn("Vulkidium is unavailable on this installation.");
            return;
        }

        /*
         * The Vulkan backend will be initialized in the next stage.
         * We deliberately do not claim that Vulkan is active yet.
         */
        enabled = false;

        LOGGER.info(
                "Vulkidium bootstrap loaded. Vulkan terrain backend is not initialized yet."
        );
    }

    private static boolean detectBaseCompatibility() {
        FabricLoader loader = FabricLoader.getInstance();

        boolean sodiumPresent = loader.isModLoaded("sodium");
        boolean clientEnvironment = loader.getEnvironmentType()
                == net.fabricmc.loader.api.EnvType.CLIENT;

        if (!clientEnvironment) {
            LOGGER.warn("Vulkidium was loaded outside the client environment.");
            return false;
        }

        if (!sodiumPresent) {
            LOGGER.warn("Sodium was not detected.");
            return false;
        }

        return true;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static boolean isCompatible() {
        return compatible;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }
}

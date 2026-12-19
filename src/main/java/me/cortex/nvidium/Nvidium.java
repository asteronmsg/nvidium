package me.cortex.nvidium;

import me.cortex.nvidium.config.NvidiumConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Nvidium {
    public static final Logger LOGGER = LoggerFactory.getLogger("Vulkidium");

    public static final boolean IS_DEBUG =
            Boolean.parseBoolean(System.getProperty("vulkidium.debug", "false"));

    public static final String MOD_VERSION;

    public static boolean IS_COMPATIBLE = true;
    public static boolean IS_ENABLED = false;
    public static boolean IS_OPENGL = false;
    public static boolean FORCE_DISABLE = false;

    public static boolean SUPPORTS_PERSISTENT_SPARSE_ADDRESSABLE_BUFFER = false;
    public static boolean SUPPORT_NV_representative_fragment_test = false;
    public static boolean SUPPORT_VK_KHR_fragment_shader_barycentric = false;

    public static int SUBGROUP_SIZE = 32;

    public static final NvidiumConfig config = NvidiumConfig.loadOrCreate();

    static {
        ModContainer container = FabricLoader.getInstance()
                .getModContainer("vulkidium")
                .orElseThrow(() -> new IllegalStateException(
                        "Vulkidium mod container was not found"
                ));

        MOD_VERSION = container.getMetadata()
                .getVersion()
                .getFriendlyString();
    }

    private Nvidium() {
    }

    public static void checkSystemIsCapable() {
        IS_COMPATIBLE = false;
        IS_OPENGL = true;
        IS_ENABLED = false;

        LOGGER.info("Vulkidium is disabled because the active renderer is OpenGL.");
    }
}

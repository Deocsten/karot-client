package dev.karot.client;

import dev.karot.client.config.ConfigManager;
import dev.karot.client.module.ModuleManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Mod(modid = KarotClient.MODID, name = KarotClient.NAME, version = KarotClient.VERSION,
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class KarotClient {
    public static final String MODID = "karotclient";
    public static final String NAME = "Karot Client";
    public static final String VERSION = "1.0.0";
    public static final Logger LOGGER = LogManager.getLogger(NAME);

    /** Right Shift by default (rebindable in Options > Controls). */
    public static KeyBinding menuKey;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ModuleManager.init();
        ConfigManager.load();

        menuKey = new KeyBinding("Open Karot menu", Keyboard.KEY_RSHIFT, NAME);
        ClientRegistry.registerKeyBinding(menuKey);

        MinecraftForge.EVENT_BUS.register(new ClientEvents());
        Runtime.getRuntime().addShutdownHook(new Thread(ConfigManager::save, "Karot-ConfigSave"));
        LOGGER.info("{} {} loaded", NAME, VERSION);
    }
}

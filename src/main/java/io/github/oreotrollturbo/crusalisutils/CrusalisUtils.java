package io.github.oreotrollturbo.crusalisutils;

import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.commands.ClientCommands;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.DynmapFetcher;
import io.github.oreotrollturbo.crusalisutils.funnies.UpdateChecker;
import io.github.oreotrollturbo.crusalisutils.initialisation.ChatDetection;
import io.github.oreotrollturbo.crusalisutils.initialisation.Events;
import io.github.oreotrollturbo.crusalisutils.initialisation.binds.Binds;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.TitleScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;


public class CrusalisUtils implements ModInitializer {

	public static final String MOD_ID = "crusalisutils";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static boolean positionPingsDisabled = false;
	public static boolean locationSharingDisabled = false;
	public static boolean hitboxColoursDisabled = false;
	public static boolean flagToWaypointDisabled = false;

	private static boolean shown = false;

	public static String latestVersion = "";

	public static ModConfig config;

	@Override
	public void onInitialize() {

		AutoConfig.register(ModConfig.class, GsonConfigSerializer::new);

		Binds.initialiseKeyBinds();
		ChatDetection.setupChatDetection();

		ClientCommands.registerCommands();

		Events.setupEvents();

		DynmapFetcher.initialize();

		config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

		if (config.showUpdateScreen){ //TODO fix this later
			ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
				if (screen instanceof TitleScreen && !shown) {
					shown = true;

					boolean isLatest = UpdateChecker.isLatestVersion();
					LOGGER.info("Is latest version: " + isLatest);

					if (isLatest) {
						client.setScreen(new UpdateCheckScreen());
					}
				}
			});
		}
	}

	public static String getModVersion() {
		return FabricLoader.getInstance()
				.getModContainer(MOD_ID)
				.orElseThrow(() -> new RuntimeException("Mod not found: " + MOD_ID))
				.getMetadata()
				.getVersion()
				.getFriendlyString();
	}
}
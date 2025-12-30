package com.secretasain.legendaries;

import com.secretasain.legendaries.experience.LegendaryExperienceHandler;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.item.ItemStack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LegendariesMod implements ModInitializer {
	public static final String MOD_ID = "legendaries";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("Legendaries Mod initialized!");

		// Register block break event for tool experience
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			if (world.isClient) {
				return;
			}

			// Get the tool the player is using
			ItemStack tool = player.getMainHandStack();

			// Check if it's an activated legendary tool
			if (LegendaryUtils.isActivatedLegendaryItem(tool) && LegendaryUtils.isTool(tool)) {
				// Add experience to the tool
				LegendaryExperienceHandler.addToolXP(tool);
			}
		});

		LOGGER.info("Legendaries experience systems registered!");
	}
}


package com.secretasain.legendaries.handler;

import com.secretasain.legendaries.LegendariesMod;
import com.secretasain.legendaries.data.LegendaryData;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.item.ItemStack;

/**
 * Handles the activation of legendary items when they are named at an anvil.
 */
public class LegendaryActivationHandler {
	/**
	 * Activates an item as a legendary item.
	 * This should be called when an item is named at an anvil.
	 * 
	 * @param stack The item stack to activate
	 * @return true if the item was activated, false if it couldn't be activated
	 */
	public static boolean activateItem(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}

		// Check if item can become legendary
		if (!LegendaryUtils.canBecomeLegendary(stack)) {
			return false;
		}

		// Get existing legendary data or create new
		LegendaryData data = LegendaryUtils.getLegendaryData(stack);
		if (data == null) {
			// Create new legendary data
			data = new LegendaryData();
			LegendariesMod.LOGGER.debug("Created new legendary data for item: {}", stack.getItem().getName().getString());
		}

		// Activate the item if it's not already activated
		if (!data.isActivated()) {
			data.setActivated(true);
			LegendaryUtils.setLegendaryData(stack, data);
			LegendariesMod.LOGGER.info("Activated legendary item: {} (Type: {})", 
				stack.getItem().getName().getString(),
				LegendaryUtils.getItemType(stack));
			return true;
		}

		return false;
	}

	/**
	 * Checks if an item should be activated based on whether it has a custom name.
	 * 
	 * @param stack The item stack to check
	 * @return true if the item has a custom name and can be activated
	 */
	public static boolean shouldActivate(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}

		// Check if item can become legendary
		if (!LegendaryUtils.canBecomeLegendary(stack)) {
			return false;
		}

		// Check if item has a custom name (was renamed)
		if (!stack.hasCustomName()) {
			return false;
		}

		// Check if item is not already activated
		LegendaryData data = LegendaryUtils.getLegendaryData(stack);
		return data == null || !data.isActivated();
	}
}


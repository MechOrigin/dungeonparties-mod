package com.secretasain.legendaries.stats;

import com.secretasain.legendaries.LegendariesMod;
import com.secretasain.legendaries.data.LegendaryData;
import com.secretasain.legendaries.data.LegendaryItemType;
import com.secretasain.legendaries.data.LegendaryStatBonuses;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.item.ItemStack;

import java.util.Random;

/**
 * Handles stat bonuses for legendary items when they level up.
 */
public class LegendaryStatHandler {
	private static final Random RANDOM = new Random();
	
	// Stat gain chances
	private static final double MINOR_LEVEL_STAT_CHANCE = 0.33; // 33% chance

	/**
	 * Processes stat gains for a minor level up.
	 * Has a 33% chance to increase stats.
	 * 
	 * @param data The legendary data
	 * @param itemType The type of item (weapon, armor, tool)
	 * @return true if stats were increased, false otherwise
	 */
	public static boolean processMinorLevelStatGain(LegendaryData data, LegendaryItemType itemType) {
		if (data == null || itemType == null) {
			return false;
		}

		// Roll for stat gain (33% chance)
		if (RANDOM.nextDouble() >= MINOR_LEVEL_STAT_CHANCE) {
			LegendariesMod.LOGGER.debug("Minor level stat gain failed (33% chance)");
			return false;
		}

		// Increase appropriate stat based on item type
		LegendaryStatBonuses bonuses = data.getStatBonuses();
		switch (itemType) {
			case WEAPON:
				bonuses.increaseDamage();
				bonuses.increaseDurability();
				LegendariesMod.LOGGER.debug("Minor level: Increased weapon damage and durability");
				break;
			case ARMOR:
				bonuses.increaseArmor();
				bonuses.increaseDurability();
				LegendariesMod.LOGGER.debug("Minor level: Increased armor and durability");
				break;
			case TOOL:
				bonuses.increaseMiningSpeed();
				bonuses.increaseDurability();
				LegendariesMod.LOGGER.debug("Minor level: Increased tool mining speed and durability");
				break;
		}

		return true;
	}

	/**
	 * Processes stat gains for a major level up.
	 * Always increases stats (100% chance).
	 * 
	 * @param data The legendary data
	 * @param itemType The type of item (weapon, armor, tool)
	 */
	public static void processMajorLevelStatGain(LegendaryData data, LegendaryItemType itemType) {
		if (data == null || itemType == null) {
			return;
		}

		// Always increase stats on major level up
		LegendaryStatBonuses bonuses = data.getStatBonuses();
		switch (itemType) {
			case WEAPON:
				bonuses.increaseDamage();
				bonuses.increaseDurability();
				LegendariesMod.LOGGER.debug("Major level: Increased weapon damage and durability");
				break;
			case ARMOR:
				bonuses.increaseArmor();
				bonuses.increaseDurability();
				LegendariesMod.LOGGER.debug("Major level: Increased armor and durability");
				break;
			case TOOL:
				bonuses.increaseMiningSpeed();
				bonuses.increaseDurability();
				LegendariesMod.LOGGER.debug("Major level: Increased tool mining speed and durability");
				break;
		}
	}

	/**
	 * Processes stat gains when an item levels up.
	 * Handles both minor and major level ups.
	 * 
	 * @param data The legendary data
	 * @param itemStack The item stack (to determine item type)
	 * @param oldMinorLevel The previous minor level
	 * @param oldMajorLevel The previous major level
	 */
	public static void processLevelUpStats(LegendaryData data, ItemStack itemStack, 
	                                       int oldMinorLevel, int oldMajorLevel) {
		if (data == null || itemStack == null || itemStack.isEmpty()) {
			return;
		}

		LegendaryItemType itemType = LegendaryUtils.getItemType(itemStack);
		if (itemType == null) {
			return;
		}

		int newMinorLevel = data.getMinorLevel();
		int newMajorLevel = data.getMajorLevel();

		// Check for minor level ups
		int minorLevelsGained = newMinorLevel - oldMinorLevel;
		for (int i = 0; i < minorLevelsGained; i++) {
			processMinorLevelStatGain(data, itemType);
		}

		// Check for major level ups
		int majorLevelsGained = newMajorLevel - oldMajorLevel;
		for (int i = 0; i < majorLevelsGained; i++) {
			processMajorLevelStatGain(data, itemType);
		}
	}

	/**
	 * Gets the stat bonuses for an item based on its legendary data.
	 * 
	 * @param data The legendary data
	 * @param itemType The type of item
	 * @return The stat bonuses
	 */
	public static LegendaryStatBonuses getStatBonuses(LegendaryData data, LegendaryItemType itemType) {
		if (data == null) {
			return new LegendaryStatBonuses();
		}
		return data.getStatBonuses();
	}
}


package com.secretasain.legendaries.experience;

import com.secretasain.legendaries.LegendariesMod;
import com.secretasain.legendaries.data.LegendaryData;
import com.secretasain.legendaries.stats.LegendaryStatHandler;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

/**
 * Handles adding experience to legendary items based on various actions.
 */
public class LegendaryExperienceHandler {
	/**
	 * Adds experience to a weapon when it's used to attack an entity.
	 * 
	 * @param weapon The weapon item stack
	 * @param target The entity that was attacked
	 * @return true if experience was added, false otherwise
	 */
	public static boolean addWeaponXP(ItemStack weapon, LivingEntity target) {
		if (weapon == null || weapon.isEmpty() || target == null) {
			return false;
		}

		// Check if item is activated legendary weapon
		if (!LegendaryUtils.isActivatedLegendaryItem(weapon) || !LegendaryUtils.isWeapon(weapon)) {
			return false;
		}

		// Calculate experience
		int xp = LegendaryExperienceCalculator.calculateWeaponXP(target);
		if (xp <= 0) {
			return false;
		}

		// Get legendary data and add experience
		LegendaryData data = LegendaryUtils.getLegendaryData(weapon);
		if (data == null) {
			return false;
		}

		int oldMinorLevel = data.getMinorLevel();
		int oldMajorLevel = data.getMajorLevel();
		boolean leveledUp = data.addExperience(xp);

		// Process stat gains if leveled up
		if (leveledUp) {
			LegendaryStatHandler.processLevelUpStats(data, weapon, oldMinorLevel, oldMajorLevel);
			LegendariesMod.LOGGER.debug("Weapon leveled up! Minor: {} -> {}, Major: {} -> {}", 
				oldMinorLevel, data.getMinorLevel(), oldMajorLevel, data.getMajorLevel());
		}

		// Save updated data
		LegendaryUtils.setLegendaryData(weapon, data);

		return true;
	}

	/**
	 * Adds experience to armor when it's repaired at an anvil.
	 * 
	 * @param armor The armor item stack
	 * @param repairAmount The amount of durability repaired
	 * @return true if experience was added, false otherwise
	 */
	public static boolean addArmorXP(ItemStack armor, int repairAmount) {
		LegendariesMod.LOGGER.debug("addArmorXP called - armor: {}, repairAmount: {}", armor != null ? armor.getItem().toString() : "null", repairAmount);
		
		if (armor == null || armor.isEmpty() || repairAmount <= 0) {
			LegendariesMod.LOGGER.debug("addArmorXP: Early return - armor null/empty or repairAmount <= 0");
			return false;
		}

		// Check if item is activated legendary armor
		boolean isActivated = LegendaryUtils.isActivatedLegendaryItem(armor);
		boolean isArmor = LegendaryUtils.isArmor(armor);
		LegendariesMod.LOGGER.debug("addArmorXP: isActivated={}, isArmor={}", isActivated, isArmor);
		
		if (!isActivated || !isArmor) {
			LegendariesMod.LOGGER.debug("addArmorXP: Early return - not activated or not armor");
			return false;
		}

		// Calculate experience
		int xp = LegendaryExperienceCalculator.calculateArmorXP(repairAmount);
		LegendariesMod.LOGGER.debug("addArmorXP: Calculated XP: {} from repairAmount: {}", xp, repairAmount);
		
		if (xp <= 0) {
			LegendariesMod.LOGGER.debug("addArmorXP: Early return - XP <= 0");
			return false;
		}

		// Get legendary data and add experience
		LegendaryData data = LegendaryUtils.getLegendaryData(armor);
		if (data == null) {
			LegendariesMod.LOGGER.debug("addArmorXP: Early return - data is null");
			return false;
		}

		int oldMinorLevel = data.getMinorLevel();
		int oldMajorLevel = data.getMajorLevel();
		int oldXP = data.getExperience();
		boolean leveledUp = data.addExperience(xp);
		int newXP = data.getExperience();

		LegendariesMod.LOGGER.debug("addArmorXP: XP {} -> {} (added {}), Leveled up: {}", oldXP, newXP, xp, leveledUp);

		// Process stat gains if leveled up
		if (leveledUp) {
			LegendaryStatHandler.processLevelUpStats(data, armor, oldMinorLevel, oldMajorLevel);
			LegendariesMod.LOGGER.debug("Armor leveled up! Minor: {} -> {}, Major: {} -> {}", 
				oldMinorLevel, data.getMinorLevel(), oldMajorLevel, data.getMajorLevel());
		}

		// Save updated data
		LegendaryUtils.setLegendaryData(armor, data);
		LegendariesMod.LOGGER.debug("addArmorXP: Data saved to armor stack");

		return true;
	}

	/**
	 * Adds experience to armor when it takes damage (protects the player).
	 * 
	 * @param armor The armor item stack
	 * @param damageAmount The amount of damage taken
	 * @return true if experience was added, false otherwise
	 */
	public static boolean addArmorDamageXP(ItemStack armor, int damageAmount) {
		if (armor == null || armor.isEmpty() || damageAmount <= 0) {
			return false;
		}

		// Check if item is activated legendary armor
		if (!LegendaryUtils.isActivatedLegendaryItem(armor) || !LegendaryUtils.isArmor(armor)) {
			return false;
		}

		// Calculate experience
		int xp = LegendaryExperienceCalculator.calculateArmorDamageXP(damageAmount);
		if (xp <= 0) {
			return false;
		}

		// Get legendary data and add experience
		LegendaryData data = LegendaryUtils.getLegendaryData(armor);
		if (data == null) {
			return false;
		}

		int oldMinorLevel = data.getMinorLevel();
		int oldMajorLevel = data.getMajorLevel();
		boolean leveledUp = data.addExperience(xp);

		// Process stat gains if leveled up
		if (leveledUp) {
			LegendaryStatHandler.processLevelUpStats(data, armor, oldMinorLevel, oldMajorLevel);
			LegendariesMod.LOGGER.debug("Armor leveled up from damage! Minor: {} -> {}, Major: {} -> {}", 
				oldMinorLevel, data.getMinorLevel(), oldMajorLevel, data.getMajorLevel());
		}

		// Save updated data
		LegendaryUtils.setLegendaryData(armor, data);

		return true;
	}

	/**
	 * Adds experience to a tool when it's used to break a block.
	 * 
	 * @param tool The tool item stack
	 * @return true if experience was added, false otherwise
	 */
	public static boolean addToolXP(ItemStack tool) {
		if (tool == null || tool.isEmpty()) {
			return false;
		}

		// Check if item is activated legendary tool
		if (!LegendaryUtils.isActivatedLegendaryItem(tool) || !LegendaryUtils.isTool(tool)) {
			return false;
		}

		// Calculate experience
		int xp = LegendaryExperienceCalculator.calculateToolXP();
		if (xp <= 0) {
			return false;
		}

		// Get legendary data and add experience
		LegendaryData data = LegendaryUtils.getLegendaryData(tool);
		if (data == null) {
			return false;
		}

		int oldMinorLevel = data.getMinorLevel();
		int oldMajorLevel = data.getMajorLevel();
		boolean leveledUp = data.addExperience(xp);

		// Process stat gains if leveled up
		if (leveledUp) {
			LegendaryStatHandler.processLevelUpStats(data, tool, oldMinorLevel, oldMajorLevel);
			LegendariesMod.LOGGER.debug("Tool leveled up! Minor: {} -> {}, Major: {} -> {}", 
				oldMinorLevel, data.getMinorLevel(), oldMajorLevel, data.getMajorLevel());
		}

		// Save updated data
		LegendaryUtils.setLegendaryData(tool, data);

		return true;
	}
}


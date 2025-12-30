package com.secretasain.legendaries.experience;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.PassiveEntity;

/**
 * Calculates experience values for legendary items based on different actions.
 */
public class LegendaryExperienceCalculator {
	// Base experience values
	private static final int WEAPON_XP_HOSTILE = 1;
	private static final float WEAPON_XP_PASSIVE = 0.5f;
	private static final int ARMOR_XP_BASE = 1; // Base XP, will be multiplied by 1.5
	private static final int TOOL_XP_PER_BLOCK = 1;

	/**
	 * Calculates experience for a weapon attack.
	 * Returns 1 XP for hostile mobs, 0.5 XP for passive mobs.
	 * Since we use integers, passive mobs return 0 (0.5 rounded down).
	 * In practice, this means passive mobs don't give XP, or we could track partial XP separately.
	 * 
	 * @param target The entity that was attacked
	 * @return The experience amount (0 for passive, 1 for hostile)
	 */
	public static int calculateWeaponXP(LivingEntity target) {
		if (target == null) {
			return 0;
		}

		// Check if target is a passive entity (cow, pig, sheep, etc.)
		if (target instanceof PassiveEntity) {
			// Passive mobs give 0.5 XP, but we use integers
			// For now, return 0 (0.5 rounded down)
			// TODO: Could implement a counter system where every 2 passive hits = 1 XP
			return 0;
		}

		// For hostile mobs and other entities, give full XP
		return WEAPON_XP_HOSTILE;
	}

	/**
	 * Calculates experience for armor repair.
	 * Returns 1.5x the base repair experience.
	 * 
	 * @param repairAmount The amount of durability repaired
	 * @return The experience amount
	 */
	public static int calculateArmorXP(int repairAmount) {
		if (repairAmount <= 0) {
			return 0;
		}

		// 1.5x base XP per repair point
		return (int) (ARMOR_XP_BASE * 1.5f * repairAmount);
	}

	/**
	 * Calculates experience for armor taking damage.
	 * Returns 1 XP per point of damage taken (armor absorbs).
	 * 
	 * @param damageAmount The amount of damage taken
	 * @return The experience amount
	 */
	public static int calculateArmorDamageXP(int damageAmount) {
		if (damageAmount <= 0) {
			return 0;
		}

		// 1 XP per point of damage (armor protects the player)
		return damageAmount;
	}

	/**
	 * Calculates experience for tool usage (mining/harvesting).
	 * Returns 1 XP per block broken.
	 * 
	 * @return The experience amount (always 1 per block)
	 */
	public static int calculateToolXP() {
		return TOOL_XP_PER_BLOCK;
	}

	/**
	 * Gets the base weapon XP for hostile mobs.
	 */
	public static int getWeaponXPHostile() {
		return WEAPON_XP_HOSTILE;
	}

	/**
	 * Gets the base weapon XP for passive mobs.
	 */
	public static float getWeaponXPPassive() {
		return WEAPON_XP_PASSIVE;
	}

	/**
	 * Gets the base armor XP multiplier.
	 */
	public static float getArmorXPMultiplier() {
		return 1.5f;
	}

	/**
	 * Gets the base tool XP per block.
	 */
	public static int getToolXPPerBlock() {
		return TOOL_XP_PER_BLOCK;
	}
}


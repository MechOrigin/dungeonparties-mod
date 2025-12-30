package com.secretasain.legendaries.data;

import net.minecraft.nbt.NbtCompound;

/**
 * Core data class that stores all legendary information for an item.
 * This data is stored in the item's NBT and persists across saves.
 */
public class LegendaryData {
	private static final int BASE_XP_PER_MINOR_LEVEL = 10; // Base XP at Major Level 0
	private static final int XP_INCREASE_PER_MAJOR_LEVEL = 1; // Increase XP requirement by this amount per major level
	private static final int MINOR_LEVELS_PER_MAJOR = 10;

	private int experience = 0;
	private int minorLevel = 0;
	private int majorLevel = 0;
	private boolean activated = false;
	private LegendaryStatBonuses statBonuses = new LegendaryStatBonuses();

	public LegendaryData() {
	}

	public LegendaryData(boolean activated) {
		this.activated = activated;
	}

	public int getExperience() {
		return experience;
	}

	public void setExperience(int experience) {
		this.experience = experience;
	}

	public int getMinorLevel() {
		return minorLevel;
	}

	public void setMinorLevel(int minorLevel) {
		this.minorLevel = minorLevel;
	}

	public int getMajorLevel() {
		return majorLevel;
	}

	public void setMajorLevel(int majorLevel) {
		this.majorLevel = majorLevel;
	}

	public boolean isActivated() {
		return activated;
	}

	public void setActivated(boolean activated) {
		this.activated = activated;
	}

	public LegendaryStatBonuses getStatBonuses() {
		return statBonuses;
	}

	public void setStatBonuses(LegendaryStatBonuses statBonuses) {
		this.statBonuses = statBonuses;
	}

	/**
	 * Gets the current rarity based on major level.
	 */
	public LegendaryRarity getRarity() {
		return LegendaryRarity.fromMajorLevel(majorLevel);
	}

	/**
	 * Gets the experience needed for the next minor level.
	 * XP requirement increases by 1 per major level to make leveling progressively harder.
	 * Formula: BASE_XP_PER_MINOR_LEVEL + (majorLevel * XP_INCREASE_PER_MAJOR_LEVEL)
	 * 
	 * Examples:
	 * - Major Level 0: 10 XP per minor level
	 * - Major Level 1: 11 XP per minor level
	 * - Major Level 5: 15 XP per minor level
	 * - Major Level 15: 25 XP per minor level
	 */
	public int getXPForNextMinorLevel() {
		return BASE_XP_PER_MINOR_LEVEL + (majorLevel * XP_INCREASE_PER_MAJOR_LEVEL);
	}

	/**
	 * Gets the total experience needed to reach the next major level.
	 * This is the sum of all minor level XP requirements within the current major level.
	 * Since XP requirements increase per major level, this calculates the total for the current major level.
	 */
	public int getXPForNextMajorLevel() {
		// Calculate total XP needed for all 10 minor levels in the current major level
		// Each minor level in this major level requires: BASE_XP + (majorLevel * INCREASE)
		int xpPerMinor = getXPForNextMinorLevel();
		return MINOR_LEVELS_PER_MAJOR * xpPerMinor;
	}

	/**
	 * Gets the current experience progress within the current minor level.
	 * This accounts for the fact that XP requirements change per major level.
	 */
	public int getCurrentMinorLevelXP() {
		// Calculate total XP spent on previous minor levels
		int totalXPForPreviousLevels = calculateTotalXPForLevels(minorLevel);
		return experience - totalXPForPreviousLevels;
	}
	
	/**
	 * Calculates the total XP needed to reach a specific minor level.
	 * This accounts for increasing XP requirements per major level.
	 */
	private int calculateTotalXPForLevels(int targetMinorLevel) {
		int totalXP = 0;
		int currentMajor = 0;
		
		// Calculate XP for each minor level up to the target
		for (int minor = 0; minor < targetMinorLevel; minor++) {
			// Determine which major level this minor level belongs to
			if (minor > 0 && minor % MINOR_LEVELS_PER_MAJOR == 0) {
				currentMajor++;
			}
			
			// Calculate XP requirement for this minor level
			int xpForThisMinor = BASE_XP_PER_MINOR_LEVEL + (currentMajor * XP_INCREASE_PER_MAJOR_LEVEL);
			totalXP += xpForThisMinor;
		}
		
		return totalXP;
	}

	/**
	 * Gets the total experience needed to reach the next minor level.
	 * This is the XP requirement for the current major level.
	 */
	public int getTotalXPForNextMinorLevel() {
		return getXPForNextMinorLevel();
	}

	/**
	 * Adds experience to this legendary item.
	 * Returns true if a level up occurred.
	 */
	public boolean addExperience(int amount) {
		if (!activated) {
			return false;
		}

		this.experience += amount;
		return checkAndProcessLevelUps();
	}

	/**
	 * Checks if enough experience for level up and processes it.
	 * Returns true if a level up occurred.
	 * 
	 * This method accounts for increasing XP requirements per major level.
	 * It calculates the total XP needed for each level and checks if we have enough.
	 * 
	 * Note: 'experience' is cumulative total XP, not XP in current level.
	 * We calculate total XP needed for each level and compare.
	 */
	private boolean checkAndProcessLevelUps() {
		boolean leveledUp = false;

		// Keep leveling up as long as we have enough total XP
		while (minorLevel < (majorLevel + 1) * MINOR_LEVELS_PER_MAJOR) {
			// Calculate total XP needed to reach the next minor level
			int totalXPForNextLevel = calculateTotalXPForLevels(minorLevel + 1);
			
			// Check if we have enough total XP for the next level
			if (experience >= totalXPForNextLevel) {
				// Level up to next minor level
				minorLevel++;
				leveledUp = true;

				// Check if we've reached a new major level
				if (minorLevel % MINOR_LEVELS_PER_MAJOR == 0) {
					majorLevel++;
				}
			} else {
				// Not enough XP for next level, stop checking
				break;
			}
		}

		return leveledUp;
	}

	/**
	 * Writes this legendary data to NBT.
	 */
	public NbtCompound toNbt() {
		NbtCompound nbt = new NbtCompound();
		nbt.putInt("experience", experience);
		nbt.putInt("minorLevel", minorLevel);
		nbt.putInt("majorLevel", majorLevel);
		nbt.putBoolean("activated", activated);
		nbt.put("statBonuses", statBonuses.toNbt());
		return nbt;
	}

	/**
	 * Reads legendary data from NBT.
	 */
	public static LegendaryData fromNbt(NbtCompound nbt) {
		LegendaryData data = new LegendaryData();
		data.experience = nbt.getInt("experience");
		data.minorLevel = nbt.getInt("minorLevel");
		data.majorLevel = nbt.getInt("majorLevel");
		data.activated = nbt.getBoolean("activated");
		
		if (nbt.contains("statBonuses")) {
			data.statBonuses = LegendaryStatBonuses.fromNbt(nbt.getCompound("statBonuses"));
		} else {
			data.statBonuses = new LegendaryStatBonuses();
		}

		return data;
	}
}


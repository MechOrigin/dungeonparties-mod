package com.secretasain.legendaries.data;

/**
 * Constants for NBT keys used to store legendary data on items.
 */
public class LegendaryNbtKeys {
	/**
	 * The root NBT compound key for all legendary data.
	 */
	public static final String ROOT = "legendaries";

	// Keys within the legendary NBT compound
	public static final String EXPERIENCE = "experience";
	public static final String MINOR_LEVEL = "minorLevel";
	public static final String MAJOR_LEVEL = "majorLevel";
	public static final String ACTIVATED = "activated";
	public static final String STAT_BONUSES = "statBonuses";

	// Keys within stat bonuses
	public static final String DAMAGE = "damage";
	public static final String ARMOR = "armor";
	public static final String MINING_SPEED = "miningSpeed";
	public static final String DURABILITY = "durability";
	public static final String STAT_GAIN_COUNT = "statGainCount";
}


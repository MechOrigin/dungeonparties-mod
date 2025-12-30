package com.secretasain.legendaries.data;

import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Represents the rarity tier of a legendary item.
 * Items progress through these rarities as they level up.
 */
public enum LegendaryRarity {
	COMMON("Common", Formatting.GRAY),
	UNCOMMON("Uncommon", Formatting.GREEN),
	RARE("Rare", Formatting.BLUE),
	EPIC("Epic", Formatting.LIGHT_PURPLE);

	private final String displayName;
	private final Formatting color;

	LegendaryRarity(String displayName, Formatting color) {
		this.displayName = displayName;
		this.color = color;
	}

	public String getDisplayName() {
		return displayName;
	}

	public Formatting getColor() {
		return color;
	}

	public Text getFormattedText() {
		return Text.literal(displayName).formatted(color);
	}

	/**
	 * Gets the rarity for a given major level.
	 * Major levels 0-4: Common
	 * Major levels 5-9: Uncommon
	 * Major levels 10-14: Rare
	 * Major levels 15-19: Epic
	 */
	public static LegendaryRarity fromMajorLevel(int majorLevel) {
		if (majorLevel < 5) {
			return COMMON;
		} else if (majorLevel < 10) {
			return UNCOMMON;
		} else if (majorLevel < 15) {
			return RARE;
		} else {
			return EPIC;
		}
	}
}


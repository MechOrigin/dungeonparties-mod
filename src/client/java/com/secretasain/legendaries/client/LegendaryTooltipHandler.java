package com.secretasain.legendaries.client;

import com.secretasain.legendaries.data.LegendaryData;
import com.secretasain.legendaries.data.LegendaryItemType;
import com.secretasain.legendaries.data.LegendaryRarity;
import com.secretasain.legendaries.data.LegendaryStatBonuses;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Client-side handler for displaying legendary item information in tooltips.
 */
public class LegendaryTooltipHandler {
	/**
	 * Adds legendary tooltip lines to an item stack.
	 * 
	 * @param stack The item stack
	 * @param tooltip The tooltip list to add lines to
	 * @param context The tooltip context (can be null)
	 */
	public static void addTooltipLines(ItemStack stack, List<Text> tooltip, Object context) {
		if (stack == null || stack.isEmpty()) {
			return;
		}

		// Get legendary data first (before fixing colors)
		LegendaryData data = LegendaryUtils.getLegendaryData(stack);
		
		// Fix armor tooltip colors - make base armor value green instead of blue
		// Do this for ALL armor, not just legendary
		// Do this BEFORE adding our custom tooltip lines so it doesn't affect them
		if (LegendaryUtils.isArmor(stack)) {
			fixArmorTooltipColors(tooltip, stack);
		}

		// Now check if item is legendary and add our custom tooltip
		if (data == null || !data.isActivated()) {
			return;
		}

		// Get item type
		LegendaryItemType itemType = LegendaryUtils.getItemType(stack);
		if (itemType == null) {
			return;
		}

		// Add empty line for separation
		tooltip.add(Text.empty());

		// Add rarity with color
		LegendaryRarity rarity = data.getRarity();
		tooltip.add(Text.literal("Rarity: ").formatted(Formatting.GRAY)
			.append(rarity.getFormattedText()));

		// Add level information
		tooltip.add(Text.literal("Minor Level: ").formatted(Formatting.GRAY)
			.append(Text.literal(String.valueOf(data.getMinorLevel())).formatted(Formatting.WHITE)));
		tooltip.add(Text.literal("Major Level: ").formatted(Formatting.GRAY)
			.append(Text.literal(String.valueOf(data.getMajorLevel())).formatted(Formatting.WHITE)));

		// Add experience information
		int currentXP = data.getCurrentMinorLevelXP();
		int neededXP = data.getTotalXPForNextMinorLevel();
		tooltip.add(Text.literal("Experience: ").formatted(Formatting.GRAY)
			.append(Text.literal(currentXP + "/" + neededXP).formatted(Formatting.WHITE)));

		// Add stat bonuses
		LegendaryStatBonuses bonuses = data.getStatBonuses();
		addStatBonuses(tooltip, bonuses, itemType);

		// Add shift tooltip hint
		tooltip.add(Text.empty());
		tooltip.add(Text.literal("Hold ").formatted(Formatting.DARK_GRAY)
			.append(Text.literal("SHIFT").formatted(Formatting.YELLOW))
			.append(Text.literal(" for details").formatted(Formatting.DARK_GRAY)));

		// Add shift information if shift is held
		if (Screen.hasShiftDown()) {
			addShiftTooltip(tooltip, data, bonuses, itemType);
		}
	}

	/**
	 * Adds stat bonus lines to the tooltip.
	 */
	private static void addStatBonuses(List<Text> tooltip, LegendaryStatBonuses bonuses, LegendaryItemType itemType) {
		if (bonuses == null) {
			return;
		}

		tooltip.add(Text.empty());
		tooltip.add(Text.literal("Stat Bonuses:").formatted(Formatting.GOLD));

		switch (itemType) {
			case WEAPON:
				if (bonuses.getDamageBonus() > 0) {
					tooltip.add(Text.literal("  Damage: +").formatted(Formatting.GRAY)
						.append(Text.literal(String.valueOf(bonuses.getDamageBonus())).formatted(Formatting.BLUE)));
				}
				break;
			case ARMOR:
				if (bonuses.getArmorBonus() > 0) {
					// Format the number as a string first, then create a properly formatted text component
					String armorValue = String.format("%.1f", bonuses.getArmorBonus());
					// Create the entire line with gray label and blue value
					net.minecraft.text.MutableText armorLine = Text.literal("  Armor: +").formatted(Formatting.GRAY)
						.append(Text.literal(armorValue).formatted(Formatting.BLUE));
					tooltip.add(armorLine);
				}
				break;
			case TOOL:
				if (bonuses.getMiningSpeedBonus() > 0) {
					// Format the number as a string first, then create a single blue text component
					String speedValue = String.format("%.1f", bonuses.getMiningSpeedBonus());
					tooltip.add(Text.literal("  Mining Speed: +").formatted(Formatting.GRAY)
						.append(Text.literal(speedValue).formatted(Formatting.BLUE)));
				}
				break;
		}

		if (bonuses.getDurabilityBonus() > 0) {
			tooltip.add(Text.literal("  Durability: +").formatted(Formatting.GRAY)
				.append(Text.literal(String.valueOf(bonuses.getDurabilityBonus())).formatted(Formatting.BLUE)));
		}
	}

	/**
	 * Adds detailed shift tooltip information.
	 */
	private static void addShiftTooltip(List<Text> tooltip, LegendaryData data, 
	                                   LegendaryStatBonuses bonuses, LegendaryItemType itemType) {
		tooltip.add(Text.empty());
		tooltip.add(Text.literal("Detailed Information:").formatted(Formatting.AQUA));

		// Add stat gain count
		if (bonuses != null) {
			tooltip.add(Text.literal("Stats Increased: ").formatted(Formatting.GRAY)
				.append(Text.literal(String.valueOf(bonuses.getStatGainCount())).formatted(Formatting.WHITE))
				.append(Text.literal(" times").formatted(Formatting.GRAY)));
		}

		// Add total experience
		tooltip.add(Text.literal("Total Experience: ").formatted(Formatting.GRAY)
			.append(Text.literal(String.valueOf(data.getExperience())).formatted(Formatting.WHITE)));

		// Add rarity progression info
		int majorLevel = data.getMajorLevel();
		int nextRarityLevel = getNextRarityMajorLevel(majorLevel);
		
		if (nextRarityLevel > 0) {
			LegendaryRarity nextRarity = LegendaryRarity.fromMajorLevel(nextRarityLevel);
			tooltip.add(Text.literal("Next Rarity (").formatted(Formatting.GRAY)
				.append(nextRarity.getFormattedText())
				.append(Text.literal("): Major Level ").formatted(Formatting.GRAY))
				.append(Text.literal(String.valueOf(nextRarityLevel)).formatted(Formatting.WHITE)));
		} else {
			tooltip.add(Text.literal("Max Rarity Reached!").formatted(Formatting.LIGHT_PURPLE));
		}
	}

	/**
	 * Gets the major level needed for the next rarity tier.
	 * Returns -1 if already at max rarity.
	 */
	private static int getNextRarityMajorLevel(int currentMajorLevel) {
		if (currentMajorLevel < 5) {
			return 5; // Uncommon
		} else if (currentMajorLevel < 10) {
			return 10; // Rare
		} else if (currentMajorLevel < 15) {
			return 15; // Epic
		} else {
			return -1; // Max rarity
		}
	}

	/**
	 * Fixes armor tooltip colors - changes base armor and armor toughness values from blue to green.
	 * Modifiers remain blue (they're already blue by default).
	 * 
	 * Minecraft renders armor attributes in blue, but we want base values in green
	 * to match the behavior of attack damage (which is green).
	 * 
	 * Format: "+X Armor" and "+X Armor Toughness" should have the number in green.
	 */
	private static void fixArmorTooltipColors(List<Text> tooltip, ItemStack stack) {
		for (int i = 0; i < tooltip.size(); i++) {
			Text line = tooltip.get(i);
			String fullText = line.getString();
			String lowerText = fullText.toLowerCase();
			
			// Check if this line contains armor information (but not our legendary modifiers)
			// Exclude our custom tooltip lines: "  Armor: +" (our stat bonuses section)
			// Vanilla tooltips have format "+X Armor" (no colon before Armor)
			// Our custom tooltips have format "  Armor: +X" (has colon and spaces)
			// CRITICAL: Exclude any line that has "Armor: +" pattern (our custom format)
			if (lowerText.contains("armor") && !lowerText.contains("armor bonus") && !lowerText.contains("legendary")
				&& !lowerText.contains("stat bonuses") && !fullText.contains("Armor: +") && !fullText.contains("  Armor:")
				&& !fullText.matches(".*Armor:\\s*\\+.*")) {
				// Try to match "+X Armor" or "+X.X Armor" pattern - supports decimals
				java.util.regex.Pattern armorPattern1 = java.util.regex.Pattern.compile("(\\+?)(\\d+(?:\\.\\d+)?)\\s+[Aa]rmor(?!\\s+[Tt]oughness)", java.util.regex.Pattern.CASE_INSENSITIVE);
				java.util.regex.Matcher matcher1 = armorPattern1.matcher(fullText);
				
				// Try to match "+X Armor Toughness" or "+X.X Armor Toughness" pattern - supports decimals
				java.util.regex.Pattern armorPattern2 = java.util.regex.Pattern.compile("(\\+?)(\\d+(?:\\.\\d+)?)\\s+[Aa]rmor\\s+[Tt]oughness", java.util.regex.Pattern.CASE_INSENSITIVE);
				java.util.regex.Matcher matcher2 = armorPattern2.matcher(fullText);
				
				java.util.regex.Matcher matcher = null;
				if (matcher1.find()) {
					matcher = matcher1;
				} else if (matcher2.find()) {
					matcher = matcher2;
				}
				
				if (matcher != null) {
					// Extract the armor value to check if it's base armor or a modifier
					String armorValueStr = matcher.group(2);
					try {
						double armorValue = Double.parseDouble(armorValueStr);
						
						// Get the base armor value of the item
						net.minecraft.item.Item item = stack.getItem();
						int baseArmor = 0;
						if (item instanceof net.minecraft.item.ArmorItem armorItem) {
							baseArmor = armorItem.getProtection();
						}
						
						// Check if this is a legendary item with armor bonuses
						LegendaryData data = LegendaryUtils.getLegendaryData(stack);
						boolean isLegendary = data != null && data.isActivated();
						float legendaryBonus = 0.0f;
						if (isLegendary) {
							LegendaryStatBonuses bonuses = data.getStatBonuses();
							if (bonuses != null) {
								legendaryBonus = bonuses.getArmorBonus();
							}
						}
						
						// For legendary items: only change base armor to green, leave all bonuses blue
						// For non-legendary items: change base armor to green
						boolean shouldChangeToGreen = false;
						
						if (isLegendary && legendaryBonus > 0) {
							// Item is legendary with bonuses
							// Only change to green if it matches base armor AND doesn't match legendary bonus
							boolean matchesBaseArmor = Math.abs(armorValue - baseArmor) < 0.1;
							boolean matchesLegendaryBonus = Math.abs(armorValue - legendaryBonus) < 0.1;
							
							// Only change to green if it matches base armor but NOT the legendary bonus
							if (matchesBaseArmor && !matchesLegendaryBonus) {
								shouldChangeToGreen = true;
							}
							// If it matches legendary bonus, leave it blue
							// If it doesn't match either, leave it blue (it's some other modifier)
						} else {
							// Item is not legendary, or has no bonuses
							// Change to green if it matches base armor
							if (armorValue > 0 && Math.abs(armorValue - baseArmor) < 0.1) {
								shouldChangeToGreen = true;
							}
						}
						
						if (shouldChangeToGreen) {
							// Make the entire matched part dark green (matching attack damage behavior)
							// The full match includes the number and "Armor" or "Armor Toughness"
							int matchStart = matcher.start();
							int matchEnd = matcher.end();
							
							String before = fullText.substring(0, matchStart);
							String matchedPart = fullText.substring(matchStart, matchEnd);
							String after = fullText.substring(matchEnd);
							
							// Create new text with dark green for the entire armor value (matching attack damage color)
							net.minecraft.text.MutableText newLine = Text.literal(before)
								.append(Text.literal(matchedPart).formatted(Formatting.DARK_GREEN))
								.append(Text.literal(after));
							
							tooltip.set(i, newLine);
						}
						// Otherwise, leave it blue (don't modify)
					} catch (NumberFormatException e) {
						// If we can't parse the number, skip this line
					}
				}
			}
		}
	}
}


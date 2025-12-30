package com.secretasain.legendaries.mixin.client;

import com.secretasain.legendaries.data.LegendaryData;
import com.secretasain.legendaries.data.LegendaryStatBonuses;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Client-side mixin to fix armor tooltip colors.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackClientMixin {
	@Inject(
		method = "getTooltip",
		at = @At("RETURN"),
		cancellable = true
	)
	private void onGetTooltip(PlayerEntity player, TooltipContext context, CallbackInfoReturnable<List<Text>> cir) {
		ItemStack stack = (ItemStack) (Object) this;
		
		if (stack.isEmpty() || !LegendaryUtils.isArmor(stack)) {
			return;
		}

		List<Text> tooltip = cir.getReturnValue();
		if (tooltip == null) {
			return;
		}

		// Fix armor tooltip colors
		for (int i = 0; i < tooltip.size(); i++) {
			Text line = tooltip.get(i);
			String fullText = line.getString();
			String lowerText = fullText.toLowerCase();
			
			// Check if this line contains armor information (but not our legendary modifiers)
			// Exclude our custom tooltip lines: "  Armor: +" (our stat bonuses section)
			// Vanilla tooltips have format "+X Armor" (no colon before Armor)
			// Our custom tooltips have format "  Armor: +X" (has colon and spaces)
			// Also exclude lines that start with "  " (our custom tooltip format)
			// CRITICAL: Exclude any line that has "Armor: +" pattern (our custom format)
			if (lowerText.contains("armor") && !lowerText.contains("armor bonus") && !lowerText.contains("legendary")
				&& !lowerText.contains("stat bonuses") && !fullText.contains("Armor: +") 
				&& !fullText.contains("  Armor:") && !fullText.startsWith("  ")
				&& !fullText.matches(".*Armor:\\s*\\+.*")) {
				// Pattern for "+X Armor" or "+X.X Armor" (not toughness) - supports decimals
				Pattern armorPattern1 = Pattern.compile("(\\+?)(\\d+(?:\\.\\d+)?)\\s+[Aa]rmor(?!\\s+[Tt]oughness)", Pattern.CASE_INSENSITIVE);
				java.util.regex.Matcher matcher1 = armorPattern1.matcher(fullText);
				
				// Pattern for "+X Armor Toughness" or "+X.X Armor Toughness" - supports decimals
				Pattern armorPattern2 = Pattern.compile("(\\+?)(\\d+(?:\\.\\d+)?)\\s+[Aa]rmor\\s+[Tt]oughness", Pattern.CASE_INSENSITIVE);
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
						
						// Get the base armor value of the item first
						Item item = stack.getItem();
						int baseArmor = 0;
						if (item instanceof ArmorItem armorItem) {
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
							// This handles cases where base armor and bonus might be the same value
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
							
							MutableText newLine = Text.literal(before)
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


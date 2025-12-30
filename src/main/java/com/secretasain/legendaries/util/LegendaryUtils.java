package com.secretasain.legendaries.util;

import com.secretasain.legendaries.data.LegendaryData;
import com.secretasain.legendaries.data.LegendaryItemType;
import com.secretasain.legendaries.data.LegendaryNbtKeys;
import net.minecraft.item.*;
import net.minecraft.nbt.NbtCompound;

/**
 * Utility class for working with legendary items.
 */
public class LegendaryUtils {
	/**
	 * Gets the legendary data from an item stack, or null if it doesn't have any.
	 */
	public static LegendaryData getLegendaryData(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return null;
		}

		NbtCompound nbt = stack.getNbt();
		if (nbt == null || !nbt.contains(LegendaryNbtKeys.ROOT)) {
			return null;
		}

		NbtCompound legendaryNbt = nbt.getCompound(LegendaryNbtKeys.ROOT);
		return LegendaryData.fromNbt(legendaryNbt);
	}

	/**
	 * Sets the legendary data on an item stack.
	 */
	public static void setLegendaryData(ItemStack stack, LegendaryData data) {
		if (stack == null || stack.isEmpty() || data == null) {
			return;
		}

		NbtCompound nbt = stack.getOrCreateNbt();
		nbt.put(LegendaryNbtKeys.ROOT, data.toNbt());
	}

	/**
	 * Checks if an item stack has legendary data.
	 */
	public static boolean isLegendaryItem(ItemStack stack) {
		return getLegendaryData(stack) != null;
	}

	/**
	 * Checks if an item stack is a legendary item and is activated.
	 */
	public static boolean isActivatedLegendaryItem(ItemStack stack) {
		LegendaryData data = getLegendaryData(stack);
		return data != null && data.isActivated();
	}

	/**
	 * Determines if an item is a weapon.
	 * Weapons: swords, axes (when used as weapons)
	 */
	public static boolean isWeapon(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}

		Item item = stack.getItem();
		return item instanceof SwordItem || item instanceof AxeItem;
	}

	/**
	 * Determines if an item is armor.
	 */
	public static boolean isArmor(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}

		Item item = stack.getItem();
		return item instanceof ArmorItem;
	}

	/**
	 * Determines if an item is a tool.
	 * Tools: pickaxes, axes, shovels, hoes
	 */
	public static boolean isTool(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}

		Item item = stack.getItem();
		return item instanceof PickaxeItem 
			|| item instanceof AxeItem 
			|| item instanceof ShovelItem 
			|| item instanceof HoeItem;
	}

	/**
	 * Gets the legendary item type for an item stack.
	 * Returns null if the item doesn't match any type.
	 */
	public static LegendaryItemType getItemType(ItemStack stack) {
		if (isWeapon(stack)) {
			return LegendaryItemType.WEAPON;
		} else if (isArmor(stack)) {
			return LegendaryItemType.ARMOR;
		} else if (isTool(stack)) {
			return LegendaryItemType.TOOL;
		}
		return null;
	}

	/**
	 * Checks if an item can become legendary (is a weapon, armor, or tool).
	 */
	public static boolean canBecomeLegendary(ItemStack stack) {
		return getItemType(stack) != null;
	}
}


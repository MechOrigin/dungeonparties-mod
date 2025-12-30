package com.secretasain.legendaries.mixin;

import com.secretasain.legendaries.data.LegendaryData;
import com.secretasain.legendaries.data.LegendaryStatBonuses;
import com.secretasain.legendaries.stats.LegendaryAttributeModifiers;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.google.common.collect.Multimap;

/**
 * Mixin to add attribute modifiers to legendary items.
 * This makes the modifiers part of the item itself, so they're automatically applied.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackAttributeMixin {
	/**
	 * Adds legendary attribute modifiers to the item stack.
	 * This is called when getting attribute modifiers for an item.
	 */
	@Inject(
		method = "getAttributeModifiers",
		at = @At("RETURN"),
		cancellable = true
	)
	private void onGetAttributeModifiers(EquipmentSlot slot, CallbackInfoReturnable<Multimap<EntityAttribute, EntityAttributeModifier>> cir) {
		ItemStack stack = (ItemStack) (Object) this;
		
		if (stack.isEmpty()) {
			return;
		}

		LegendaryData data = LegendaryUtils.getLegendaryData(stack);
		if (data == null || !data.isActivated()) {
			return;
		}

		LegendaryStatBonuses bonuses = data.getStatBonuses();
		if (bonuses == null) {
			return;
		}

		Multimap<EntityAttribute, EntityAttributeModifier> modifiers = cir.getReturnValue();
		
		// Add weapon damage modifier
		if (LegendaryUtils.isWeapon(stack) && bonuses.getDamageBonus() > 0) {
			// Only add to main hand slot
			if (slot == EquipmentSlot.MAINHAND) {
				modifiers.put(
					EntityAttributes.GENERIC_ATTACK_DAMAGE,
					LegendaryAttributeModifiers.createDamageModifier(bonuses.getDamageBonus())
				);
			}
		}

		// Add armor modifier - only when in the correct slot
		if (LegendaryUtils.isArmor(stack) && bonuses.getArmorBonus() > 0) {
			// Check if the slot matches the armor's slot type
			Item item = stack.getItem();
			if (item instanceof net.minecraft.item.ArmorItem armorItem) {
				// Only add modifier when armor is in its correct slot
				if (slot == armorItem.getSlotType()) {
					modifiers.put(
						EntityAttributes.GENERIC_ARMOR,
						LegendaryAttributeModifiers.createArmorModifier(bonuses.getArmorBonus())
					);
				}
			}
		}
	}
}


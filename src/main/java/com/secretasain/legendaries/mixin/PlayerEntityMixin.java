package com.secretasain.legendaries.mixin;

import com.secretasain.legendaries.LegendariesMod;
import com.secretasain.legendaries.data.LegendaryData;
import com.secretasain.legendaries.data.LegendaryStatBonuses;
import com.secretasain.legendaries.stats.LegendaryAttributeModifiers;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to apply attribute modifiers when players equip legendary items.
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
	/**
	 * Applies attribute modifiers when armor is equipped.
	 * This is called when the player's equipment changes.
	 */
	@Inject(
		method = "tick",
		at = @At("HEAD")
	)
	private void onTick(CallbackInfo ci) {
		PlayerEntity player = (PlayerEntity) (Object) this;
		
		// Only process on server side
		if (player.getWorld().isClient) {
			return;
		}

		// Apply armor modifiers
		applyArmorModifiers(player);
		
		// Apply weapon damage modifier (from main hand)
		applyWeaponModifiers(player);
	}

	/**
	 * Applies armor attribute modifiers.
	 */
	private void applyArmorModifiers(PlayerEntity player) {
		EntityAttributeInstance armorInstance = player.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
		if (armorInstance == null) {
			return;
		}

		// Remove existing legendary armor modifier if present (by UUID)
		armorInstance.removeModifier(LegendaryAttributeModifiers.ARMOR_MODIFIER_ID);

		// Calculate total armor bonus from all equipped armor
		float totalArmorBonus = 0.0f;
		for (ItemStack armorStack : player.getInventory().armor) {
			if (armorStack.isEmpty()) {
				continue;
			}

			LegendaryData data = LegendaryUtils.getLegendaryData(armorStack);
			if (data != null && data.isActivated() && LegendaryUtils.isArmor(armorStack)) {
				LegendaryStatBonuses bonuses = data.getStatBonuses();
				if (bonuses != null) {
					totalArmorBonus += bonuses.getArmorBonus();
				}
			}
		}

		// Apply total armor bonus (even if 0, we already removed the old one)
		if (totalArmorBonus > 0) {
			armorInstance.addPersistentModifier(LegendaryAttributeModifiers.createArmorModifier(totalArmorBonus));
			LegendariesMod.LOGGER.debug("Applied armor bonus: +{} to player", totalArmorBonus);
		}
	}

	/**
	 * Applies weapon damage attribute modifiers.
	 */
	private void applyWeaponModifiers(PlayerEntity player) {
		ItemStack mainHand = player.getMainHandStack();
		if (mainHand.isEmpty()) {
			// Remove modifier if no weapon is held
			EntityAttributeInstance attackDamageInstance = player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
			if (attackDamageInstance != null) {
				attackDamageInstance.removeModifier(LegendaryAttributeModifiers.DAMAGE_MODIFIER_ID);
			}
			return;
		}

		LegendaryData data = LegendaryUtils.getLegendaryData(mainHand);
		if (data == null || !data.isActivated() || !LegendaryUtils.isWeapon(mainHand)) {
			// Remove modifier if weapon is not legendary
			EntityAttributeInstance attackDamageInstance = player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
			if (attackDamageInstance != null) {
				attackDamageInstance.removeModifier(LegendaryAttributeModifiers.DAMAGE_MODIFIER_ID);
			}
			return;
		}

		LegendaryStatBonuses bonuses = data.getStatBonuses();
		if (bonuses == null || bonuses.getDamageBonus() <= 0) {
			// Remove modifier if no bonus
			EntityAttributeInstance attackDamageInstance = player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
			if (attackDamageInstance != null) {
				attackDamageInstance.removeModifier(LegendaryAttributeModifiers.DAMAGE_MODIFIER_ID);
			}
			return;
		}

		EntityAttributeInstance attackDamageInstance = player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
		if (attackDamageInstance == null) {
			return;
		}

		// Remove existing legendary damage modifier if present (by UUID)
		attackDamageInstance.removeModifier(LegendaryAttributeModifiers.DAMAGE_MODIFIER_ID);

		// Apply damage bonus
		attackDamageInstance.addPersistentModifier(LegendaryAttributeModifiers.createDamageModifier(bonuses.getDamageBonus()));
		LegendariesMod.LOGGER.debug("Applied damage bonus: +{} to player", bonuses.getDamageBonus());
	}
}


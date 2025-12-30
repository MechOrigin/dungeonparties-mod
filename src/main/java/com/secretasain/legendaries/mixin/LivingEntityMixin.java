package com.secretasain.legendaries.mixin;

import com.secretasain.legendaries.experience.LegendaryExperienceHandler;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to detect when a player attacks an entity with a weapon,
 * and when a player's armor takes damage.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	/**
	 * Injects into the damage method to detect when a player attacks with a weapon,
	 * and when a player's armor takes damage.
	 * This is called when an entity takes damage.
	 */
	@Inject(
		method = "damage",
		at = @At("HEAD")
	)
	private void onDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		LivingEntity target = (LivingEntity) (Object) this;
		
		// Only process on server side
		if (target.getWorld().isClient) {
			return;
		}

		// Handle weapon XP: Check if damage source is from a player
		if (source.getAttacker() instanceof PlayerEntity attacker) {
			// Get the weapon the player is holding
			ItemStack weapon = attacker.getMainHandStack();
			
			// Check if it's an activated legendary weapon
			if (LegendaryUtils.isActivatedLegendaryItem(weapon) && LegendaryUtils.isWeapon(weapon)) {
				// Add experience to the weapon
				LegendaryExperienceHandler.addWeaponXP(weapon, target);
			}
		}

		// Handle armor XP: Check if target is a player (armor takes damage)
		if (target instanceof PlayerEntity player) {
			// Store current armor durability before damage
			for (ItemStack armorStack : player.getInventory().armor) {
				if (armorStack.isEmpty()) {
					continue;
				}

				// Only process activated legendary armor
				if (!LegendaryUtils.isActivatedLegendaryItem(armorStack) || !LegendaryUtils.isArmor(armorStack)) {
					continue;
				}

				// Store current damage value (will be checked after damage is applied)
				// We'll check this in the RETURN injection point
			}
		}
	}

	/**
	 * Injects after damage is applied to check armor durability changes.
	 */
	@Inject(
		method = "damage",
		at = @At("RETURN")
	)
	private void onDamageReturn(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		LivingEntity target = (LivingEntity) (Object) this;
		
		// Only process on server side
		if (target.getWorld().isClient) {
			return;
		}

		// Only process if damage was actually applied
		if (!cir.getReturnValue()) {
			return;
		}

		// Handle armor XP: Check if target is a player (armor took damage)
		if (target instanceof PlayerEntity player) {
			// Check each armor piece for durability loss
			for (ItemStack armorStack : player.getInventory().armor) {
				if (armorStack.isEmpty()) {
					continue;
				}

				// Only process activated legendary armor
				if (!LegendaryUtils.isActivatedLegendaryItem(armorStack) || !LegendaryUtils.isArmor(armorStack)) {
					continue;
				}

				// Calculate damage taken (durability lost)
				// Since we can't track before/after easily, we'll give XP based on damage amount
				// Give 1 XP per point of damage taken (armor absorbs)
				if (amount > 0) {
					// Calculate how much damage the armor absorbed (rough estimate)
					// In Minecraft, armor reduces damage, so we'll give XP based on the original damage
					int damageAmount = (int) Math.ceil(amount);
					if (damageAmount > 0) {
						LegendaryExperienceHandler.addArmorDamageXP(armorStack, damageAmount);
					}
				}
			}
		}
	}
}


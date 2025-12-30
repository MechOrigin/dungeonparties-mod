package com.secretasain.legendaries.mixin;

import com.secretasain.legendaries.data.LegendaryData;
import com.secretasain.legendaries.data.LegendaryStatBonuses;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MiningToolItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to apply mining speed bonuses to legendary tools.
 */
@Mixin(MiningToolItem.class)
public abstract class MiningToolItemMixin {
	/**
	 * Modifies the mining speed multiplier based on legendary stat bonuses.
	 */
	@Inject(
		method = "getMiningSpeedMultiplier",
		at = @At("RETURN"),
		cancellable = true
	)
	private void onGetMiningSpeedMultiplier(ItemStack stack, BlockState state, CallbackInfoReturnable<Float> cir) {
		if (stack == null || stack.isEmpty()) {
			return;
		}

		LegendaryData data = LegendaryUtils.getLegendaryData(stack);
		if (data == null || !data.isActivated()) {
			return;
		}

		LegendaryStatBonuses bonuses = data.getStatBonuses();
		if (bonuses == null || bonuses.getMiningSpeedBonus() <= 0) {
			return;
		}

		// Add mining speed bonus to the base mining speed
		float originalSpeed = cir.getReturnValue();
		float newSpeed = originalSpeed + bonuses.getMiningSpeedBonus();
		cir.setReturnValue(newSpeed);
	}
}


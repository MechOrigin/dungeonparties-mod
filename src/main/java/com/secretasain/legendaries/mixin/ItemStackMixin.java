package com.secretasain.legendaries.mixin;

import com.secretasain.legendaries.data.LegendaryData;
import com.secretasain.legendaries.data.LegendaryStatBonuses;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to modify item durability based on legendary stat bonuses.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
	@Shadow
	public abstract Item getItem();

	/**
	 * Modifies the max damage (durability) of an item based on legendary stat bonuses.
	 */
	@Inject(
		method = "getMaxDamage",
		at = @At("RETURN"),
		cancellable = true
	)
	private void onGetMaxDamage(CallbackInfoReturnable<Integer> cir) {
		ItemStack stack = (ItemStack) (Object) this;
		
		if (stack.isEmpty()) {
			return;
		}

		LegendaryData data = LegendaryUtils.getLegendaryData(stack);
		if (data == null || !data.isActivated()) {
			return;
		}

		LegendaryStatBonuses bonuses = data.getStatBonuses();
		if (bonuses == null || bonuses.getDurabilityBonus() <= 0) {
			return;
		}

		// Increase max damage (durability) by the bonus amount
		int originalMaxDamage = cir.getReturnValue();
		int newMaxDamage = originalMaxDamage + bonuses.getDurabilityBonus();
		cir.setReturnValue(newMaxDamage);
	}
}


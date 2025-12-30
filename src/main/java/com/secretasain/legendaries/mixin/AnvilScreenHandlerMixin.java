package com.secretasain.legendaries.mixin;

import com.secretasain.legendaries.LegendariesMod;
import com.secretasain.legendaries.experience.LegendaryExperienceHandler;
import com.secretasain.legendaries.handler.LegendaryActivationHandler;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to detect when items are renamed at an anvil and activate them as legendary items.
 * Also handles armor repair experience.
 */
@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin {
	@Shadow
	private String newItemName;

	/**
	 * Injects into the updateResult method to detect when an item is renamed.
	 * This is called whenever the anvil output is updated (rename, repair, combine).
	 */
	@Inject(
		method = "updateResult",
		at = @At("TAIL")
	)
	private void onUpdateResult(CallbackInfo ci) {
		AnvilScreenHandler handler = (AnvilScreenHandler) (Object) this;
		
		// Get the input item (first slot)
		ItemStack inputStack = handler.getSlot(0).getStack();
		
		// Check if item can become legendary
		if (!LegendaryUtils.canBecomeLegendary(inputStack)) {
			return;
		}

		// Get the output stack (result slot)
		ItemStack outputStack = handler.getSlot(2).getStack();
		
		if (outputStack.isEmpty()) {
			return;
		}

		// Copy legendary data from input to output (if input has it)
		// This ensures the output stack has the legendary data before we check for repair
		if (LegendaryUtils.isActivatedLegendaryItem(inputStack)) {
			LegendaryUtils.setLegendaryData(outputStack, LegendaryUtils.getLegendaryData(inputStack));
		}

		// Check if item is being renamed (has a new name that's different from original)
		if (newItemName != null && !newItemName.isEmpty() && outputStack.hasCustomName()) {
			// Activate the item using the activation handler
			LegendaryActivationHandler.activateItem(outputStack);
		}

		// Check if armor is being repaired (input is armor, output has more durability)
		if (LegendaryUtils.isArmor(inputStack) && LegendaryUtils.isArmor(outputStack)) {
			int inputDurability = inputStack.getMaxDamage() - inputStack.getDamage();
			int outputDurability = outputStack.getMaxDamage() - outputStack.getDamage();
			int repairAmount = outputDurability - inputDurability;

			LegendariesMod.LOGGER.debug("Anvil repair check - Input durability: {}, Output durability: {}, Repair amount: {}", 
				inputDurability, outputDurability, repairAmount);
			LegendariesMod.LOGGER.debug("Is activated legendary: {}", LegendaryUtils.isActivatedLegendaryItem(outputStack));

			if (repairAmount > 0 && LegendaryUtils.isActivatedLegendaryItem(outputStack)) {
				// Add experience for armor repair
				LegendariesMod.LOGGER.debug("Adding armor XP: {} for repair amount: {}", repairAmount, repairAmount);
				boolean success = LegendaryExperienceHandler.addArmorXP(outputStack, repairAmount);
				LegendariesMod.LOGGER.debug("Armor XP added: {}", success);
			}
		}
	}
}

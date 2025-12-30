package com.secretasain.legendaries.mixin;

import com.secretasain.legendaries.data.LegendaryData;
import com.secretasain.legendaries.data.LegendaryRarity;
import com.secretasain.legendaries.util.LegendaryUtils;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Rarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to make legendary items return their dynamic rarity.
 * This allows other mods (like Legendary Tooltips) to read the rarity.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackRarityMixin {
	@Shadow
	public abstract Item getItem();

	/**
	 * Modifies the rarity returned by ItemStack to use legendary rarity if available.
	 */
	@Inject(
		method = "getRarity",
		at = @At("RETURN"),
		cancellable = true
	)
	private void onGetRarity(CallbackInfoReturnable<Rarity> cir) {
		ItemStack stack = (ItemStack) (Object) this;
		
		if (stack.isEmpty()) {
			return;
		}

		LegendaryData data = LegendaryUtils.getLegendaryData(stack);
		if (data == null || !data.isActivated()) {
			return;
		}

		// Convert legendary rarity to Minecraft rarity
		LegendaryRarity legendaryRarity = data.getRarity();
		Rarity minecraftRarity = convertToMinecraftRarity(legendaryRarity);
		
		// Always override with legendary rarity (legendary items should show their rarity)
		cir.setReturnValue(minecraftRarity);
	}

	/**
	 * Converts LegendaryRarity to Minecraft Rarity enum.
	 */
	private Rarity convertToMinecraftRarity(LegendaryRarity legendaryRarity) {
		return switch (legendaryRarity) {
			case COMMON -> Rarity.COMMON;
			case UNCOMMON -> Rarity.UNCOMMON;
			case RARE -> Rarity.RARE;
			case EPIC -> Rarity.EPIC;
		};
	}
}


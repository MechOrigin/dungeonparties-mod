package com.secretasain.legendaries;

import com.secretasain.legendaries.client.LegendaryTooltipHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

public class LegendariesModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		LegendariesMod.LOGGER.info("Legendaries Mod Client initialized");

		// Register tooltip callback for legendary items
		ItemTooltipCallback.EVENT.register((stack, context, tooltip) -> {
			LegendaryTooltipHandler.addTooltipLines(stack, tooltip, context);
		});

		LegendariesMod.LOGGER.info("Legendaries tooltip system registered!");
	}
}


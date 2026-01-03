package com.secretasain.dungeonparties;

import net.fabricmc.api.ClientModInitializer;

public class DungeonPartiesModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		DungeonPartiesMod.LOGGER.info("Dungeon Parties Mod Client initialized");
	}
}


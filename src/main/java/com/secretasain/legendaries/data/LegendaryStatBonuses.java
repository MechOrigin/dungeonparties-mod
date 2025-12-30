package com.secretasain.legendaries.data;

import net.minecraft.nbt.NbtCompound;

/**
 * Stores the stat bonuses that a legendary item has gained.
 * Different item types use different stats.
 */
public class LegendaryStatBonuses {
	private int damageBonus = 0;
	private float armorBonus = 0.0f; // Changed to float to support 0.5 increments
	private float miningSpeedBonus = 0.0f;
	private int durabilityBonus = 0;
	private int statGainCount = 0; // How many times stats have increased

	public LegendaryStatBonuses() {
	}

	public int getDamageBonus() {
		return damageBonus;
	}

	public void setDamageBonus(int damageBonus) {
		this.damageBonus = damageBonus;
	}

	public float getArmorBonus() {
		return armorBonus;
	}

	public void setArmorBonus(float armorBonus) {
		this.armorBonus = armorBonus;
	}

	public float getMiningSpeedBonus() {
		return miningSpeedBonus;
	}

	public void setMiningSpeedBonus(float miningSpeedBonus) {
		this.miningSpeedBonus = miningSpeedBonus;
	}

	public int getDurabilityBonus() {
		return durabilityBonus;
	}

	public void setDurabilityBonus(int durabilityBonus) {
		this.durabilityBonus = durabilityBonus;
	}

	public int getStatGainCount() {
		return statGainCount;
	}

	public void setStatGainCount(int statGainCount) {
		this.statGainCount = statGainCount;
	}

	/**
	 * Increases damage bonus by 1 and increments stat gain count.
	 */
	public void increaseDamage() {
		this.damageBonus++;
		this.statGainCount++;
	}

	/**
	 * Increases armor bonus by 0.5 and increments stat gain count.
	 */
	public void increaseArmor() {
		this.armorBonus += 0.5f;
		this.statGainCount++;
	}

	/**
	 * Increases mining speed bonus by 1.0 and increments stat gain count.
	 */
	public void increaseMiningSpeed() {
		this.miningSpeedBonus += 1.0f;
		this.statGainCount++;
	}

	/**
	 * Increases durability bonus by 1 and increments stat gain count.
	 */
	public void increaseDurability() {
		this.durabilityBonus++;
		this.statGainCount++;
	}

	/**
	 * Writes this object to NBT.
	 */
	public NbtCompound toNbt() {
		NbtCompound nbt = new NbtCompound();
		nbt.putInt("damage", damageBonus);
		nbt.putFloat("armor", armorBonus); // Changed to float
		nbt.putFloat("miningSpeed", miningSpeedBonus);
		nbt.putInt("durability", durabilityBonus);
		nbt.putInt("statGainCount", statGainCount);
		return nbt;
	}

	/**
	 * Reads this object from NBT.
	 */
	public static LegendaryStatBonuses fromNbt(NbtCompound nbt) {
		LegendaryStatBonuses bonuses = new LegendaryStatBonuses();
		bonuses.damageBonus = nbt.getInt("damage");
		// Support both int (old format) and float (new format) for backwards compatibility
		if (nbt.contains("armor", 99)) { // 99 = NbtType.FLOAT
			bonuses.armorBonus = nbt.getFloat("armor");
		} else {
			bonuses.armorBonus = nbt.getInt("armor"); // Old format
		}
		bonuses.miningSpeedBonus = nbt.getFloat("miningSpeed");
		bonuses.durabilityBonus = nbt.getInt("durability");
		bonuses.statGainCount = nbt.getInt("statGainCount");
		return bonuses;
	}
}


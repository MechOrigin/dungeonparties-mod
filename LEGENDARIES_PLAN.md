# Legendaries Mod - Development Plan

## Overview
Legendaries is a mod that allows weapons, armor, and tools to gain experience through use, leveling up through rarity tiers (Common → Uncommon → Rare → Epic) and gaining stat bonuses.

## Core Concept
- Items must be **named at an anvil** to activate the legendary system
- Items gain **experience** through use (combat, mining, repair)
- Experience leads to **minor levels** (10 per major level) and **major levels** (5 per rarity tier)
- Each level has a chance to increase item stats
- Items progress through **rarity tiers**: Common → Uncommon → Rare → Epic

---

## Phase 1: Core Data Structure & NBT System

### Goal: Store legendary data on items using NBT

**Tasks**:
- [ ] Create `LegendaryData` class to manage item NBT data
  - [ ] Store: experience, current minor level, current major level, rarity tier
  - [ ] Store: stat bonuses (damage/armor/mining speed, durability)
  - [ ] Store: stat gain count (for tooltip display)
  - [ ] Store: whether item is activated (named)
  - [ ] Methods: `fromNbt()`, `toNbt()`, `isActivated()`
- [ ] Create NBT key constants class
  - [ ] Define all NBT keys used for legendary data
- [ ] Create utility methods for reading/writing legendary data from items
  - [ ] `getLegendaryData(ItemStack)` - returns LegendaryData or null
  - [ ] `setLegendaryData(ItemStack, LegendaryData)` - writes data to item
  - [ ] `isLegendaryItem(ItemStack)` - checks if item has legendary data

**Technical Notes**:
- Use NBT compound stored on ItemStack
- NBT structure: `legendaries` compound containing all data
- Need to handle both server and client side (NBT syncs automatically)

---

## Phase 2: Item Activation System

### Goal: Activate items when named at anvil

**Tasks**:
- [x] Create mixin for `AnvilScreenHandler` or use event
  - [x] Detect when item is renamed in anvil
  - [x] Check if item is a weapon, armor, or tool
  - [x] Initialize legendary data if item doesn't have it
  - [x] Set activated flag to true
- [x] Create item type detection utility
  - [x] `isWeapon(ItemStack)` - swords, axes (when used as weapon)
  - [x] `isArmor(ItemStack)` - all armor pieces
  - [x] `isTool(ItemStack)` - pickaxes, axes, shovels, hoes
- [x] Create activation handler
- [ ] Test activation: name item at anvil, verify NBT data is created

**Technical Notes**:
- Use `AnvilScreenHandler` mixin or `ItemStack` modification event
- Need to detect rename operation (not just repair)
- Initialize with: experience=0, minorLevel=0, majorLevel=0, rarity=COMMON

---

## Phase 3: Experience Gain System

### Goal: Items gain experience through use

**Tasks**:
- [ ] **Weapon Experience System**
  - [ ] Create mixin for `LivingEntity.damage()` or use attack event
  - [ ] Detect when player attacks entity with weapon
  - [ ] Calculate experience: 1 XP for hostile mobs, 0.5 XP for passive mobs
  - [ ] Add experience to weapon's legendary data
- [ ] **Armor Experience System**
  - [ ] Create mixin for `AnvilScreenHandler` repair operation
  - [ ] Detect when armor is repaired at anvil
  - [ ] Calculate experience: 1.5x base repair experience
  - [ ] Add experience to armor's legendary data
- [ ] **Tool Experience System**
  - [ ] Create mixin for block breaking or use block break event
  - [ ] Detect when player breaks block with tool
  - [ ] Calculate experience: 1 XP per block broken (or configurable)
  - [ ] Add experience to tool's legendary data
- [ ] Create experience calculation utility
  - [ ] `calculateWeaponXP(EntityType)` - returns XP based on mob type
  - [ ] `calculateArmorXP(int repairAmount)` - returns XP based on repair
  - [ ] `calculateToolXP(BlockState)` - returns XP based on block type

**Technical Notes**:
- Use Fabric API events: `PlayerBlockBreakEvents`, `LivingEntityDamageEvents`
- Or use mixins: `LivingEntity`, `AnvilScreenHandler`, `PlayerEntity`
- Experience should only be added if item is activated (named)

---

## Phase 4: Leveling & Rarity System

### Goal: Experience converts to levels, levels progress rarity

**Tasks**:
- [ ] Create level calculation system
  - [ ] `getXPForNextMinorLevel(int currentMinorLevel)` - returns XP needed
  - [ ] `getXPForNextMajorLevel(int currentMajorLevel)` - returns XP needed
  - [ ] Formula: 10 XP per minor level, 100 XP per major level (10 minor × 10 XP)
- [ ] Create rarity progression system
  - [ ] Define rarity enum: COMMON, UNCOMMON, RARE, EPIC
  - [ ] `getRarityForMajorLevel(int majorLevel)` - returns current rarity
  - [ ] Formula: 
    - Major 0-4: Common
    - Major 5-9: Uncommon
    - Major 10-14: Rare
    - Major 15-19: Epic
- [ ] Create level up handler
  - [ ] `checkLevelUp(LegendaryData)` - checks if enough XP for next level
  - [ ] `processMinorLevelUp(LegendaryData)` - increments minor level
  - [ ] `processMajorLevelUp(LegendaryData)` - increments major level, updates rarity
- [ ] Integrate with experience system
  - [ ] After adding XP, check for level ups
  - [ ] Process level ups in order (minor first, then major if needed)

**Technical Notes**:
- Level progression: 10 minor levels = 1 major level
- 5 major levels per rarity tier
- Total: 20 major levels (4 rarities × 5 major levels each)

---

## Phase 5: Stat Bonus System

### Goal: Items gain stat bonuses when leveling up

**Tasks**:
- [x] Create stat bonus data structure
  - [x] Store: damage bonus, armor bonus, mining speed bonus, durability bonus
  - [x] Store: stat gain count (how many times stats increased)
- [x] Create stat calculation system
  - [x] `getStatBonuses(LegendaryData, ItemType)` - returns stat bonuses
  - [x] Different bonuses for weapons, armor, tools
- [x] **Minor Level Stat Gain** (33% chance)
  - [x] On minor level up: roll 33% chance
  - [x] If successful: increase appropriate stat by 1
  - [x] Increment stat gain count
- [x] **Major Level Stat Gain** (100% chance)
  - [x] On major level up: always increase stats
  - [x] Increase appropriate stat by 1
  - [x] Increment stat gain count
- [ ] Create stat application system
  - [ ] Apply damage bonus to weapons (modify attack damage attribute)
  - [ ] Apply armor bonus to armor (modify armor attribute)
  - [ ] Apply mining speed bonus to tools (modify mining speed attribute)
  - [ ] Apply durability bonus (modify max durability)

**Technical Notes**:
- Use `EntityAttributeModifier` for stat bonuses
- Weapons: damage + durability
- Armor: armor points + durability
- Tools: mining speed + durability
- Stat bonuses are additive (stack with enchantments)

---

## Phase 6: Tooltip Display System

### Goal: Display legendary information on item tooltips

**Tasks**:
- [x] Create tooltip event handler (client-side)
  - [x] Use `ItemTooltipCallback` or mixin `ItemStack.appendTooltip()`
  - [x] Check if item has legendary data
  - [x] Add tooltip lines for legendary info
- [x] Display basic information (always visible)
  - [x] Rarity name with color (Common=gray, Uncommon=green, Rare=blue, Epic=purple)
  - [x] Current level: "Minor Level X / Major Level Y"
  - [x] Experience: "XP: current/max"
  - [x] Stat bonuses: "Damage +X", "Armor +Y", etc.
- [x] Display shift information (when holding Shift)
  - [x] Stat gain count: "Stats increased: X times"
  - [x] Detailed breakdown of bonuses
- [x] Create tooltip formatting utilities
  - [x] Formatting methods integrated into tooltip handler

**Technical Notes**:
- Use Fabric API: `ItemTooltipCallback.EVENT.register()`
- Check `Screen.hasShiftDown()` for shift tooltip
- Use `Text.literal()` with `Style.EMPTY.withColor()` for colored text
- Vanilla rarity colors: Common=gray, Uncommon=green, Rare=blue, Epic=purple

---

## Phase 7: Stat Application & Item Modification

### Goal: Apply stat bonuses to items so they actually work

**Tasks**:
- [ ] Create attribute modifier system
  - [ ] Apply damage modifier to weapons on equip/use
  - [ ] Apply armor modifier to armor on equip
  - [ ] Apply mining speed modifier to tools on use
- [ ] Create durability modification system
  - [ ] Modify item's max durability based on legendary data
  - [ ] Ensure durability scales correctly with stat bonuses
- [ ] Create event handlers for stat application
  - [ ] `EntityEquipEvent` - apply stats when armor/weapon equipped
  - [ ] `ItemStack` modification - apply stats when item is used
- [ ] Test stat bonuses
  - [ ] Verify damage increase works in combat
  - [ ] Verify armor increase works
  - [ ] Verify mining speed increase works
  - [ ] Verify durability increase works

**Technical Notes**:
- Use `EntityAttributeModifier` with `EntityAttributeInstance`
- Apply modifiers when item is equipped or used
- Remove modifiers when item is unequipped (if needed)
- Durability: modify `ItemStack.getMaxDamage()` or use attribute modifier

---

## Phase 8: Testing & Balancing

### Goal: Test all systems and balance experience/leveling

**Tasks**:
- [ ] Test item activation
  - [ ] Verify naming at anvil activates items
  - [ ] Verify non-named items don't gain XP
- [ ] Test experience gain
  - [ ] Verify weapon XP from mob kills
  - [ ] Verify armor XP from repair
  - [ ] Verify tool XP from mining
- [ ] Test leveling system
  - [ ] Verify minor levels progress correctly
  - [ ] Verify major levels progress correctly
  - [ ] Verify rarity progression works
- [ ] Test stat bonuses
  - [ ] Verify 33% chance on minor levels
  - [ ] Verify 100% chance on major levels
  - [ ] Verify stats apply correctly
- [ ] Balance experience rates
  - [ ] Adjust XP values if leveling is too fast/slow
  - [ ] Test progression through all rarity tiers

**Technical Notes**:
- Create test scenarios for each system
- Document expected behavior vs actual behavior
- Adjust formulas as needed

---

## Phase 9: Prefix/Suffix System (Future - Not Yet Implemented)

### Goal: Add prefix/suffix names at major levels 4 and 5

**Tasks**:
- [ ] Create prefix/suffix data structure
  - [ ] Store: prefix name, suffix name
  - [ ] Store: prefix stat type, suffix stat type
- [ ] Create prefix/suffix generation system
  - [ ] Major level 4: 25% chance for suffix
  - [ ] Major level 5: 25% chance for prefix
  - [ ] Generate name based on stat type
- [ ] Create name modification system
  - [ ] Apply prefix/suffix to item display name
  - [ ] Format: "Prefix ItemName of the Suffix"
- [ ] Create prefix/suffix lists
  - [ ] Define prefixes and suffixes for each stat type
  - [ ] Define stat bonuses for each prefix/suffix

**Technical Notes**:
- This phase is NOT implemented yet
- Will be added after core system is complete
- Requires discussion on prefix/suffix names and stat types

---

## Technical Architecture

### Key Classes to Create

1. **LegendaryData** - Core data class for legendary items
   - Fields: experience, minorLevel, majorLevel, rarity, statBonuses, statGainCount, activated
   - Methods: fromNbt(), toNbt(), isActivated()

2. **LegendaryRarity** - Enum for rarity tiers
   - COMMON, UNCOMMON, RARE, EPIC

3. **LegendaryItemType** - Enum for item types
   - WEAPON, ARMOR, TOOL

4. **LegendaryStatBonuses** - Data class for stat bonuses
   - Fields: damage, armor, miningSpeed, durability, statGainCount

5. **LegendaryUtils** - Utility class
   - Methods: getLegendaryData(), setLegendaryData(), isLegendaryItem(), isWeapon(), isArmor(), isTool()

6. **LegendaryExperienceHandler** - Handles experience gain
   - Methods: addWeaponXP(), addArmorXP(), addToolXP()

7. **LegendaryLevelHandler** - Handles leveling
   - Methods: checkLevelUp(), processMinorLevelUp(), processMajorLevelUp()

8. **LegendaryStatHandler** - Handles stat bonuses
   - Methods: applyStatBonuses(), calculateStatBonus()

9. **LegendaryTooltipHandler** - Client-side tooltip display
   - Methods: addTooltipLines(), formatRarity(), formatLevel(), formatStats()

### Mixins Needed

1. **AnvilScreenHandlerMixin** - Detect item naming/repair
2. **LivingEntityMixin** - Detect weapon attacks (or use event)
3. **PlayerEntityMixin** - Detect tool usage (or use event)
4. **ItemStackMixin** - Apply stat modifiers (or use attribute system)

### Events to Use

1. **ItemTooltipCallback** - Display tooltips
2. **PlayerBlockBreakEvents** - Tool experience
3. **LivingEntityDamageEvents** - Weapon experience
4. **EntityEquipEvent** - Apply stat bonuses

---

## Implementation Order

1. **Phase 1**: Core data structure (foundation)
2. **Phase 2**: Item activation (prerequisite for everything)
3. **Phase 3**: Experience gain (core mechanic)
4. **Phase 4**: Leveling system (core mechanic)
5. **Phase 5**: Stat bonuses (core mechanic)
6. **Phase 6**: Tooltip display (user feedback)
7. **Phase 7**: Stat application (make stats work)
8. **Phase 8**: Testing & balancing (polish)
9. **Phase 9**: Prefix/suffix (future feature)

---

## Notes & Considerations

- **NBT Storage**: All legendary data stored in item NBT, syncs automatically
- **Server Authority**: Experience and leveling calculated server-side
- **Client Display**: Tooltips rendered client-side
- **Compatibility**: Should work with enchantments and other mods
- **Performance**: Efficient NBT reading/writing, cache where possible
- **Balance**: XP rates and stat bonuses may need adjustment during testing

---

## Current Status

- ✅ Mod setup complete
- ✅ Planning phase complete
- ✅ Phase 1: Core Data Structure & NBT System - COMPLETE
- ✅ Phase 2: Item Activation System - COMPLETE
- ✅ Phase 3: Experience Gain System - COMPLETE
- ✅ Phase 4: Leveling & Rarity System - COMPLETE (integrated in LegendaryData)
- ✅ Phase 5: Stat Bonus System - COMPLETE
- ✅ Phase 6: Tooltip Display System - COMPLETE
- ✅ Phase 7: Stat Application & Item Modification - COMPLETE
- ⏳ Ready for Phase 8: Testing & Balancing

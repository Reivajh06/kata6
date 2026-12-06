BEGIN TRANSACTION;

CREATE TABLE IF NOT EXISTS game_objects (
    id          INTEGER PRIMARY KEY,
    identifier  TEXT NOT NULL UNIQUE,
    name        TEXT NOT NULL,
    type        TEXT NOT NULL CHECK (type IN (
        'ENEMY', 'WEAPON', 'ARMOR', 'ITEM', 'RESOURCE', 'ENVIRONMENT', 'NPC'
    )),
    texture     TEXT NOT NULL,
    width       REAL NOT NULL CHECK (width > 0),
    height      REAL NOT NULL CHECK (height > 0),
    collidable  INTEGER NOT NULL DEFAULT 0 CHECK (collidable IN (0, 1))
);

CREATE INDEX IF NOT EXISTS idx_game_objects_type ON game_objects(type);

-- ENEMY: 25 definitions
INSERT INTO game_objects
    (identifier, name, type, texture, width, height, collidable)
VALUES
    ('enemy_slime', 'Green Slime', 'ENEMY', 'sprites/enemies/slime.png', 32, 32, 1),
    ('enemy_blue_slime', 'Blue Slime', 'ENEMY', 'sprites/enemies/blue_slime.png', 32, 32, 1),
    ('enemy_fire_slime', 'Fire Slime', 'ENEMY', 'sprites/enemies/fire_slime.png', 32, 32, 1),
    ('enemy_skeleton', 'Skeleton', 'ENEMY', 'sprites/enemies/skeleton.png', 32, 48, 1),
    ('enemy_skeleton_archer', 'Skeleton Archer', 'ENEMY', 'sprites/enemies/skeleton_archer.png', 32, 48, 1),
    ('enemy_zombie', 'Zombie', 'ENEMY', 'sprites/enemies/zombie.png', 32, 48, 1),
    ('enemy_goblin', 'Goblin', 'ENEMY', 'sprites/enemies/goblin.png', 32, 40, 1),
    ('enemy_goblin_shaman', 'Goblin Shaman', 'ENEMY', 'sprites/enemies/goblin_shaman.png', 32, 44, 1),
    ('enemy_orc', 'Orc Warrior', 'ENEMY', 'sprites/enemies/orc.png', 48, 64, 1),
    ('enemy_orc_berserker', 'Orc Berserker', 'ENEMY', 'sprites/enemies/orc_berserker.png', 48, 64, 1),
    ('enemy_wolf', 'Forest Wolf', 'ENEMY', 'sprites/enemies/wolf.png', 48, 32, 1),
    ('enemy_dire_wolf', 'Dire Wolf', 'ENEMY', 'sprites/enemies/dire_wolf.png', 64, 48, 1),
    ('enemy_bat', 'Cave Bat', 'ENEMY', 'sprites/enemies/bat.png', 32, 24, 1),
    ('enemy_spider', 'Cave Spider', 'ENEMY', 'sprites/enemies/spider.png', 40, 32, 1),
    ('enemy_giant_spider', 'Giant Spider', 'ENEMY', 'sprites/enemies/giant_spider.png', 80, 64, 1),
    ('enemy_ghost', 'Restless Ghost', 'ENEMY', 'sprites/enemies/ghost.png', 32, 48, 1),
    ('enemy_wraith', 'Wraith', 'ENEMY', 'sprites/enemies/wraith.png', 40, 56, 1),
    ('enemy_golem', 'Stone Golem', 'ENEMY', 'sprites/enemies/golem.png', 64, 80, 1),
    ('enemy_mimic', 'Mimic', 'ENEMY', 'sprites/enemies/mimic.png', 48, 32, 1),
    ('enemy_dragon', 'Ancient Dragon', 'ENEMY', 'sprites/enemies/dragon.png', 160, 128, 1),
    ('enemy_lich', 'Frost Lich', 'ENEMY', 'sprites/enemies/lich.png', 64, 80, 1),
    ('enemy_troll', 'Mountain Troll', 'ENEMY', 'sprites/enemies/troll.png', 72, 88, 1),
    ('enemy_harpy', 'Harpy', 'ENEMY', 'sprites/enemies/harpy.png', 48, 48, 1),
    ('enemy_bandit', 'Bandit', 'ENEMY', 'sprites/enemies/bandit.png', 32, 48, 1),
    ('enemy_bandit_captain', 'Bandit Captain', 'ENEMY', 'sprites/enemies/bandit_captain.png', 48, 56, 1)
ON CONFLICT(identifier) DO NOTHING;

-- WEAPON: 18 definitions
INSERT INTO game_objects
    (identifier, name, type, texture, width, height, collidable)
VALUES
    ('weapon_wooden_sword', 'Wooden Sword', 'WEAPON', 'sprites/weapons/wooden_sword.png', 16, 32, 0),
    ('weapon_iron_sword', 'Iron Sword', 'WEAPON', 'sprites/weapons/iron_sword.png', 16, 32, 0),
    ('weapon_steel_sword', 'Steel Sword', 'WEAPON', 'sprites/weapons/steel_sword.png', 16, 32, 0),
    ('weapon_mithril_sword', 'Mithril Sword', 'WEAPON', 'sprites/weapons/mithril_sword.png', 16, 32, 0),
    ('weapon_dagger', 'Iron Dagger', 'WEAPON', 'sprites/weapons/dagger.png', 16, 32, 0),
    ('weapon_assassin_dagger', 'Assassin Dagger', 'WEAPON', 'sprites/weapons/assassin_dagger.png', 16, 32, 0),
    ('weapon_battle_axe', 'Battle Axe', 'WEAPON', 'sprites/weapons/battle_axe.png', 16, 32, 0),
    ('weapon_war_hammer', 'War Hammer', 'WEAPON', 'sprites/weapons/war_hammer.png', 16, 32, 0),
    ('weapon_spear', 'Iron Spear', 'WEAPON', 'sprites/weapons/spear.png', 16, 32, 0),
    ('weapon_halberd', 'Steel Halberd', 'WEAPON', 'sprites/weapons/halberd.png', 16, 32, 0),
    ('weapon_short_bow', 'Short Bow', 'WEAPON', 'sprites/weapons/short_bow.png', 16, 32, 0),
    ('weapon_long_bow', 'Longbow', 'WEAPON', 'sprites/weapons/long_bow.png', 16, 32, 0),
    ('weapon_crossbow', 'Crossbow', 'WEAPON', 'sprites/weapons/crossbow.png', 16, 32, 0),
    ('weapon_fire_staff', 'Fire Staff', 'WEAPON', 'sprites/weapons/fire_staff.png', 16, 32, 0),
    ('weapon_ice_staff', 'Ice Staff', 'WEAPON', 'sprites/weapons/ice_staff.png', 16, 32, 0),
    ('weapon_lightning_wand', 'Lightning Wand', 'WEAPON', 'sprites/weapons/lightning_wand.png', 16, 32, 0),
    ('weapon_greatsword', 'Steel Greatsword', 'WEAPON', 'sprites/weapons/greatsword.png', 16, 32, 0),
    ('weapon_dragon_blade', 'Dragon Blade', 'WEAPON', 'sprites/weapons/dragon_blade.png', 16, 32, 0)
ON CONFLICT(identifier) DO NOTHING;

-- ARMOR: 16 definitions
INSERT INTO game_objects
    (identifier, name, type, texture, width, height, collidable)
VALUES
    ('armor_leather_helmet', 'Leather Helmet', 'ARMOR', 'sprites/armor/leather_helmet.png', 24, 32, 0),
    ('armor_leather_chestplate', 'Leather Chestplate', 'ARMOR', 'sprites/armor/leather_chestplate.png', 24, 32, 0),
    ('armor_leather_boots', 'Leather Boots', 'ARMOR', 'sprites/armor/leather_boots.png', 24, 32, 0),
    ('armor_leather_leggings', 'Leather Leggings', 'ARMOR', 'sprites/armor/leather_leggings.png', 24, 32, 0),
    ('armor_iron_helmet', 'Iron Helmet', 'ARMOR', 'sprites/armor/iron_helmet.png', 24, 32, 0),
    ('armor_iron_chestplate', 'Iron Chestplate', 'ARMOR', 'sprites/armor/iron_chestplate.png', 24, 32, 0),
    ('armor_iron_boots', 'Iron Boots', 'ARMOR', 'sprites/armor/iron_boots.png', 24, 32, 0),
    ('armor_iron_leggings', 'Iron Leggings', 'ARMOR', 'sprites/armor/iron_leggings.png', 24, 32, 0),
    ('armor_steel_helmet', 'Steel Helmet', 'ARMOR', 'sprites/armor/steel_helmet.png', 24, 32, 0),
    ('armor_steel_chestplate', 'Steel Chestplate', 'ARMOR', 'sprites/armor/steel_chestplate.png', 24, 32, 0),
    ('armor_steel_boots', 'Steel Boots', 'ARMOR', 'sprites/armor/steel_boots.png', 24, 32, 0),
    ('armor_steel_leggings', 'Steel Leggings', 'ARMOR', 'sprites/armor/steel_leggings.png', 24, 32, 0),
    ('armor_wooden_shield', 'Wooden Shield', 'ARMOR', 'sprites/armor/wooden_shield.png', 24, 32, 0),
    ('armor_iron_shield', 'Iron Shield', 'ARMOR', 'sprites/armor/iron_shield.png', 24, 32, 0),
    ('armor_tower_shield', 'Tower Shield', 'ARMOR', 'sprites/armor/tower_shield.png', 24, 32, 0),
    ('armor_mage_robe', 'Mage Robe', 'ARMOR', 'sprites/armor/mage_robe.png', 24, 32, 0)
ON CONFLICT(identifier) DO NOTHING;

-- ITEM: 22 definitions
INSERT INTO game_objects
    (identifier, name, type, texture, width, height, collidable)
VALUES
    ('item_potion', 'Health Potion', 'ITEM', 'sprites/items/potion.png', 16, 16, 0),
    ('item_greater_health_potion', 'Greater Health Potion', 'ITEM', 'sprites/items/greater_health_potion.png', 16, 16, 0),
    ('item_superior_health_potion', 'Superior Health Potion', 'ITEM', 'sprites/items/superior_health_potion.png', 16, 16, 0),
    ('item_mana_potion', 'Mana Potion', 'ITEM', 'sprites/items/mana_potion.png', 16, 16, 0),
    ('item_greater_mana_potion', 'Greater Mana Potion', 'ITEM', 'sprites/items/greater_mana_potion.png', 16, 16, 0),
    ('item_elixir', 'Restoration Elixir', 'ITEM', 'sprites/items/elixir.png', 16, 16, 0),
    ('item_bread', 'Bread', 'ITEM', 'sprites/items/bread.png', 16, 16, 0),
    ('item_apple', 'Apple', 'ITEM', 'sprites/items/apple.png', 16, 16, 0),
    ('item_cooked_meat', 'Cooked Meat', 'ITEM', 'sprites/items/cooked_meat.png', 16, 16, 0),
    ('item_cheese', 'Cheese', 'ITEM', 'sprites/items/cheese.png', 16, 16, 0),
    ('item_berry', 'Wild Berry', 'ITEM', 'sprites/items/berry.png', 16, 16, 0),
    ('item_mushroom', 'Edible Mushroom', 'ITEM', 'sprites/items/mushroom.png', 16, 16, 0),
    ('item_speed_potion', 'Speed Potion', 'ITEM', 'sprites/items/speed_potion.png', 16, 16, 0),
    ('item_strength_potion', 'Strength Potion', 'ITEM', 'sprites/items/strength_potion.png', 16, 16, 0),
    ('item_defense_potion', 'Defense Potion', 'ITEM', 'sprites/items/defense_potion.png', 16, 16, 0),
    ('item_antidote', 'Antidote', 'ITEM', 'sprites/items/antidote.png', 16, 16, 0),
    ('item_fire_resistance_potion', 'Fire Resistance Potion', 'ITEM', 'sprites/items/fire_resistance_potion.png', 16, 16, 0),
    ('item_invisibility_potion', 'Invisibility Potion', 'ITEM', 'sprites/items/invisibility_potion.png', 16, 16, 0),
    ('item_iron_key', 'Iron Key', 'ITEM', 'sprites/items/iron_key.png', 16, 16, 0),
    ('item_dungeon_key', 'Dungeon Key', 'ITEM', 'sprites/items/dungeon_key.png', 16, 16, 0),
    ('item_quest_letter', 'Sealed Letter', 'ITEM', 'sprites/items/quest_letter.png', 16, 16, 0),
    ('item_ancient_relic', 'Ancient Relic', 'ITEM', 'sprites/items/ancient_relic.png', 16, 16, 0)
ON CONFLICT(identifier) DO NOTHING;

-- RESOURCE: 24 definitions
INSERT INTO game_objects
    (identifier, name, type, texture, width, height, collidable)
VALUES
    ('resource_wood', 'Wood Log', 'RESOURCE', 'sprites/resources/wood.png', 16, 16, 0),
    ('resource_stone', 'Stone', 'RESOURCE', 'sprites/resources/stone.png', 16, 16, 0),
    ('resource_coal', 'Coal', 'RESOURCE', 'sprites/resources/coal.png', 16, 16, 0),
    ('resource_copper_ore', 'Copper Ore', 'RESOURCE', 'sprites/resources/copper_ore.png', 16, 16, 0),
    ('resource_iron_ore', 'Iron Ore', 'RESOURCE', 'sprites/resources/iron_ore.png', 16, 16, 0),
    ('resource_gold_ore', 'Gold Ore', 'RESOURCE', 'sprites/resources/gold_ore.png', 16, 16, 0),
    ('resource_mithril_ore', 'Mithril Ore', 'RESOURCE', 'sprites/resources/mithril_ore.png', 16, 16, 0),
    ('resource_copper_ingot', 'Copper Ingot', 'RESOURCE', 'sprites/resources/copper_ingot.png', 16, 16, 0),
    ('resource_iron_ingot', 'Iron Ingot', 'RESOURCE', 'sprites/resources/iron_ingot.png', 16, 16, 0),
    ('resource_steel_ingot', 'Steel Ingot', 'RESOURCE', 'sprites/resources/steel_ingot.png', 16, 16, 0),
    ('resource_gold_ingot', 'Gold Ingot', 'RESOURCE', 'sprites/resources/gold_ingot.png', 16, 16, 0),
    ('resource_mithril_ingot', 'Mithril Ingot', 'RESOURCE', 'sprites/resources/mithril_ingot.png', 16, 16, 0),
    ('resource_leather', 'Leather', 'RESOURCE', 'sprites/resources/leather.png', 16, 16, 0),
    ('resource_cloth', 'Cloth', 'RESOURCE', 'sprites/resources/cloth.png', 16, 16, 0),
    ('resource_bone', 'Bone', 'RESOURCE', 'sprites/resources/bone.png', 16, 16, 0),
    ('resource_slime_gel', 'Slime Gel', 'RESOURCE', 'sprites/resources/slime_gel.png', 16, 16, 0),
    ('resource_spider_silk', 'Spider Silk', 'RESOURCE', 'sprites/resources/spider_silk.png', 16, 16, 0),
    ('resource_dragon_scale', 'Dragon Scale', 'RESOURCE', 'sprites/resources/dragon_scale.png', 16, 16, 0),
    ('resource_ruby', 'Ruby', 'RESOURCE', 'sprites/resources/ruby.png', 16, 16, 0),
    ('resource_sapphire', 'Sapphire', 'RESOURCE', 'sprites/resources/sapphire.png', 16, 16, 0),
    ('resource_emerald', 'Emerald', 'RESOURCE', 'sprites/resources/emerald.png', 16, 16, 0),
    ('resource_diamond', 'Diamond', 'RESOURCE', 'sprites/resources/diamond.png', 16, 16, 0),
    ('resource_herb', 'Medicinal Herb', 'RESOURCE', 'sprites/resources/herb.png', 16, 16, 0),
    ('resource_mana_crystal', 'Mana Crystal', 'RESOURCE', 'sprites/resources/mana_crystal.png', 16, 16, 0)
ON CONFLICT(identifier) DO NOTHING;

-- ENVIRONMENT: 24 definitions
INSERT INTO game_objects
    (identifier, name, type, texture, width, height, collidable)
VALUES
    ('environment_tree', 'Oak Tree', 'ENVIRONMENT', 'sprites/environment/tree.png', 64, 96, 1),
    ('environment_pine_tree', 'Pine Tree', 'ENVIRONMENT', 'sprites/environment/pine_tree.png', 64, 112, 1),
    ('environment_boulder', 'Stone Boulder', 'ENVIRONMENT', 'sprites/environment/boulder.png', 48, 40, 1),
    ('environment_coal_deposit', 'Coal Deposit', 'ENVIRONMENT', 'sprites/environment/coal_deposit.png', 48, 40, 1),
    ('environment_copper_deposit', 'Copper Deposit', 'ENVIRONMENT', 'sprites/environment/copper_deposit.png', 48, 40, 1),
    ('environment_iron_deposit', 'Iron Deposit', 'ENVIRONMENT', 'sprites/environment/iron_deposit.png', 48, 40, 1),
    ('environment_gold_deposit', 'Gold Deposit', 'ENVIRONMENT', 'sprites/environment/gold_deposit.png', 48, 40, 1),
    ('environment_mithril_deposit', 'Mithril Deposit', 'ENVIRONMENT', 'sprites/environment/mithril_deposit.png', 48, 40, 1),
    ('environment_herb_patch', 'Herb Patch', 'ENVIRONMENT', 'sprites/environment/herb_patch.png', 24, 16, 1),
    ('environment_berry_bush', 'Berry Bush', 'ENVIRONMENT', 'sprites/environment/berry_bush.png', 32, 32, 1),
    ('environment_wooden_chest', 'Wooden Chest', 'ENVIRONMENT', 'sprites/environment/wooden_chest.png', 32, 32, 1),
    ('environment_golden_chest', 'Golden Chest', 'ENVIRONMENT', 'sprites/environment/golden_chest.png', 32, 32, 1),
    ('environment_wooden_door', 'Wooden Door', 'ENVIRONMENT', 'sprites/environment/wooden_door.png', 32, 64, 1),
    ('environment_iron_gate', 'Iron Gate', 'ENVIRONMENT', 'sprites/environment/iron_gate.png', 64, 64, 1),
    ('environment_campfire', 'Campfire', 'ENVIRONMENT', 'sprites/environment/campfire.png', 32, 32, 0),
    ('environment_torch', 'Wall Torch', 'ENVIRONMENT', 'sprites/environment/torch.png', 16, 32, 0),
    ('environment_forge', 'Blacksmith Forge', 'ENVIRONMENT', 'sprites/environment/forge.png', 64, 48, 1),
    ('environment_alchemy_table', 'Alchemy Table', 'ENVIRONMENT', 'sprites/environment/alchemy_table.png', 48, 32, 1),
    ('environment_signpost', 'Signpost', 'ENVIRONMENT', 'sprites/environment/signpost.png', 24, 48, 0),
    ('environment_water_well', 'Water Well', 'ENVIRONMENT', 'sprites/environment/water_well.png', 48, 48, 1),
    ('environment_teleport_crystal', 'Teleport Crystal', 'ENVIRONMENT', 'sprites/environment/teleport_crystal.png', 32, 64, 0),
    ('environment_spike_trap', 'Spike Trap', 'ENVIRONMENT', 'sprites/environment/spike_trap.png', 32, 32, 1),
    ('environment_wooden_crate', 'Wooden Crate', 'ENVIRONMENT', 'sprites/environment/wooden_crate.png', 32, 32, 1),
    ('environment_stone_wall', 'Stone Wall', 'ENVIRONMENT', 'sprites/environment/stone_wall.png', 32, 64, 1)
ON CONFLICT(identifier) DO NOTHING;

-- NPC: 10 definitions
INSERT INTO game_objects
    (identifier, name, type, texture, width, height, collidable)
VALUES
    ('npc_merchant', 'General Merchant', 'NPC', 'sprites/npcs/merchant.png', 32, 48, 1),
    ('npc_blacksmith', 'Blacksmith', 'NPC', 'sprites/npcs/blacksmith.png', 32, 48, 1),
    ('npc_alchemist', 'Alchemist', 'NPC', 'sprites/npcs/alchemist.png', 32, 48, 1),
    ('npc_innkeeper', 'Innkeeper', 'NPC', 'sprites/npcs/innkeeper.png', 32, 48, 1),
    ('npc_guard', 'Town Guard', 'NPC', 'sprites/npcs/guard.png', 32, 48, 1),
    ('npc_farmer', 'Farmer', 'NPC', 'sprites/npcs/farmer.png', 32, 48, 1),
    ('npc_fisherman', 'Fisherman', 'NPC', 'sprites/npcs/fisherman.png', 32, 48, 1),
    ('npc_quest_giver', 'Village Elder', 'NPC', 'sprites/npcs/quest_giver.png', 32, 48, 1),
    ('npc_trainer', 'Combat Trainer', 'NPC', 'sprites/npcs/trainer.png', 32, 48, 1),
    ('npc_healer', 'Temple Healer', 'NPC', 'sprites/npcs/healer.png', 32, 48, 1)
ON CONFLICT(identifier) DO NOTHING;

COMMIT;
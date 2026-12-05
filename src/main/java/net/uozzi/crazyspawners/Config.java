package net.uozzi.crazyspawners;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue SPAWNER_IGNORE_LIGHT = BUILDER
            .comment("==================== GENERAL ====================\n",
                    "Monsters from spawners spawn at any light level, even in daylight (water mobs excluded)")
            .define("spawnerIgnoreLight", true);

    public static final ModConfigSpec.BooleanValue SPAWNER_MOBS_IGNORE_SUN = BUILDER
            .comment("Mobs from spawners do not burn in daylight (they still catch fire from lava, fire, etc.)")
            .define("spawnerMobsIgnoreSun", true);

    public static final ModConfigSpec.BooleanValue SPAWNER_EXPLOSION_IMMUNE = BUILDER
            .comment("Spawners are not destroyed by explosions (TNT, creepers, beds, ...)")
            .define("spawnerExplosionImmune", true);

    public static final ModConfigSpec.IntValue SPAWNER_LOOT_LIMIT = BUILDER
            .comment("How many mobs each spawner can spawn with normal drops; after that its mobs drop nothing, not even XP (0 = no limit)")
            .defineInRange("spawnerLootLimit", 18, 0, 1000000);

    public static final ModConfigSpec.BooleanValue EMPTY_SPAWNER_FILL_ENABLED = BUILDER
            .comment("When a player starts mining a spawner with no mob inside (bugged structures), it gets a random mob",
                    "from the entity type tag crazyspawners:empty_spawner_mobs (change it with a datapack)")
            .define("emptySpawnerFillEnabled", true);

    public static final ModConfigSpec.ConfigValue<String> BREAK_EFFECT = BUILDER
            .comment("\n==================== MINING A SPAWNER ====================",
                    "",
                    "Effect given to a player while they mine a spawner (e.g. minecraft:weakness, minecraft:mining_fatigue)")
            .define("breakEffect", "minecraft:weakness", o -> o instanceof String s && ResourceLocation.tryParse(s) != null);

    public static final ModConfigSpec.IntValue BREAK_EFFECT_SECONDS = BUILDER
            .comment("How long the effect lasts, in seconds")
            .defineInRange("breakEffectSeconds", 3, 1, 3600);

    public static final ModConfigSpec.IntValue BREAK_EFFECT_LEVEL = BUILDER
            .comment("Effect level (1 = I, 2 = II, ...)")
            .defineInRange("breakEffectLevel", 1, 1, 255);

    public static final ModConfigSpec.BooleanValue SPAWNER_FIXED_BREAK_TIME_ENABLED = BUILDER
            .comment("\nFixed break time: a spawner always takes spawnerFixedBreakTimeSeconds to mine, whatever the tool, Efficiency or Haste.",
                    "When false, mining works like vanilla (tool and Efficiency matter), slowed down by spawnerBreakTimeMultiplier")
            .define("spawnerFixedBreakTimeEnabled", true);

    public static final ModConfigSpec.DoubleValue SPAWNER_FIXED_BREAK_TIME_SECONDS = BUILDER
            .comment("Seconds needed to mine a spawner when spawnerFixedBreakTimeEnabled is true")
            .defineInRange("spawnerFixedBreakTimeSeconds", 14.0, 0.05, 600.0);

    public static final ModConfigSpec.BooleanValue SPAWNER_FIXED_BREAK_TIME_REQUIRES_TOOL = BUILDER
            .comment("With the fixed break time, the right tool (a pickaxe for vanilla spawners) is needed for the normal time.",
                    "With any other item or bare hands it takes spawnerWrongToolBreakTimeSeconds instead. When false, any item uses the fixed time")
            .define("spawnerFixedBreakTimeRequiresTool", true);

    public static final ModConfigSpec.DoubleValue SPAWNER_WRONG_TOOL_BREAK_TIME_SECONDS = BUILDER
            .comment("Seconds needed to mine a spawner without the right tool, when spawnerFixedBreakTimeRequiresTool is true")
            .defineInRange("spawnerWrongToolBreakTimeSeconds", 300.0, 0.05, 36000.0);

    public static final ModConfigSpec.DoubleValue SPAWNER_BREAK_TIME_MULTIPLIER = BUILDER
            .comment("Only used when spawnerFixedBreakTimeEnabled is false: how many times longer a spawner takes to mine than in vanilla (1.0 = vanilla, 4.0 = four times slower)")
            .defineInRange("spawnerBreakTimeMultiplier", 5, 0.1, 100.0);

    public static final ModConfigSpec.BooleanValue SPAWNER_KEEP_BREAK_PROGRESS = BUILDER
            .comment("Mining progress on a spawner (and its crack) is kept when you stop mining, and you continue from there")
            .define("spawnerKeepBreakProgress", true);

    public static final ModConfigSpec.ConfigValue<String> MINING_SOUND = BUILDER
            .comment("\nSound played while a player mines a spawner (empty = no sound). Its pitch rises as the spawner gets closer to breaking")
            .define("miningSound", "minecraft:block.anvil.use");

    public static final ModConfigSpec.IntValue MINING_SOUND_INTERVAL_TICKS = BUILDER
            .comment("Ticks between two mining sounds")
            .defineInRange("miningSoundIntervalTicks", 8, 1, 200);

    public static final ModConfigSpec.DoubleValue MINING_SOUND_VOLUME = BUILDER
            .defineInRange("miningSoundVolume", 0.6, 0.0, 4.0);

    public static final ModConfigSpec.DoubleValue MINING_SOUND_MIN_PITCH = BUILDER
            .comment("Pitch at the start of mining (0.5 = lowest Minecraft can play)")
            .defineInRange("miningSoundMinPitch", 0.6, 0.5, 2.0);

    public static final ModConfigSpec.DoubleValue MINING_SOUND_MAX_PITCH = BUILDER
            .comment("Pitch right before the spawner breaks (2.0 = highest Minecraft can play)")
            .defineInRange("miningSoundMaxPitch", 2.0, 0.5, 2.0);

    public static final ModConfigSpec.ConfigValue<String> BREAK_SOUND = BUILDER
            .comment("\nSound played when a spawner breaks (empty = no sound)")
            .define("breakSound", "minecraft:entity.generic.explode");

    public static final ModConfigSpec.DoubleValue BREAK_SOUND_VOLUME = BUILDER
            .defineInRange("breakSoundVolume", 1.0, 0.0, 4.0);

    public static final ModConfigSpec.DoubleValue BREAK_SOUND_PITCH = BUILDER
            .defineInRange("breakSoundPitch", 1.0, 0.5, 2.0);

    public static final ModConfigSpec.IntValue BREAK_SOUL_PARTICLES = BUILDER
            .comment("Soul particles that burst out when a spawner breaks (0 = none)")
            .defineInRange("breakSoulParticles", 80, 0, 1000);

    public static final ModConfigSpec.BooleanValue SPAWN_WARNING_ENABLED = BUILDER
            .comment("\n==================== SPAWNER MOVES ====================",
                    "",
                    "---------- Move 1: Spawn Warning ----------",
                    "Before every spawn (normal cycle and hit spawn) the spawner plays a charge-up sound.",
                    "Normal cycles keep their vanilla timing, the hit spawn waits spawnWarningDelayTicks after the sound")
            .define("spawnWarningEnabled", true);

    public static final ModConfigSpec.ConfigValue<String> SPAWN_WARNING_SOUND = BUILDER
            .define("spawnWarningSound", "minecraft:entity.warden.sonic_charge");

    public static final ModConfigSpec.DoubleValue SPAWN_WARNING_VOLUME = BUILDER
            .defineInRange("spawnWarningVolume", 1.0, 0.0, 4.0);

    public static final ModConfigSpec.IntValue SPAWN_WARNING_DELAY_TICKS = BUILDER
            .comment("Ticks between the warning sound and the spawn (34 = length of the warden charge sound)")
            .defineInRange("spawnWarningDelayTicks", 34, 1, 200);

    public static final ModConfigSpec.BooleanValue HIT_SPAWN_ENABLED = BUILDER
            .comment("\n---------- Move 2: Hit Spawn ----------",
                    "Every time a player starts mining a spawner, it runs a spawn cycle right away")
            .define("hitSpawnEnabled", true);

    public static final ModConfigSpec.IntValue HIT_SPAWN_COOLDOWN_TICKS = BUILDER
            .comment("After a spawner uses its hit spawn, ticks before it can use it again (20 ticks = 1 second, 0 = no cooldown)")
            .defineInRange("hitSpawnCooldownTicks", 250, 0, 72000);

    public static final ModConfigSpec.BooleanValue AMBUSH_ENABLED = BUILDER
            .comment("\n---------- Move 3: Ambush ----------",
                    "The first time a player starts mining a spawner, it roars and fires a burst of its mobs around them")
            .define("ambushEnabled", true);

    public static final ModConfigSpec.DoubleValue AMBUSH_CHANCE = BUILDER
            .comment("Chance that a spawner ambushes, rolled once per spawner on the first hit (0.0 = never, 1.0 = always)")
            .defineInRange("ambushChance", 0.5, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue AMBUSH_MIN_DISTANCE = BUILDER
            .comment("Minimum distance in blocks between the player and ambush mobs; falls back to the normal spot when no room is found")
            .defineInRange("ambushMinDistance", 3.0, 0.0, 16.0);

    public static final ModConfigSpec.IntValue AMBUSH_DELAY_TICKS = BUILDER
            .comment("Ticks between the roar and the first mob (20 ticks = 1 second)")
            .defineInRange("ambushDelayTicks", 30, 1, 1200);

    public static final ModConfigSpec.IntValue AMBUSH_MOB_COUNT = BUILDER
            .comment("How many mobs the ambush spawns")
            .defineInRange("ambushMobCount", 5, 1, 64);

    public static final ModConfigSpec.IntValue AMBUSH_INTERVAL_TICKS = BUILDER
            .comment("Ticks between one mob and the next during the ambush")
            .defineInRange("ambushIntervalTicks", 7, 1, 1200);

    public static final ModConfigSpec.BooleanValue AMBUSH_MOBS_DROP_LOOT = BUILDER
            .comment("Whether mobs spawned by the ambush drop items and XP when they die; if false they drop nothing, not even XP")
            .define("ambushMobsDropLoot", false);

    public static final ModConfigSpec.BooleanValue REVENGE_ENABLED = BUILDER
            .comment("\n---------- Move 4: Spawner Revenge ----------",
                    "When a player breaks a spawner, its soul may stay in place, wail, and keep spawning the spawner's mobs around itself (same spawning as the ambush) until it vanishes.",
                    "Souls pause while their chunk is unloaded and are lost on a server restart")
            .define("revengeEnabled", true);

    public static final ModConfigSpec.DoubleValue REVENGE_CHANCE = BUILDER
            .comment("Chance that a broken spawner leaves its soul behind (0.0 = never, 1.0 = always)")
            .defineInRange("revengeChance", 0.5, 0.0, 1.0);

    public static final ModConfigSpec.IntValue REVENGE_SPAWN_COUNT = BUILDER
            .comment("How many spawns the soul makes before it vanishes")
            .defineInRange("revengeSpawnCount", 5, 1, 256);

    public static final ModConfigSpec.IntValue REVENGE_DELAY_TICKS = BUILDER
            .comment("Ticks between the wail and the first spawn (20 ticks = 1 second)")
            .defineInRange("revengeDelayTicks", 40, 1, 1200);

    public static final ModConfigSpec.IntValue REVENGE_INTERVAL_TICKS = BUILDER
            .comment("Ticks between one spawn and the next")
            .defineInRange("revengeIntervalTicks", 40, 1, 1200);

    public static final ModConfigSpec.DoubleValue REVENGE_MIN_DISTANCE = BUILDER
            .comment("Minimum distance in blocks between the soul and its mobs; falls back to the normal spot when no room is found")
            .defineInRange("revengeMinDistance", 1.0, 0.0, 16.0);

    public static final ModConfigSpec.DoubleValue REVENGE_PLAYER_RANGE = BUILDER
            .comment("The soul only spawns while a player is within this many blocks (it waits otherwise)")
            .defineInRange("revengePlayerRange", 16.0, 1.0, 128.0);

    public static final ModConfigSpec.BooleanValue REVENGE_IGNORES_MAX_NEARBY = BUILDER
            .comment("The soul ignores maxNearbyEntities (if false, a spawn is skipped while that many mobs of its type are around the soul)")
            .define("revengeIgnoresMaxNearbyEntities", true);

    public static final ModConfigSpec.ConfigValue<String> REVENGE_SOUND = BUILDER
            .comment("Wail played when the soul appears (empty = no sound)")
            .define("revengeSound", "minecraft:entity.ghast.scream");

    public static final ModConfigSpec.DoubleValue REVENGE_SOUND_VOLUME = BUILDER
            .defineInRange("revengeSoundVolume", 2.0, 0.0, 4.0);

    public static final ModConfigSpec.DoubleValue REVENGE_SOUND_PITCH = BUILDER
            .comment("0.5 = low, mournful")
            .defineInRange("revengeSoundPitch", 0.6, 0.5, 2.0);

    public static final ModConfigSpec.IntValue REVENGE_PARTICLES = BUILDER
            .comment("Soul particles shown every few ticks while the soul is active (0 = none)")
            .defineInRange("revengeParticles", 3, 0, 100);

    public static final ModConfigSpec.DoubleValue ENHANCED_AI_MINER_CHANCE = BUILDER
            .comment("\n==================== COMPAT ====================",
                    "",
                    "---------- EnhancedAI ----------",
                    "Chance that a spawner mob becomes a Miner (1.0 = always). -1 = let EnhancedAI decide. Only mobs in enhancedai:mobs/can_mine")
            .defineInRange("enhancedAiMinerChance", 0.3, -1.0, 1.0);

    public static final ModConfigSpec.BooleanValue ENHANCED_AI_MINER_FORCE_TOOL = BUILDER
            .comment("Spawner mobs that are Miners get the tool below in the hand they mine with (off-hand by default), in place of EnhancedAI's stone pickaxe")
            .define("enhancedAiMinerForceTool", true);

    public static final ModConfigSpec.ConfigValue<String> ENHANCED_AI_MINER_TOOL = BUILDER
            .comment("Tool given to spawner Miners: an item tag with # (one of its items at random, e.g. #crazyspawners:miner_tools)\nor a single item id (e.g. minecraft:diamond_pickaxe). It never drops")
            .define("enhancedAiMinerTool", "#crazyspawners:miner_tools",
                    o -> o instanceof String s && ResourceLocation.tryParse(s.startsWith("#") ? s.substring(1) : s) != null);

    public static final ModConfigSpec.BooleanValue ARS_BLOCK_SPELL_BREAK = BUILDER
            .comment("\n---------- Ars Nouveau ----------",
                    "Spells (Break, Exchange, turrets, ...) cannot break spawners, they must be mined by hand")
            .define("arsNouveauBlockSpellBreak", true);

    public static final ModConfigSpec.ConfigValue<String> ARS_BLOCKED_SOUND = BUILDER
            .comment("Sound played when a spell tries to break a spawner and is blocked (empty = no sound)")
            .define("arsNouveauBlockedSound", "minecraft:block.bell.use");

    public static final ModConfigSpec.DoubleValue ARS_BLOCKED_SOUND_VOLUME = BUILDER
            .defineInRange("arsNouveauBlockedSoundVolume", 1.5, 0.0, 4.0);

    public static final ModConfigSpec.DoubleValue ARS_BLOCKED_SOUND_PITCH = BUILDER
            .comment("0.5 = low, gong-like")
            .defineInRange("arsNouveauBlockedSoundPitch", 0.5, 0.5, 2.0);

    public static final ModConfigSpec.BooleanValue ARS_DRYGMY_RESPECTS_NO_DROPS = BUILDER
            .comment("The Drygmy makes no loot from spawner mobs that would drop nothing (past spawnerLootLimit, ambush mobs)")
            .define("arsNouveauDrygmyRespectsNoDrops", true);

    public static final ModConfigSpec.BooleanValue APOTH_FERVOR_NERF = BUILDER
            .comment("\n---------- Apotheosis (Apothic Enchanting) ----------",
                    "Miner's Fervor no longer breaks spawners almost instantly: they keep their normal break time,",
                    "only a little faster (apotheosisFervorSpeedBonus), and the spawner pushes back on the first hit")
            .define("apotheosisFervorNerf", true);

    public static final ModConfigSpec.DoubleValue APOTH_FERVOR_SPEED_BONUS = BUILDER
            .comment("Mining speed on spawners with Miner's Fervor, compared to the normal one (1.0 = same, 1.25 = 25% faster)")
            .defineInRange("apotheosisFervorSpeedBonus", 1.25, 1.0, 10.0);

    public static final ModConfigSpec.DoubleValue APOTH_FERVOR_KNOCKBACK = BUILDER
            .comment("How hard the spawner pushes the player away on the first hit with Miner's Fervor (0 = no push)")
            .defineInRange("apotheosisFervorKnockback", 1.2, 0.0, 5.0);

    public static final ModConfigSpec.IntValue APOTH_FERVOR_KNOCKBACK_COOLDOWN_SECONDS = BUILDER
            .comment("After a push, the same player is not pushed again for this many seconds, so they can mine the spawner")
            .defineInRange("apotheosisFervorKnockbackCooldownSeconds", 30, 0, 3600);

    public static final ModConfigSpec.ConfigValue<String> APOTH_FERVOR_BLOCKED_SOUND = BUILDER
            .comment("Sound played when a spawner is hit with Miner's Fervor (empty = no sound). Same as the Ars Nouveau one by default")
            .define("apotheosisFervorBlockedSound", "minecraft:block.bell.use");

    public static final ModConfigSpec.DoubleValue APOTH_FERVOR_BLOCKED_SOUND_VOLUME = BUILDER
            .defineInRange("apotheosisFervorBlockedSoundVolume", 1.5, 0.0, 4.0);

    public static final ModConfigSpec.DoubleValue APOTH_FERVOR_BLOCKED_SOUND_PITCH = BUILDER
            .comment("0.5 = low, gong-like")
            .defineInRange("apotheosisFervorBlockedSoundPitch", 0.5, 0.5, 2.0);

    static {
        BUILDER.comment("==================== VANILLA SPAWNER VALUES ====================",
                "Applied to every spawner (not trial spawners). Defaults are the vanilla ones").push("vanillaSpawner");
    }

    public static final ModConfigSpec.BooleanValue SPAWNER_VALUES_ENABLED = BUILDER
            .comment("Apply the values below. Also overwrites spawners with custom NBT values (commands, other mods' structures)")
            .define("enabled", true);

    public static final ModConfigSpec.IntValue SPAWNER_REQUIRED_PLAYER_RANGE = BUILDER
            .comment("RequiredPlayerRange: a player must be this close (blocks) for the spawner to work")
            .defineInRange("requiredPlayerRange", 16, 1, 128);

    public static final ModConfigSpec.IntValue SPAWNER_INITIAL_DELAY = BUILDER
            .comment("Delay: ticks before the first spawn of a spawner that was never active (applied once per spawner)")
            .defineInRange("initialDelay", 20, 0, 72000);

    public static final ModConfigSpec.IntValue SPAWNER_MIN_SPAWN_DELAY = BUILDER
            .comment("MinSpawnDelay: minimum ticks between two spawn cycles")
            .defineInRange("minSpawnDelay", 200, 0, 72000);

    public static final ModConfigSpec.IntValue SPAWNER_MAX_SPAWN_DELAY = BUILDER
            .comment("MaxSpawnDelay: maximum ticks between two spawn cycles")
            .defineInRange("maxSpawnDelay", 800, 0, 72000);

    public static final ModConfigSpec.IntValue SPAWNER_SPAWN_COUNT_MIN = BUILDER
            .comment("SpawnCount: every cycle tries to spawn a random number of mobs between spawnCountMin and spawnCountMax")
            .defineInRange("spawnCountMin", 4, 1, 64);

    public static final ModConfigSpec.IntValue SPAWNER_SPAWN_COUNT_MAX = BUILDER
            .defineInRange("spawnCountMax", 4, 1, 64);

    public static final ModConfigSpec.IntValue SPAWNER_SPAWN_RANGE = BUILDER
            .comment("SpawnRange: how far from the spawner (blocks) mobs can appear")
            .defineInRange("spawnRange", 4, 1, 32);

    public static final ModConfigSpec.IntValue SPAWNER_MAX_NEARBY_ENTITIES = BUILDER
            .comment("MaxNearbyEntities: the spawner stops spawning while this many of its mobs are within spawnRange")
            .defineInRange("maxNearbyEntities", 6, 1, 256);

    public static final ModConfigSpec.BooleanValue AMBUSH_IGNORES_MAX_NEARBY = BUILDER
            .comment("Ambush (Move 3) ignores maxNearbyEntities (if false, a shot is skipped while that many mobs of its type are around the player)")
            .define("ambushIgnoresMaxNearbyEntities", true);

    public static final ModConfigSpec.BooleanValue HIT_SPAWN_IGNORES_MAX_NEARBY = BUILDER
            .comment("Hit Spawn (Move 2) ignores maxNearbyEntities")
            .define("burstSpawnIgnoresMaxNearbyEntities", false);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
    }
}

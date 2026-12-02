package io.github.horizongit228.iznanka;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.state.property.Property;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.block.*;
import net.minecraft.entity.*;
import net.minecraft.item.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.*;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.World;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.WorldChunk;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Iznanka implements ModInitializer {
    public static final String MOD_ID = "iznanka";
    public static Identifier id(String path) { return Identifier.of(MOD_ID, path); }
    public static final RegistryKey<World> UPSIDE_DOWN =
            RegistryKey.of(RegistryKeys.WORLD, id("upside_down"));
    public static final Map<Block, Block> CORRUPTION = new LinkedHashMap<>();
    public static final Map<String, Item> ITEMS = new LinkedHashMap<>();
    public static final Block DEAD_GRASS = block("dead_grass", Blocks.GRASS_BLOCK);
    public static final Block INFECTED_DIRT = block("infected_dirt", Blocks.DIRT);
    public static final Block INFECTED_STONE = block("infected_stone", Blocks.STONE);
    public static final Block INFECTED_DEEPSLATE = block("infected_deepslate", Blocks.DEEPSLATE);
    public static final Block DEAD_LOG = register("dead_log", new PillarBlock(AbstractBlock.Settings.copy(Blocks.OAK_LOG)));
    public static final Block DEAD_LEAVES = register("dead_leaves", new LeavesBlock(AbstractBlock.Settings.copy(Blocks.OAK_LEAVES)));
    public static final Block ROTTEN_PLANKS = block("rotten_planks", Blocks.OAK_PLANKS);
    public static final Block ASH_SAND = register("ash_sand", new Block(AbstractBlock.Settings.copy(Blocks.SAND)));
    public static final Block BLOOD_SAND = register("blood_sand", new Block(AbstractBlock.Settings.copy(Blocks.RED_SAND)));
    public static final Block INFECTED_GRAVEL = register("infected_gravel", new Block(AbstractBlock.Settings.copy(Blocks.GRAVEL)));
    public static final Block INFECTED_CLAY = register("infected_clay", new Block(AbstractBlock.Settings.copy(Blocks.CLAY)));
    public static final Block ROTTED_COARSE_DIRT = register("rotted_coarse_dirt", new Block(AbstractBlock.Settings.copy(Blocks.COARSE_DIRT)));
    public static final Block ROOTED_FLESH_SOIL = register("rooted_flesh_soil", new Block(AbstractBlock.Settings.copy(Blocks.ROOTED_DIRT)));
    public static final Block WITHERED_PODZOL = register("withered_podzol", new Block(AbstractBlock.Settings.copy(Blocks.PODZOL)));
    public static final Block INFECTED_MUD = register("infected_mud", new Block(AbstractBlock.Settings.copy(Blocks.MUD)));
    public static final Block CORRODED_GRANITE = register("corroded_granite", new Block(AbstractBlock.Settings.copy(Blocks.GRANITE)));
    public static final Block CORRODED_DIORITE = register("corroded_diorite", new Block(AbstractBlock.Settings.copy(Blocks.DIORITE)));
    public static final Block CORRODED_ANDESITE = register("corroded_andesite", new Block(AbstractBlock.Settings.copy(Blocks.ANDESITE)));
    public static final Block INFECTED_TUFF = register("infected_tuff", new Block(AbstractBlock.Settings.copy(Blocks.TUFF)));
    public static final Block INFECTED_CALCITE = register("infected_calcite", new Block(AbstractBlock.Settings.copy(Blocks.CALCITE)));
    public static final Block INFECTED_DRIPSTONE = register("infected_dripstone", new Block(AbstractBlock.Settings.copy(Blocks.DRIPSTONE_BLOCK)));
    public static final Block CORRODED_COBBLESTONE = register("corroded_cobblestone", new Block(AbstractBlock.Settings.copy(Blocks.COBBLESTONE)));
    public static final Block DEAD_MOSSY_COBBLESTONE = register("dead_mossy_cobblestone", new Block(AbstractBlock.Settings.copy(Blocks.MOSSY_COBBLESTONE)));
    public static final Block RUINED_STONE_BRICKS = register("ruined_stone_bricks", new Block(AbstractBlock.Settings.copy(Blocks.STONE_BRICKS)));
    public static final Block CRACKED_INFECTED_BRICKS = register("cracked_infected_bricks", new Block(AbstractBlock.Settings.copy(Blocks.CRACKED_STONE_BRICKS)));
    public static final Block RUINED_MOSSY_BRICKS = register("ruined_mossy_bricks", new Block(AbstractBlock.Settings.copy(Blocks.MOSSY_STONE_BRICKS)));
    public static final Block BURNT_BRICKS = register("burnt_bricks", new Block(AbstractBlock.Settings.copy(Blocks.BRICKS)));
    public static final Block INFECTED_SANDSTONE = register("infected_sandstone", new Block(AbstractBlock.Settings.copy(Blocks.SANDSTONE)));
    public static final Block INFECTED_RED_SANDSTONE = register("infected_red_sandstone", new Block(AbstractBlock.Settings.copy(Blocks.RED_SANDSTONE)));
    public static final Block DECAYED_TERRACOTTA = register("decayed_terracotta", new Block(AbstractBlock.Settings.copy(Blocks.TERRACOTTA)));
    public static final Block DEAD_MOSS = register("dead_moss", new Block(AbstractBlock.Settings.copy(Blocks.MOSS_BLOCK)));
    public static final Block FLESH_BLOCK = register("flesh_block", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block VEIN_BLOCK = register("vein_block", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block PULSING_MEMBRANE = register("pulsing_membrane", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block SPORE_SAC = register("spore_sac", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block HIVE_CORE = register("hive_core", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK).luminance(state -> 12)));
    public static final Block RIFT_MASS = register("rift_mass", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK).luminance(state -> 9)));
    public static final Block BLOOD_CRYSTAL = register("blood_crystal", new Block(AbstractBlock.Settings.copy(Blocks.AMETHYST_BLOCK).luminance(state -> 5)));
    public static final Block LIVING_TENDRIL_BLOCK = register("living_tendril_block", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block RED_ICHOR_BLOCK = register("red_ichor_block", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block HIVE_SHELL = register("hive_shell", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block WITHERED_GRASS = register("withered_grass", new WitheredPlantBlock(AbstractBlock.Settings.copy(Blocks.SHORT_GRASS)));
    public static final Block WITHERED_FERN = register("withered_fern", new WitheredPlantBlock(AbstractBlock.Settings.copy(Blocks.SHORT_GRASS)));
    public static final Block INFECTED_DEAD_BUSH = register("infected_dead_bush", new WitheredPlantBlock(AbstractBlock.Settings.copy(Blocks.SHORT_GRASS)));
    public static final Block WITHERED_TALL_GRASS = register("withered_tall_grass", new WitheredTallPlantBlock(AbstractBlock.Settings.copy(Blocks.TALL_GRASS)));
    public static final Block WITHERED_LARGE_FERN = register("withered_large_fern", new WitheredTallPlantBlock(AbstractBlock.Settings.copy(Blocks.LARGE_FERN)));
    public static final Block DEAD_SPRUCE_LEAVES = register("dead_spruce_leaves", new LeavesBlock(AbstractBlock.Settings.copy(Blocks.SPRUCE_LEAVES)));
    public static final Block ROTTEN_SPRUCE_PLANKS = register("rotten_spruce_planks", new Block(AbstractBlock.Settings.copy(Blocks.SPRUCE_PLANKS)));
    public static final Block DEAD_SPRUCE_LOG = register("dead_spruce_log", new PillarBlock(AbstractBlock.Settings.copy(Blocks.SPRUCE_LOG)));
    public static final Block DEAD_BIRCH_LEAVES = register("dead_birch_leaves", new LeavesBlock(AbstractBlock.Settings.copy(Blocks.BIRCH_LEAVES)));
    public static final Block ROTTEN_BIRCH_PLANKS = register("rotten_birch_planks", new Block(AbstractBlock.Settings.copy(Blocks.BIRCH_PLANKS)));
    public static final Block DEAD_BIRCH_LOG = register("dead_birch_log", new PillarBlock(AbstractBlock.Settings.copy(Blocks.BIRCH_LOG)));
    public static final Block DEAD_JUNGLE_LEAVES = register("dead_jungle_leaves", new LeavesBlock(AbstractBlock.Settings.copy(Blocks.JUNGLE_LEAVES)));
    public static final Block ROTTEN_JUNGLE_PLANKS = register("rotten_jungle_planks", new Block(AbstractBlock.Settings.copy(Blocks.JUNGLE_PLANKS)));
    public static final Block DEAD_JUNGLE_LOG = register("dead_jungle_log", new PillarBlock(AbstractBlock.Settings.copy(Blocks.JUNGLE_LOG)));
    public static final Block DEAD_ACACIA_LEAVES = register("dead_acacia_leaves", new LeavesBlock(AbstractBlock.Settings.copy(Blocks.ACACIA_LEAVES)));
    public static final Block ROTTEN_ACACIA_PLANKS = register("rotten_acacia_planks", new Block(AbstractBlock.Settings.copy(Blocks.ACACIA_PLANKS)));
    public static final Block DEAD_ACACIA_LOG = register("dead_acacia_log", new PillarBlock(AbstractBlock.Settings.copy(Blocks.ACACIA_LOG)));
    public static final Block DEAD_DARK_OAK_LEAVES = register("dead_dark_oak_leaves", new LeavesBlock(AbstractBlock.Settings.copy(Blocks.DARK_OAK_LEAVES)));
    public static final Block ROTTEN_DARK_OAK_PLANKS = register("rotten_dark_oak_planks", new Block(AbstractBlock.Settings.copy(Blocks.DARK_OAK_PLANKS)));
    public static final Block DEAD_DARK_OAK_LOG = register("dead_dark_oak_log", new PillarBlock(AbstractBlock.Settings.copy(Blocks.DARK_OAK_LOG)));
    public static final Block DEAD_MANGROVE_LEAVES = register("dead_mangrove_leaves", new LeavesBlock(AbstractBlock.Settings.copy(Blocks.MANGROVE_LEAVES)));
    public static final Block ROTTEN_MANGROVE_PLANKS = register("rotten_mangrove_planks", new Block(AbstractBlock.Settings.copy(Blocks.MANGROVE_PLANKS)));
    public static final Block DEAD_MANGROVE_LOG = register("dead_mangrove_log", new PillarBlock(AbstractBlock.Settings.copy(Blocks.MANGROVE_LOG)));
    public static final Block DEAD_CHERRY_LEAVES = register("dead_cherry_leaves", new LeavesBlock(AbstractBlock.Settings.copy(Blocks.CHERRY_LEAVES)));
    public static final Block ROTTEN_CHERRY_PLANKS = register("rotten_cherry_planks", new Block(AbstractBlock.Settings.copy(Blocks.CHERRY_PLANKS)));
    public static final Block DEAD_CHERRY_LOG = register("dead_cherry_log", new PillarBlock(AbstractBlock.Settings.copy(Blocks.CHERRY_LOG)));
    public static final Block INFECTED_POLISHED_GRANITE = register("infected_polished_granite", new Block(AbstractBlock.Settings.copy(Blocks.POLISHED_GRANITE)));
    public static final Block INFECTED_POLISHED_DIORITE = register("infected_polished_diorite", new Block(AbstractBlock.Settings.copy(Blocks.POLISHED_DIORITE)));
    public static final Block INFECTED_POLISHED_ANDESITE = register("infected_polished_andesite", new Block(AbstractBlock.Settings.copy(Blocks.POLISHED_ANDESITE)));
    public static final Block INFECTED_SMOOTH_STONE = register("infected_smooth_stone", new Block(AbstractBlock.Settings.copy(Blocks.SMOOTH_STONE)));
    public static final Block INFECTED_CHISELED_STONE_BRICKS = register("infected_chiseled_stone_bricks", new Block(AbstractBlock.Settings.copy(Blocks.CHISELED_STONE_BRICKS)));
    public static final Block INFECTED_COBBLED_DEEPSLATE = register("infected_cobbled_deepslate", new Block(AbstractBlock.Settings.copy(Blocks.COBBLED_DEEPSLATE)));
    public static final Block INFECTED_POLISHED_DEEPSLATE = register("infected_polished_deepslate", new Block(AbstractBlock.Settings.copy(Blocks.POLISHED_DEEPSLATE)));
    public static final Block INFECTED_DEEPSLATE_BRICKS = register("infected_deepslate_bricks", new Block(AbstractBlock.Settings.copy(Blocks.DEEPSLATE_BRICKS)));
    public static final Block INFECTED_CRACKED_DEEPSLATE_BRICKS = register("infected_cracked_deepslate_bricks", new Block(AbstractBlock.Settings.copy(Blocks.CRACKED_DEEPSLATE_BRICKS)));
    public static final Block INFECTED_DEEPSLATE_TILES = register("infected_deepslate_tiles", new Block(AbstractBlock.Settings.copy(Blocks.DEEPSLATE_TILES)));
    public static final Block INFECTED_CRACKED_DEEPSLATE_TILES = register("infected_cracked_deepslate_tiles", new Block(AbstractBlock.Settings.copy(Blocks.CRACKED_DEEPSLATE_TILES)));
    public static final Block INFECTED_CHISELED_DEEPSLATE = register("infected_chiseled_deepslate", new Block(AbstractBlock.Settings.copy(Blocks.CHISELED_DEEPSLATE)));
    public static final Block INFECTED_POLISHED_TUFF = register("infected_polished_tuff", new Block(AbstractBlock.Settings.copy(Blocks.POLISHED_TUFF)));
    public static final Block INFECTED_TUFF_BRICKS = register("infected_tuff_bricks", new Block(AbstractBlock.Settings.copy(Blocks.TUFF_BRICKS)));
    public static final Block INFECTED_CHISELED_TUFF = register("infected_chiseled_tuff", new Block(AbstractBlock.Settings.copy(Blocks.CHISELED_TUFF)));
    public static final Block INFECTED_CHISELED_TUFF_BRICKS = register("infected_chiseled_tuff_bricks", new Block(AbstractBlock.Settings.copy(Blocks.CHISELED_TUFF_BRICKS)));
    public static final Block INFECTED_MUD_BRICKS = register("infected_mud_bricks", new Block(AbstractBlock.Settings.copy(Blocks.MUD_BRICKS)));
    public static final Block INFECTED_PACKED_MUD = register("infected_packed_mud", new Block(AbstractBlock.Settings.copy(Blocks.PACKED_MUD)));
    public static final Block INFECTED_CUT_SANDSTONE = register("infected_cut_sandstone", new Block(AbstractBlock.Settings.copy(Blocks.CUT_SANDSTONE)));
    public static final Block INFECTED_CHISELED_SANDSTONE = register("infected_chiseled_sandstone", new Block(AbstractBlock.Settings.copy(Blocks.CHISELED_SANDSTONE)));
    public static final Block INFECTED_CUT_RED_SANDSTONE = register("infected_cut_red_sandstone", new Block(AbstractBlock.Settings.copy(Blocks.CUT_RED_SANDSTONE)));
    public static final Block INFECTED_CHISELED_RED_SANDSTONE = register("infected_chiseled_red_sandstone", new Block(AbstractBlock.Settings.copy(Blocks.CHISELED_RED_SANDSTONE)));
    public static final Block INFECTED_OBSIDIAN = register("infected_obsidian", new Block(AbstractBlock.Settings.copy(Blocks.OBSIDIAN)));
    public static final Block INFECTED_BLACKSTONE = register("infected_blackstone", new Block(AbstractBlock.Settings.copy(Blocks.BLACKSTONE)));
    public static final Block DECAYED_WHITE_WOOL = register("decayed_white_wool", new Block(AbstractBlock.Settings.copy(Blocks.WHITE_WOOL)));
    public static final Block DECAYED_LIGHT_GRAY_WOOL = register("decayed_light_gray_wool", new Block(AbstractBlock.Settings.copy(Blocks.LIGHT_GRAY_WOOL)));
    public static final Block DECAYED_GRAY_WOOL = register("decayed_gray_wool", new Block(AbstractBlock.Settings.copy(Blocks.GRAY_WOOL)));
    public static final Block DECAYED_BLACK_WOOL = register("decayed_black_wool", new Block(AbstractBlock.Settings.copy(Blocks.BLACK_WOOL)));
    public static final Block DECAYED_RED_WOOL = register("decayed_red_wool", new Block(AbstractBlock.Settings.copy(Blocks.RED_WOOL)));
    public static final Block DECAYED_ORANGE_WOOL = register("decayed_orange_wool", new Block(AbstractBlock.Settings.copy(Blocks.ORANGE_WOOL)));
    public static final Block DECAYED_BROWN_WOOL = register("decayed_brown_wool", new Block(AbstractBlock.Settings.copy(Blocks.BROWN_WOOL)));
    public static final Block DECAYED_YELLOW_WOOL = register("decayed_yellow_wool", new Block(AbstractBlock.Settings.copy(Blocks.YELLOW_WOOL)));
    public static final Block DECAYED_GREEN_WOOL = register("decayed_green_wool", new Block(AbstractBlock.Settings.copy(Blocks.GREEN_WOOL)));
    public static final Block DECAYED_LIME_WOOL = register("decayed_lime_wool", new Block(AbstractBlock.Settings.copy(Blocks.LIME_WOOL)));
    public static final Block DECAYED_BLUE_WOOL = register("decayed_blue_wool", new Block(AbstractBlock.Settings.copy(Blocks.BLUE_WOOL)));
    public static final Block DECAYED_LIGHT_BLUE_WOOL = register("decayed_light_blue_wool", new Block(AbstractBlock.Settings.copy(Blocks.LIGHT_BLUE_WOOL)));
    public static final Block DECAYED_CYAN_WOOL = register("decayed_cyan_wool", new Block(AbstractBlock.Settings.copy(Blocks.CYAN_WOOL)));
    public static final Block DECAYED_PURPLE_WOOL = register("decayed_purple_wool", new Block(AbstractBlock.Settings.copy(Blocks.PURPLE_WOOL)));
    public static final Block DECAYED_MAGENTA_WOOL = register("decayed_magenta_wool", new Block(AbstractBlock.Settings.copy(Blocks.MAGENTA_WOOL)));
    public static final Block DECAYED_PINK_WOOL = register("decayed_pink_wool", new Block(AbstractBlock.Settings.copy(Blocks.PINK_WOOL)));
    public static final Block CORRODED_WHITE_CONCRETE = register("corroded_white_concrete", new Block(AbstractBlock.Settings.copy(Blocks.WHITE_CONCRETE)));
    public static final Block CORRODED_GRAY_CONCRETE = register("corroded_gray_concrete", new Block(AbstractBlock.Settings.copy(Blocks.GRAY_CONCRETE)));
    public static final Block CORRODED_BLACK_CONCRETE = register("corroded_black_concrete", new Block(AbstractBlock.Settings.copy(Blocks.BLACK_CONCRETE)));
    public static final Block CORRODED_RED_CONCRETE = register("corroded_red_concrete", new Block(AbstractBlock.Settings.copy(Blocks.RED_CONCRETE)));
    public static final Block CORRODED_BROWN_CONCRETE = register("corroded_brown_concrete", new Block(AbstractBlock.Settings.copy(Blocks.BROWN_CONCRETE)));
    public static final Block CORRODED_ORANGE_CONCRETE = register("corroded_orange_concrete", new Block(AbstractBlock.Settings.copy(Blocks.ORANGE_CONCRETE)));
    public static final Block CORRODED_YELLOW_CONCRETE = register("corroded_yellow_concrete", new Block(AbstractBlock.Settings.copy(Blocks.YELLOW_CONCRETE)));
    public static final Block CORRODED_GREEN_CONCRETE = register("corroded_green_concrete", new Block(AbstractBlock.Settings.copy(Blocks.GREEN_CONCRETE)));
    public static final Block CORRODED_BLUE_CONCRETE = register("corroded_blue_concrete", new Block(AbstractBlock.Settings.copy(Blocks.BLUE_CONCRETE)));
    public static final Block CORRODED_PURPLE_CONCRETE = register("corroded_purple_concrete", new Block(AbstractBlock.Settings.copy(Blocks.PURPLE_CONCRETE)));
    public static final Block INFECTED_STONE_SLAB = register("infected_stone_slab", new SlabBlock(AbstractBlock.Settings.copy(Blocks.STONE_SLAB)));
    public static final Block RUINED_BRICK_SLAB = register("ruined_brick_slab", new SlabBlock(AbstractBlock.Settings.copy(Blocks.STONE_BRICK_SLAB)));
    public static final Block INFECTED_COBBLE_SLAB = register("infected_cobble_slab", new SlabBlock(AbstractBlock.Settings.copy(Blocks.COBBLESTONE_SLAB)));
    public static final Block ROTTEN_OAK_SLAB = register("rotten_oak_slab", new SlabBlock(AbstractBlock.Settings.copy(Blocks.OAK_SLAB)));
    public static final Block HIVE_NODULE = register("hive_nodule", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK).luminance(state -> 3)));
    public static final Block EMBER_VEINS = register("ember_veins", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK).luminance(state -> 8)));
    public static final Block LIVING_HEARTSTONE = register("living_heartstone", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK).luminance(state -> 13)));
    public static final Block SPORE_CARPET_BLOCK = register("spore_carpet_block", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block HIVE_RESIN = register("hive_resin", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block BLACK_MYCELIUM = register("black_mycelium", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block FOSSILIZED_TENDRILS = register("fossilized_tendrils", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block HIVE_BONE = register("hive_bone", new Block(AbstractBlock.Settings.copy(Blocks.NETHERRACK)));
    public static final Block RUINED_OAK_DOOR = register("ruined_oak_door", new IznankaDoor(BlockSetType.OAK, AbstractBlock.Settings.copy(Blocks.OAK_DOOR)));
    public static final Block RUINED_SPRUCE_DOOR = register("ruined_spruce_door", new IznankaDoor(BlockSetType.SPRUCE, AbstractBlock.Settings.copy(Blocks.SPRUCE_DOOR)));
    public static final Block RUINED_BIRCH_DOOR = register("ruined_birch_door", new IznankaDoor(BlockSetType.BIRCH, AbstractBlock.Settings.copy(Blocks.BIRCH_DOOR)));
    public static final Block RUINED_JUNGLE_DOOR = register("ruined_jungle_door", new IznankaDoor(BlockSetType.JUNGLE, AbstractBlock.Settings.copy(Blocks.JUNGLE_DOOR)));
    public static final Block RUINED_ACACIA_DOOR = register("ruined_acacia_door", new IznankaDoor(BlockSetType.ACACIA, AbstractBlock.Settings.copy(Blocks.ACACIA_DOOR)));
    public static final Block RUINED_DARK_OAK_DOOR = register("ruined_dark_oak_door", new IznankaDoor(BlockSetType.DARK_OAK, AbstractBlock.Settings.copy(Blocks.DARK_OAK_DOOR)));
    public static final Block RUINED_MANGROVE_DOOR = register("ruined_mangrove_door", new IznankaDoor(BlockSetType.MANGROVE, AbstractBlock.Settings.copy(Blocks.MANGROVE_DOOR)));
    public static final Block RUINED_CHERRY_DOOR = register("ruined_cherry_door", new IznankaDoor(BlockSetType.CHERRY, AbstractBlock.Settings.copy(Blocks.CHERRY_DOOR)));
    public static final Block RUINED_BAMBOO_DOOR = register("ruined_bamboo_door", new IznankaDoor(BlockSetType.BAMBOO, AbstractBlock.Settings.copy(Blocks.BAMBOO_DOOR)));
    public static final Block RUINED_CRIMSON_DOOR = register("ruined_crimson_door", new IznankaDoor(BlockSetType.CRIMSON, AbstractBlock.Settings.copy(Blocks.CRIMSON_DOOR)));
    public static final Block RUINED_WARPED_DOOR = register("ruined_warped_door", new IznankaDoor(BlockSetType.WARPED, AbstractBlock.Settings.copy(Blocks.WARPED_DOOR)));
    public static final Block RUINED_IRON_DOOR = register("ruined_iron_door", new IznankaDoor(BlockSetType.IRON, AbstractBlock.Settings.copy(Blocks.IRON_DOOR)));
    public static final Block RUINED_COPPER_DOOR = register("ruined_copper_door", new IznankaDoor(BlockSetType.COPPER, AbstractBlock.Settings.copy(Blocks.COPPER_DOOR)));
    public static final Block RUINED_WAXED_COPPER_DOOR = register("ruined_waxed_copper_door", new IznankaDoor(BlockSetType.COPPER, AbstractBlock.Settings.copy(Blocks.WAXED_COPPER_DOOR)));
    public static final Block RUINED_EXPOSED_COPPER_DOOR = register("ruined_exposed_copper_door", new IznankaDoor(BlockSetType.COPPER, AbstractBlock.Settings.copy(Blocks.EXPOSED_COPPER_DOOR)));
    public static final Block RUINED_WAXED_EXPOSED_COPPER_DOOR = register("ruined_waxed_exposed_copper_door", new IznankaDoor(BlockSetType.COPPER, AbstractBlock.Settings.copy(Blocks.WAXED_EXPOSED_COPPER_DOOR)));
    public static final Block RUINED_WEATHERED_COPPER_DOOR = register("ruined_weathered_copper_door", new IznankaDoor(BlockSetType.COPPER, AbstractBlock.Settings.copy(Blocks.WEATHERED_COPPER_DOOR)));
    public static final Block RUINED_WAXED_WEATHERED_COPPER_DOOR = register("ruined_waxed_weathered_copper_door", new IznankaDoor(BlockSetType.COPPER, AbstractBlock.Settings.copy(Blocks.WAXED_WEATHERED_COPPER_DOOR)));
    public static final Block RUINED_OXIDIZED_COPPER_DOOR = register("ruined_oxidized_copper_door", new IznankaDoor(BlockSetType.COPPER, AbstractBlock.Settings.copy(Blocks.OXIDIZED_COPPER_DOOR)));
    public static final Block RUINED_WAXED_OXIDIZED_COPPER_DOOR = register("ruined_waxed_oxidized_copper_door", new IznankaDoor(BlockSetType.COPPER, AbstractBlock.Settings.copy(Blocks.WAXED_OXIDIZED_COPPER_DOOR)));
    public static final Block INFECTED_ICE = register("infected_ice", new IceBlock(AbstractBlock.Settings.copy(Blocks.ICE)));
    public static final Block INFECTED_PACKED_ICE = register("infected_packed_ice", new Block(AbstractBlock.Settings.copy(Blocks.PACKED_ICE)));
    public static final Block INFECTED_BLUE_ICE = register("infected_blue_ice", new Block(AbstractBlock.Settings.copy(Blocks.BLUE_ICE)));
    public static final Block INFECTED_FROSTED_ICE = register("infected_frosted_ice", new FrostedIceBlock(AbstractBlock.Settings.copy(Blocks.FROSTED_ICE)));
    public static final Block INFECTED_COAL_ORE = register("infected_coal_ore", new ExperienceDroppingBlock(UniformIntProvider.create(0, 2), AbstractBlock.Settings.copy(Blocks.COAL_ORE)));
    public static final Block INFECTED_DEEPSLATE_COAL_ORE = register("infected_deepslate_coal_ore", new ExperienceDroppingBlock(UniformIntProvider.create(0, 2), AbstractBlock.Settings.copy(Blocks.DEEPSLATE_COAL_ORE)));
    public static final Block INFECTED_IRON_ORE = register("infected_iron_ore", new Block(AbstractBlock.Settings.copy(Blocks.IRON_ORE)));
    public static final Block INFECTED_DEEPSLATE_IRON_ORE = register("infected_deepslate_iron_ore", new Block(AbstractBlock.Settings.copy(Blocks.DEEPSLATE_IRON_ORE)));
    public static final Block INFECTED_COPPER_ORE = register("infected_copper_ore", new Block(AbstractBlock.Settings.copy(Blocks.COPPER_ORE)));
    public static final Block INFECTED_DEEPSLATE_COPPER_ORE = register("infected_deepslate_copper_ore", new Block(AbstractBlock.Settings.copy(Blocks.DEEPSLATE_COPPER_ORE)));
    public static final Block INFECTED_GOLD_ORE = register("infected_gold_ore", new Block(AbstractBlock.Settings.copy(Blocks.GOLD_ORE)));
    public static final Block INFECTED_DEEPSLATE_GOLD_ORE = register("infected_deepslate_gold_ore", new Block(AbstractBlock.Settings.copy(Blocks.DEEPSLATE_GOLD_ORE)));
    public static final Block INFECTED_REDSTONE_ORE = register("infected_redstone_ore", new RedstoneOreBlock(AbstractBlock.Settings.copy(Blocks.REDSTONE_ORE)));
    public static final Block INFECTED_DEEPSLATE_REDSTONE_ORE = register("infected_deepslate_redstone_ore", new RedstoneOreBlock(AbstractBlock.Settings.copy(Blocks.DEEPSLATE_REDSTONE_ORE)));
    public static final Block INFECTED_LAPIS_ORE = register("infected_lapis_ore", new ExperienceDroppingBlock(UniformIntProvider.create(2, 5), AbstractBlock.Settings.copy(Blocks.LAPIS_ORE)));
    public static final Block INFECTED_DEEPSLATE_LAPIS_ORE = register("infected_deepslate_lapis_ore", new ExperienceDroppingBlock(UniformIntProvider.create(2, 5), AbstractBlock.Settings.copy(Blocks.DEEPSLATE_LAPIS_ORE)));
    public static final Block INFECTED_DIAMOND_ORE = register("infected_diamond_ore", new ExperienceDroppingBlock(UniformIntProvider.create(3, 7), AbstractBlock.Settings.copy(Blocks.DIAMOND_ORE)));
    public static final Block INFECTED_DEEPSLATE_DIAMOND_ORE = register("infected_deepslate_diamond_ore", new ExperienceDroppingBlock(UniformIntProvider.create(3, 7), AbstractBlock.Settings.copy(Blocks.DEEPSLATE_DIAMOND_ORE)));
    public static final Block INFECTED_EMERALD_ORE = register("infected_emerald_ore", new ExperienceDroppingBlock(UniformIntProvider.create(3, 7), AbstractBlock.Settings.copy(Blocks.EMERALD_ORE)));
    public static final Block INFECTED_DEEPSLATE_EMERALD_ORE = register("infected_deepslate_emerald_ore", new ExperienceDroppingBlock(UniformIntProvider.create(3, 7), AbstractBlock.Settings.copy(Blocks.DEEPSLATE_EMERALD_ORE)));
    public static final Block INFECTED_NETHER_GOLD_ORE = register("infected_nether_gold_ore", new ExperienceDroppingBlock(UniformIntProvider.create(0, 1), AbstractBlock.Settings.copy(Blocks.NETHER_GOLD_ORE)));
    public static final Block INFECTED_NETHER_QUARTZ_ORE = register("infected_nether_quartz_ore", new ExperienceDroppingBlock(UniformIntProvider.create(2, 5), AbstractBlock.Settings.copy(Blocks.NETHER_QUARTZ_ORE)));
    public static final Block INFECTED_ANCIENT_DEBRIS = register("infected_ancient_debris", new Block(AbstractBlock.Settings.copy(Blocks.ANCIENT_DEBRIS)));
    public static final Item ECHO_FRAGMENT = Registry.register(Registries.ITEM, id("echo_fragment"), new Item(new Item.Settings()));
    public static final Item HIVE_SIGNAL = Registry.register(Registries.ITEM, id("hive_signal"), new Item(new Item.Settings().maxCount(1)));
    public static final Item FRACTURED_SEAL = Registry.register(Registries.ITEM, id("fractured_seal"), new Item(new Item.Settings().maxCount(1)));
    public static final Item MEMORY_ANCHOR = Registry.register(Registries.ITEM, id("memory_anchor"), new Item(new Item.Settings().maxCount(1)));
    public static final Item RIFT_KEY = Registry.register(Registries.ITEM, id("rift_key"),
            new Item(new Item.Settings().maxCount(1)));
    public static final EntityType<VecnaEntity> VECNA = Registry.register(Registries.ENTITY_TYPE, id("vecna"),
            EntityType.Builder.<VecnaEntity>create(VecnaEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.85f, 2.5f).maxTrackingRange(10).build("iznanka:vecna"));
    public static final Item VECNA_EGG = Registry.register(Registries.ITEM, id("vecna_spawn_egg"),
            new SpawnEggItem(VECNA, 0x32191a, 0x9b251e, new Item.Settings()));

    private static Block block(String name, Block base) {
        return register(name, new Block(AbstractBlock.Settings.copy(base)));
    }
    private static Block register(String name, Block block) {
        Registry.register(Registries.BLOCK, id(name), block);
        ITEMS.put(name, Registry.register(Registries.ITEM, id(name), new BlockItem(block, new Item.Settings())));
        return block;
    }
    @Override public void onInitialize() {
        IznankaSettings.GAME.load();
        CORRUPTION.put(Blocks.GRASS_BLOCK, DEAD_GRASS);
        CORRUPTION.put(Blocks.DIRT, INFECTED_DIRT);
        CORRUPTION.put(Blocks.STONE, INFECTED_STONE);
        CORRUPTION.put(Blocks.DEEPSLATE, INFECTED_DEEPSLATE);
        for (Block b : new Block[]{Blocks.OAK_LOG, Blocks.BIRCH_LOG, Blocks.SPRUCE_LOG, Blocks.JUNGLE_LOG,
                Blocks.ACACIA_LOG, Blocks.DARK_OAK_LOG, Blocks.CHERRY_LOG, Blocks.MANGROVE_LOG}) CORRUPTION.put(b, DEAD_LOG);
        for (Block b : new Block[]{Blocks.OAK_LEAVES, Blocks.BIRCH_LEAVES, Blocks.SPRUCE_LEAVES, Blocks.JUNGLE_LEAVES,
                Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.CHERRY_LEAVES, Blocks.MANGROVE_LEAVES,
                Blocks.AZALEA_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES}) CORRUPTION.put(b, DEAD_LEAVES);
        for (Block b : new Block[]{Blocks.OAK_PLANKS, Blocks.BIRCH_PLANKS, Blocks.SPRUCE_PLANKS,
                Blocks.JUNGLE_PLANKS, Blocks.ACACIA_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.CHERRY_PLANKS,
                Blocks.MANGROVE_PLANKS}) CORRUPTION.put(b, ROTTEN_PLANKS);

        CORRUPTION.put(Blocks.SAND, ASH_SAND);
        CORRUPTION.put(Blocks.RED_SAND, BLOOD_SAND);
        CORRUPTION.put(Blocks.GRAVEL, INFECTED_GRAVEL);
        CORRUPTION.put(Blocks.CLAY, INFECTED_CLAY);
        CORRUPTION.put(Blocks.COARSE_DIRT, ROTTED_COARSE_DIRT);
        CORRUPTION.put(Blocks.ROOTED_DIRT, ROOTED_FLESH_SOIL);
        CORRUPTION.put(Blocks.PODZOL, WITHERED_PODZOL);
        CORRUPTION.put(Blocks.MUD, INFECTED_MUD);
        CORRUPTION.put(Blocks.GRANITE, CORRODED_GRANITE);
        CORRUPTION.put(Blocks.DIORITE, CORRODED_DIORITE);
        CORRUPTION.put(Blocks.ANDESITE, CORRODED_ANDESITE);
        CORRUPTION.put(Blocks.TUFF, INFECTED_TUFF);
        CORRUPTION.put(Blocks.CALCITE, INFECTED_CALCITE);
        CORRUPTION.put(Blocks.DRIPSTONE_BLOCK, INFECTED_DRIPSTONE);
        CORRUPTION.put(Blocks.COBBLESTONE, CORRODED_COBBLESTONE);
        CORRUPTION.put(Blocks.MOSSY_COBBLESTONE, DEAD_MOSSY_COBBLESTONE);
        CORRUPTION.put(Blocks.STONE_BRICKS, RUINED_STONE_BRICKS);
        CORRUPTION.put(Blocks.CRACKED_STONE_BRICKS, CRACKED_INFECTED_BRICKS);
        CORRUPTION.put(Blocks.MOSSY_STONE_BRICKS, RUINED_MOSSY_BRICKS);
        CORRUPTION.put(Blocks.BRICKS, BURNT_BRICKS);
        CORRUPTION.put(Blocks.SANDSTONE, INFECTED_SANDSTONE);
        CORRUPTION.put(Blocks.RED_SANDSTONE, INFECTED_RED_SANDSTONE);
        CORRUPTION.put(Blocks.TERRACOTTA, DECAYED_TERRACOTTA);
        CORRUPTION.put(Blocks.MOSS_BLOCK, DEAD_MOSS);

        CORRUPTION.put(Blocks.SHORT_GRASS, WITHERED_GRASS);
        CORRUPTION.put(Blocks.FERN, WITHERED_FERN);
        CORRUPTION.put(Blocks.DEAD_BUSH, INFECTED_DEAD_BUSH);
        CORRUPTION.put(Blocks.TALL_GRASS, WITHERED_TALL_GRASS);
        CORRUPTION.put(Blocks.LARGE_FERN, WITHERED_LARGE_FERN);
        CORRUPTION.put(Blocks.SPRUCE_LEAVES, DEAD_SPRUCE_LEAVES);
        CORRUPTION.put(Blocks.SPRUCE_PLANKS, ROTTEN_SPRUCE_PLANKS);
        CORRUPTION.put(Blocks.SPRUCE_LOG, DEAD_SPRUCE_LOG);
        CORRUPTION.put(Blocks.BIRCH_LEAVES, DEAD_BIRCH_LEAVES);
        CORRUPTION.put(Blocks.BIRCH_PLANKS, ROTTEN_BIRCH_PLANKS);
        CORRUPTION.put(Blocks.BIRCH_LOG, DEAD_BIRCH_LOG);
        CORRUPTION.put(Blocks.JUNGLE_LEAVES, DEAD_JUNGLE_LEAVES);
        CORRUPTION.put(Blocks.JUNGLE_PLANKS, ROTTEN_JUNGLE_PLANKS);
        CORRUPTION.put(Blocks.JUNGLE_LOG, DEAD_JUNGLE_LOG);
        CORRUPTION.put(Blocks.ACACIA_LEAVES, DEAD_ACACIA_LEAVES);
        CORRUPTION.put(Blocks.ACACIA_PLANKS, ROTTEN_ACACIA_PLANKS);
        CORRUPTION.put(Blocks.ACACIA_LOG, DEAD_ACACIA_LOG);
        CORRUPTION.put(Blocks.DARK_OAK_LEAVES, DEAD_DARK_OAK_LEAVES);
        CORRUPTION.put(Blocks.DARK_OAK_PLANKS, ROTTEN_DARK_OAK_PLANKS);
        CORRUPTION.put(Blocks.DARK_OAK_LOG, DEAD_DARK_OAK_LOG);
        CORRUPTION.put(Blocks.MANGROVE_LEAVES, DEAD_MANGROVE_LEAVES);
        CORRUPTION.put(Blocks.MANGROVE_PLANKS, ROTTEN_MANGROVE_PLANKS);
        CORRUPTION.put(Blocks.MANGROVE_LOG, DEAD_MANGROVE_LOG);
        CORRUPTION.put(Blocks.CHERRY_LEAVES, DEAD_CHERRY_LEAVES);
        CORRUPTION.put(Blocks.CHERRY_PLANKS, ROTTEN_CHERRY_PLANKS);
        CORRUPTION.put(Blocks.CHERRY_LOG, DEAD_CHERRY_LOG);
        CORRUPTION.put(Blocks.POLISHED_GRANITE, INFECTED_POLISHED_GRANITE);
        CORRUPTION.put(Blocks.POLISHED_DIORITE, INFECTED_POLISHED_DIORITE);
        CORRUPTION.put(Blocks.POLISHED_ANDESITE, INFECTED_POLISHED_ANDESITE);
        CORRUPTION.put(Blocks.SMOOTH_STONE, INFECTED_SMOOTH_STONE);
        CORRUPTION.put(Blocks.CHISELED_STONE_BRICKS, INFECTED_CHISELED_STONE_BRICKS);
        CORRUPTION.put(Blocks.COBBLED_DEEPSLATE, INFECTED_COBBLED_DEEPSLATE);
        CORRUPTION.put(Blocks.POLISHED_DEEPSLATE, INFECTED_POLISHED_DEEPSLATE);
        CORRUPTION.put(Blocks.DEEPSLATE_BRICKS, INFECTED_DEEPSLATE_BRICKS);
        CORRUPTION.put(Blocks.CRACKED_DEEPSLATE_BRICKS, INFECTED_CRACKED_DEEPSLATE_BRICKS);
        CORRUPTION.put(Blocks.DEEPSLATE_TILES, INFECTED_DEEPSLATE_TILES);
        CORRUPTION.put(Blocks.CRACKED_DEEPSLATE_TILES, INFECTED_CRACKED_DEEPSLATE_TILES);
        CORRUPTION.put(Blocks.CHISELED_DEEPSLATE, INFECTED_CHISELED_DEEPSLATE);
        CORRUPTION.put(Blocks.POLISHED_TUFF, INFECTED_POLISHED_TUFF);
        CORRUPTION.put(Blocks.TUFF_BRICKS, INFECTED_TUFF_BRICKS);
        CORRUPTION.put(Blocks.CHISELED_TUFF, INFECTED_CHISELED_TUFF);
        CORRUPTION.put(Blocks.CHISELED_TUFF_BRICKS, INFECTED_CHISELED_TUFF_BRICKS);
        CORRUPTION.put(Blocks.MUD_BRICKS, INFECTED_MUD_BRICKS);
        CORRUPTION.put(Blocks.PACKED_MUD, INFECTED_PACKED_MUD);
        CORRUPTION.put(Blocks.CUT_SANDSTONE, INFECTED_CUT_SANDSTONE);
        CORRUPTION.put(Blocks.CHISELED_SANDSTONE, INFECTED_CHISELED_SANDSTONE);
        CORRUPTION.put(Blocks.CUT_RED_SANDSTONE, INFECTED_CUT_RED_SANDSTONE);
        CORRUPTION.put(Blocks.CHISELED_RED_SANDSTONE, INFECTED_CHISELED_RED_SANDSTONE);
        CORRUPTION.put(Blocks.OBSIDIAN, INFECTED_OBSIDIAN);
        CORRUPTION.put(Blocks.BLACKSTONE, INFECTED_BLACKSTONE);

        CORRUPTION.put(Blocks.WHITE_WOOL, DECAYED_WHITE_WOOL);
        CORRUPTION.put(Blocks.LIGHT_GRAY_WOOL, DECAYED_LIGHT_GRAY_WOOL);
        CORRUPTION.put(Blocks.GRAY_WOOL, DECAYED_GRAY_WOOL);
        CORRUPTION.put(Blocks.BLACK_WOOL, DECAYED_BLACK_WOOL);
        CORRUPTION.put(Blocks.RED_WOOL, DECAYED_RED_WOOL);
        CORRUPTION.put(Blocks.ORANGE_WOOL, DECAYED_ORANGE_WOOL);
        CORRUPTION.put(Blocks.BROWN_WOOL, DECAYED_BROWN_WOOL);
        CORRUPTION.put(Blocks.YELLOW_WOOL, DECAYED_YELLOW_WOOL);
        CORRUPTION.put(Blocks.GREEN_WOOL, DECAYED_GREEN_WOOL);
        CORRUPTION.put(Blocks.LIME_WOOL, DECAYED_LIME_WOOL);
        CORRUPTION.put(Blocks.BLUE_WOOL, DECAYED_BLUE_WOOL);
        CORRUPTION.put(Blocks.LIGHT_BLUE_WOOL, DECAYED_LIGHT_BLUE_WOOL);
        CORRUPTION.put(Blocks.CYAN_WOOL, DECAYED_CYAN_WOOL);
        CORRUPTION.put(Blocks.PURPLE_WOOL, DECAYED_PURPLE_WOOL);
        CORRUPTION.put(Blocks.MAGENTA_WOOL, DECAYED_MAGENTA_WOOL);
        CORRUPTION.put(Blocks.PINK_WOOL, DECAYED_PINK_WOOL);
        CORRUPTION.put(Blocks.WHITE_CONCRETE, CORRODED_WHITE_CONCRETE);
        CORRUPTION.put(Blocks.GRAY_CONCRETE, CORRODED_GRAY_CONCRETE);
        CORRUPTION.put(Blocks.BLACK_CONCRETE, CORRODED_BLACK_CONCRETE);
        CORRUPTION.put(Blocks.RED_CONCRETE, CORRODED_RED_CONCRETE);
        CORRUPTION.put(Blocks.BROWN_CONCRETE, CORRODED_BROWN_CONCRETE);
        CORRUPTION.put(Blocks.ORANGE_CONCRETE, CORRODED_ORANGE_CONCRETE);
        CORRUPTION.put(Blocks.YELLOW_CONCRETE, CORRODED_YELLOW_CONCRETE);
        CORRUPTION.put(Blocks.GREEN_CONCRETE, CORRODED_GREEN_CONCRETE);
        CORRUPTION.put(Blocks.BLUE_CONCRETE, CORRODED_BLUE_CONCRETE);
        CORRUPTION.put(Blocks.PURPLE_CONCRETE, CORRODED_PURPLE_CONCRETE);
        CORRUPTION.put(Blocks.STONE_SLAB, INFECTED_STONE_SLAB);
        CORRUPTION.put(Blocks.STONE_BRICK_SLAB, RUINED_BRICK_SLAB);
        CORRUPTION.put(Blocks.COBBLESTONE_SLAB, INFECTED_COBBLE_SLAB);
        CORRUPTION.put(Blocks.OAK_SLAB, ROTTEN_OAK_SLAB);
        CORRUPTION.put(Blocks.OAK_DOOR, RUINED_OAK_DOOR);
        CORRUPTION.put(Blocks.SPRUCE_DOOR, RUINED_SPRUCE_DOOR);
        CORRUPTION.put(Blocks.BIRCH_DOOR, RUINED_BIRCH_DOOR);
        CORRUPTION.put(Blocks.JUNGLE_DOOR, RUINED_JUNGLE_DOOR);
        CORRUPTION.put(Blocks.ACACIA_DOOR, RUINED_ACACIA_DOOR);
        CORRUPTION.put(Blocks.DARK_OAK_DOOR, RUINED_DARK_OAK_DOOR);
        CORRUPTION.put(Blocks.MANGROVE_DOOR, RUINED_MANGROVE_DOOR);
        CORRUPTION.put(Blocks.CHERRY_DOOR, RUINED_CHERRY_DOOR);
        CORRUPTION.put(Blocks.BAMBOO_DOOR, RUINED_BAMBOO_DOOR);
        CORRUPTION.put(Blocks.CRIMSON_DOOR, RUINED_CRIMSON_DOOR);
        CORRUPTION.put(Blocks.WARPED_DOOR, RUINED_WARPED_DOOR);
        CORRUPTION.put(Blocks.IRON_DOOR, RUINED_IRON_DOOR);
        CORRUPTION.put(Blocks.COPPER_DOOR, RUINED_COPPER_DOOR);
        CORRUPTION.put(Blocks.WAXED_COPPER_DOOR, RUINED_WAXED_COPPER_DOOR);
        CORRUPTION.put(Blocks.EXPOSED_COPPER_DOOR, RUINED_EXPOSED_COPPER_DOOR);
        CORRUPTION.put(Blocks.WAXED_EXPOSED_COPPER_DOOR, RUINED_WAXED_EXPOSED_COPPER_DOOR);
        CORRUPTION.put(Blocks.WEATHERED_COPPER_DOOR, RUINED_WEATHERED_COPPER_DOOR);
        CORRUPTION.put(Blocks.WAXED_WEATHERED_COPPER_DOOR, RUINED_WAXED_WEATHERED_COPPER_DOOR);
        CORRUPTION.put(Blocks.OXIDIZED_COPPER_DOOR, RUINED_OXIDIZED_COPPER_DOOR);
        CORRUPTION.put(Blocks.WAXED_OXIDIZED_COPPER_DOOR, RUINED_WAXED_OXIDIZED_COPPER_DOOR);
        CORRUPTION.put(Blocks.ICE, INFECTED_ICE);
        CORRUPTION.put(Blocks.PACKED_ICE, INFECTED_PACKED_ICE);
        CORRUPTION.put(Blocks.BLUE_ICE, INFECTED_BLUE_ICE);
        CORRUPTION.put(Blocks.FROSTED_ICE, INFECTED_FROSTED_ICE);
        CORRUPTION.put(Blocks.COAL_ORE, INFECTED_COAL_ORE);
        CORRUPTION.put(Blocks.DEEPSLATE_COAL_ORE, INFECTED_DEEPSLATE_COAL_ORE);
        CORRUPTION.put(Blocks.IRON_ORE, INFECTED_IRON_ORE);
        CORRUPTION.put(Blocks.DEEPSLATE_IRON_ORE, INFECTED_DEEPSLATE_IRON_ORE);
        CORRUPTION.put(Blocks.COPPER_ORE, INFECTED_COPPER_ORE);
        CORRUPTION.put(Blocks.DEEPSLATE_COPPER_ORE, INFECTED_DEEPSLATE_COPPER_ORE);
        CORRUPTION.put(Blocks.GOLD_ORE, INFECTED_GOLD_ORE);
        CORRUPTION.put(Blocks.DEEPSLATE_GOLD_ORE, INFECTED_DEEPSLATE_GOLD_ORE);
        CORRUPTION.put(Blocks.REDSTONE_ORE, INFECTED_REDSTONE_ORE);
        CORRUPTION.put(Blocks.DEEPSLATE_REDSTONE_ORE, INFECTED_DEEPSLATE_REDSTONE_ORE);
        CORRUPTION.put(Blocks.LAPIS_ORE, INFECTED_LAPIS_ORE);
        CORRUPTION.put(Blocks.DEEPSLATE_LAPIS_ORE, INFECTED_DEEPSLATE_LAPIS_ORE);
        CORRUPTION.put(Blocks.DIAMOND_ORE, INFECTED_DIAMOND_ORE);
        CORRUPTION.put(Blocks.DEEPSLATE_DIAMOND_ORE, INFECTED_DEEPSLATE_DIAMOND_ORE);
        CORRUPTION.put(Blocks.EMERALD_ORE, INFECTED_EMERALD_ORE);
        CORRUPTION.put(Blocks.DEEPSLATE_EMERALD_ORE, INFECTED_DEEPSLATE_EMERALD_ORE);
        CORRUPTION.put(Blocks.NETHER_GOLD_ORE, INFECTED_NETHER_GOLD_ORE);
        CORRUPTION.put(Blocks.NETHER_QUARTZ_ORE, INFECTED_NETHER_QUARTZ_ORE);
        CORRUPTION.put(Blocks.ANCIENT_DEBRIS, INFECTED_ANCIENT_DEBRIS);
        MirrorBuildingBlocks.registerAll();
        MirrorBuildingBlocks.registerExtra();
        MirrorBuildingBlocks.registerFinal();
        InfectedTools.register();
        VecnaSounds.register();
        FabricDefaultAttributeRegistry.register(VECNA, VecnaEntity.attributes());
        LivingEnvironment.register();
        InfectedSeagrass.register();
        SurfaceRifts.register();
        BuildMirror.register();
        OverworldInfection.register();
        HiveZones.register();
        HiveSurvival.register();
        DemoCreatures.register();
        CurseContent.register();
        MindFlayer.register();
        RuinsLore.register();
        RiftTransition.register();
        NetherIgnitionScene.register();
        IznankaTabs.register();
        ServerChunkEvents.CHUNK_LOAD.register(Iznanka::corrupt);
        ServerTickEvents.END_WORLD_TICK.register(Iznanka::atmosphere);
        ServerTickEvents.END_WORLD_TICK.register(AbandonedVillages::tick);
        ServerTickEvents.END_WORLD_TICK.register(RuinedStructures::tick);
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (stack.isOf(MEMORY_ANCHOR)) {
                if (player.isSpectator() || !world.getRegistryKey().equals(UPSIDE_DOWN)) return TypedActionResult.fail(stack);
                if (player instanceof ServerPlayerEntity sp && !revealMemory(sp)) return TypedActionResult.fail(stack);
                return TypedActionResult.success(stack,world.isClient);
            }
            if (stack.isOf(HIVE_SIGNAL)) {
                if (player.isSpectator() || !world.getRegistryKey().equals(UPSIDE_DOWN)) return TypedActionResult.fail(stack);
                if (player instanceof ServerPlayerEntity sp && !summonSignal(sp, stack)) return TypedActionResult.fail(stack);
                return TypedActionResult.success(stack, world.isClient);
            }
            if (!stack.isOf(RIFT_KEY)) return TypedActionResult.pass(stack);
            if (player.isSpectator() || player.getItemCooldownManager().isCoolingDown(RIFT_KEY))
                return TypedActionResult.fail(stack);
            if (player instanceof ServerPlayerEntity sp && !travel(sp)) return TypedActionResult.fail(stack);
            return TypedActionResult.success(stack, world.isClient);
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
            dispatcher.register(CommandManager.literal("iznanka")
                .requires(source -> source.hasPermissionLevel(2))
                .then(SettingsCommands.settings())
                .then(SettingsCommands.mirror())
                .then(RiftSite.command())
                .then(VecnaCurse.command())
                .then(MindFlayer.command())
                .then(CommandManager.literal("travel").executes(context ->
                    travel(context.getSource().getPlayerOrThrow()) ? 1 : 0))));
    }

    private static void corrupt(ServerWorld world, WorldChunk chunk) {
        if (!world.getRegistryKey().equals(UPSIDE_DOWN)) return;
        CorruptionState state = world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE, "iznanka_corruption");
        long key = chunk.getPos().toLong();
        boolean fresh = !state.contains(key);
        RuinedStructures.queue(world,chunk,fresh);
        CorruptionState buildingState = world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE, "iznanka_building_v1");
        CorruptionState extraState = world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE, "iznanka_building_v2");
        CorruptionState finalState = world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE, "iznanka_building_v3");
        CorruptionState aquaticState = world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE, "iznanka_aquatic_v1");
        if (!fresh && finalState.contains(key) && aquaticState.contains(key)) return;
        Map<Block,Block> replacements = fresh ? CORRUPTION : !buildingState.contains(key) ? MirrorBuildingBlocks.REPLACEMENTS : !extraState.contains(key) ? MirrorBuildingBlocks.NEW_REPLACEMENTS : MirrorBuildingBlocks.FINAL_REPLACEMENTS;
        if (!fresh && finalState.contains(key)) replacements = new LinkedHashMap<>();
        if (!fresh) {
            replacements = new LinkedHashMap<>(replacements);
            if (!finalState.contains(key)) {
                replacements.put(Blocks.GRASS_BLOCK, DEAD_GRASS);
                replacements.put(Blocks.DIRT, INFECTED_DIRT);
                replacements.putAll(MirrorBuildingBlocks.FINAL_REPLACEMENTS);
            }
            replacements.put(Blocks.SEAGRASS, InfectedSeagrass.SHORT);
            replacements.put(Blocks.TALL_SEAGRASS, InfectedSeagrass.TALL);
        }
        final Map<Block,Block> selected = replacements;
        // Old chunks gain missing building variants once. Only newly generated villages are damaged.
        var sections=chunk.getSectionArray();
        for (int sectionIndex=0;sectionIndex<sections.length;sectionIndex++) {
            var section=sections[sectionIndex];
            if (section.isEmpty() || !section.hasAny(b -> selected.containsKey(b.getBlock()))) continue;
            for (int y=0;y<16;y++) for (int z=0;z<16;z++) for (int x=0;x<16;x++) {
                BlockState old = section.getBlockState(x,y,z);
                Block replacement = selected.get(old.getBlock());
                if (replacement == null) continue;
                BlockState next = replacement.getDefaultState();
                for (Property<?> property : old.getProperties()) next = transfer(old, next, property);
                if (old.hasBlockEntity()) {
                    // Same vanilla entity type supports the new block; preserve inventories and cached state.
                    BlockPos pos=new BlockPos(chunk.getPos().getStartX()+x,world.getBottomY()+sectionIndex*16+y,chunk.getPos().getStartZ()+z);
                    var entity=chunk.getBlockEntity(pos);
                    section.setBlockState(x,y,z,next);
                    if (entity!=null) entity.setCachedState(next);
                } else section.setBlockState(x,y,z,next);
            }
        }
        chunk.setNeedsSaving(true);
        state.add(key);
        buildingState.add(key);
        extraState.add(key);
        boolean firstBuildings = !finalState.contains(key);
        finalState.add(key);
        aquaticState.add(key);
        if(firstBuildings || fresh) AbandonedVillages.queue(world,chunk,fresh);
    }

    private static <T extends Comparable<T>> BlockState transfer(BlockState old, BlockState next, Property<T> property) {
        if (next.contains(property) && next.get(property) != old.get(property)) {
            return next.with(property, old.get(property));
        }
        return next;
    }

    private static boolean revealMemory(ServerPlayerEntity player) {
        if (!DimensionSeal.completed(player,"answer") || !DimensionSeal.completed(player,"return_signal")) {
            player.sendMessage(Text.translatable("story.iznanka.anchor_locked"),true);
            return false;
        }
        if (player.getItemCooldownManager().isCoolingDown(MEMORY_ANCHOR)) return false;
        player.getItemCooldownManager().set(MEMORY_ANCHOR,200);
        ServerWorld world=player.getServerWorld();
        if (DimensionSeal.grant(player,"memory")) {
            world.spawnParticles(player,ParticleTypes.CRIMSON_SPORE,false,player.getX(),player.getY()+1,player.getZ(),60,2,1.5,2,0.02);
            player.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.DARKNESS,80,0));
        } else player.sendMessage(Text.translatable("story.iznanka.memory_repeat"),true);
        return true;
    }

    private static boolean summonSignal(ServerPlayerEntity player, ItemStack stack) {
        ServerWorld world = player.getServerWorld();
        if (player.getItemCooldownManager().isCoolingDown(HIVE_SIGNAL)) return false;
        if (!world.getEntitiesByClass(VecnaEntity.class, player.getBoundingBox().expand(64), VecnaEntity::isAlive).isEmpty()) {
            player.sendMessage(Text.translatable("story.iznanka.already_near"), true);
            return false;
        }
        BlockPos pos = findSafe(world, player.getBlockPos().offset(player.getHorizontalFacing(), 5));
        if (pos == null || pos.getSquaredDistance(player.getBlockPos()) < 9) {
            player.sendMessage(Text.translatable("story.iznanka.no_room"), true);
            return false;
        }
        VecnaEntity boss = VECNA.create(world);
        if (boss == null) return false;
        boss.refreshPositionAndAngles(pos.getX()+0.5,pos.getY(),pos.getZ()+0.5,player.getYaw()+180,0);
        if (!world.isSpaceEmpty(boss) || !world.spawnEntity(boss)) return false;
        boss.setHealth(boss.getMaxHealth());
        boss.setPersistent();
        boss.setTarget(player);
        if (!player.isCreative()) stack.decrement(1);
        player.getItemCooldownManager().set(HIVE_SIGNAL, 100);
        world.playSound(null, pos, SoundEvents.BLOCK_BELL_USE, SoundCategory.HOSTILE, 1.5f, 0.5f);
        player.sendMessage(Text.translatable("story.iznanka.summoned"), false);
        return true;
    }

    static boolean travel(ServerPlayerEntity player) { return RiftTransition.begin(player,false); }

    static boolean travelNow(ServerPlayerEntity player) {
        ServerWorld from = player.getServerWorld();
        RegistryKey<World> key;
        if (from.getRegistryKey().equals(World.OVERWORLD)) key = UPSIDE_DOWN;
        else if (from.getRegistryKey().equals(UPSIDE_DOWN)) key = World.OVERWORLD;
        else {
            player.sendMessage(Text.translatable("message.iznanka.wrong_dimension"), true);
            return false;
        }
        ServerWorld to = from.getServer().getWorld(key);
        if (to == null) return false;
        BlockPos origin = player.getBlockPos();
        BlockPos destination = findSafe(to, origin);
        if (destination == null) {
            player.sendMessage(Text.translatable("message.iznanka.no_safe_exit"), true);
            return false;
        }
        player.stopRiding();
        player.teleport(to, destination.getX()+0.5, destination.getY(), destination.getZ()+0.5, player.getYaw(), player.getPitch());
        player.setVelocity(0,0,0);
        player.fallDistance = 0;
        player.getItemCooldownManager().set(RIFT_KEY, 100);
        to.playSound(null, destination, SoundEvents.BLOCK_PORTAL_TRAVEL, SoundCategory.PLAYERS, 0.6f, 0.55f);
        player.sendMessage(Text.translatable(key.equals(UPSIDE_DOWN) ? "message.iznanka.enter" : "message.iznanka.exit"), true);
        if (key.equals(World.OVERWORLD) && DimensionSeal.completed(player,"answer")) DimensionSeal.grant(player,"return_signal");
        return true;
    }
    private static boolean safe(ServerWorld world, BlockPos p) {
        if (p.getY() <= world.getBottomY() || p.getY() >= world.getTopY()-1
            || !world.getWorldBorder().contains(p)) return false;
        return world.getBlockState(p).isAir() && world.getBlockState(p.up()).isAir()
            && world.getFluidState(p).isEmpty() && world.getFluidState(p.up()).isEmpty()
            && world.getBlockState(p.down()).isFullCube(world,p.down())
            && !world.getBlockState(p.down()).isOf(Blocks.MAGMA_BLOCK);
    }
    private static BlockPos findSafe(ServerWorld world, BlockPos origin) {
        for (int dy=0;dy<=12;dy++) {
            BlockPos up=origin.up(dy), down=origin.down(dy);
            if (safe(world,up)) return up;
            if (dy>0 && safe(world,down)) return down;
        }
        for (int radius=0;radius<=4;radius++) for (int dx=-radius;dx<=radius;dx++) for (int dz=-radius;dz<=radius;dz++) {
            if (Math.max(Math.abs(dx),Math.abs(dz)) != radius) continue;
            int x=origin.getX()+dx,z=origin.getZ()+dz;
            BlockPos p=new BlockPos(x,world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,x,z),z);
            if (safe(world,p)) return p;
        }
        return null;
    }
    private static void atmosphere(ServerWorld world) {
        if (!world.getRegistryKey().equals(UPSIDE_DOWN) || world.getTime()%20 != 0) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            world.spawnParticles(player, ParticleTypes.ASH, false, player.getX(), player.getY()+2, player.getZ(), 25, 7,3,7,0.015);
            world.spawnParticles(player, ParticleTypes.CRIMSON_SPORE, false, player.getX(), player.getY()+1, player.getZ(), 12, 6,2,6,0.01);

        }
    }
}

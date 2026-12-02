package io.github.horizongit228.iznanka;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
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

        FabricDefaultAttributeRegistry.register(VECNA, VecnaEntity.attributes());
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> ITEMS.values().forEach(item -> entries.add(item)));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(RIFT_KEY));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> entries.add(VECNA_EGG));
        ServerChunkEvents.CHUNK_LOAD.register(Iznanka::corrupt);
        ServerTickEvents.END_WORLD_TICK.register(Iznanka::atmosphere);
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (!stack.isOf(RIFT_KEY)) return TypedActionResult.pass(stack);
            if (player.isSpectator() || player.getItemCooldownManager().isCoolingDown(RIFT_KEY))
                return TypedActionResult.fail(stack);
            if (player instanceof ServerPlayerEntity sp && !travel(sp)) return TypedActionResult.fail(stack);
            return TypedActionResult.success(stack, world.isClient);
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
            dispatcher.register(CommandManager.literal("iznanka")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("travel").executes(context ->
                    travel(context.getSource().getPlayerOrThrow()) ? 1 : 0))));
    }

    private static void corrupt(ServerWorld world, WorldChunk chunk) {
        if (!world.getRegistryKey().equals(UPSIDE_DOWN)) return;
        CorruptionState state = world.getPersistentStateManager().getOrCreate(CorruptionState.TYPE, "iznanka_corruption");
        long key = chunk.getPos().toLong();
        if (state.contains(key)) return;
        // Only replace like-for-like full blocks and leaves. Preserve axis, distance and waterlogging.
        // No neighboring chunk loads, block entities or terrain generation changes.
        for (var section : chunk.getSectionArray()) {
            if (section.isEmpty() || !section.hasAny(b -> CORRUPTION.containsKey(b.getBlock()))) continue;
            for (int y=0;y<16;y++) for (int z=0;z<16;z++) for (int x=0;x<16;x++) {
                BlockState old = section.getBlockState(x,y,z);
                Block replacement = CORRUPTION.get(old.getBlock());
                if (replacement == null) continue;
                BlockState next = replacement.getDefaultState();
                if (replacement == DEAD_LOG && old.contains(PillarBlock.AXIS))
                    next = next.with(PillarBlock.AXIS, old.get(PillarBlock.AXIS));
                if (replacement == DEAD_LEAVES) {
                    if (old.contains(LeavesBlock.DISTANCE)) next = next.with(LeavesBlock.DISTANCE, old.get(LeavesBlock.DISTANCE));
                    if (old.contains(LeavesBlock.PERSISTENT)) next = next.with(LeavesBlock.PERSISTENT, old.get(LeavesBlock.PERSISTENT));
                    if (old.contains(LeavesBlock.WATERLOGGED)) next = next.with(LeavesBlock.WATERLOGGED, old.get(LeavesBlock.WATERLOGGED));
                }
                section.setBlockState(x,y,z,next);
            }
        }
        chunk.setNeedsSaving(true);
        state.add(key);
    }

    private static boolean travel(ServerPlayerEntity player) {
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
            if (world.getTime()%200==0 && world.getRandom().nextInt(3)==0) {
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.AMBIENT, 0.45f, 0.65f);
            }
        }
    }
}

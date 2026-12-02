package io.github.horizongit228.iznanka;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraft.entity.player.PlayerEntity;
import java.util.*;

public final class RuinsLore {
    public static final List<Item> ITEMS=new ArrayList<>();
    private static final Map<String,Item> NOTES=new LinkedHashMap<>();
    private RuinsLore(){}
    public static void register(){
        add("village");
        add("mine");
        add("stronghold");
        add("temple");
        add("mansion");
        add("ancient");
        add("ocean");
        add("trial");
        add("outpost");
        add("other");
    }
    private static void add(String kind){
        Item note=Registry.register(Registries.ITEM,Iznanka.id("ruin_"+kind+"_record"),new Item(new Item.Settings().maxCount(1)){
            @Override public TypedActionResult<ItemStack> use(World world,PlayerEntity user,Hand hand){
                if(user instanceof ServerPlayerEntity player){
                    player.sendMessage(Text.translatable("story.iznanka.ruin."+kind).formatted(Formatting.GRAY),false);
                    DimensionSeal.grant(player,"archive_"+kind);
                    long count=NOTES.keySet().stream().filter(k->DimensionSeal.completed(player,"archive_"+k)).count();
                    if(count>=5)DimensionSeal.grant(player,"archive_complete");
                }
                return TypedActionResult.success(user.getStackInHand(hand),world.isClient);
            }
        });
        ITEMS.add(note);NOTES.put(kind,note);
    }
    public static Item get(String kind){return NOTES.getOrDefault(kind,NOTES.get("other"));}
    public static String family(String id){
        if(id.startsWith("village"))return "village";
        if(id.contains("mineshaft"))return "mine";
        if(id.contains("stronghold")||id.contains("ruined_portal"))return "stronghold";
        if(id.contains("pyramid")||id.contains("jungle")||id.contains("igloo")||id.contains("swamp_hut")||id.contains("trail_ruins")||id.contains("desert_well"))return "temple";
        if(id.contains("mansion"))return "mansion";
        if(id.contains("ancient_city"))return "ancient";
        if(id.contains("ocean")||id.contains("shipwreck")||id.contains("monument")||id.contains("buried_treasure"))return "ocean";
        if(id.contains("trial_chambers"))return "trial";
        if(id.contains("outpost"))return "outpost";
        return "other";
    }
    public static Item reward(String family,boolean second){
        return switch(family){
            case "village" -> second ? Items.IRON_INGOT : Items.BREAD;
            case "mine" -> second ? Items.TORCH : Items.RAW_IRON;
            case "stronghold" -> second ? Items.OBSIDIAN : Items.ENDER_PEARL;
            case "temple" -> second ? Items.AMETHYST_SHARD : Items.GOLD_INGOT;
            case "mansion" -> second ? Items.BOOK : Items.EMERALD;
            case "ancient" -> second ? Items.AMETHYST_SHARD : Items.ECHO_SHARD;
            case "ocean" -> second ? Items.GOLD_INGOT : Items.PRISMARINE_SHARD;
            case "trial" -> second ? Items.TRIAL_KEY : Items.COPPER_INGOT;
            case "outpost" -> second ? Items.IRON_INGOT : Items.ARROW;
            case "other" -> second ? Items.AMETHYST_SHARD : Items.REDSTONE;
            default -> Items.AMETHYST_SHARD;
        };
    }
}

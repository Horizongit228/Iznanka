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
        if(id.contains("pyramid")||id.contains("jungle")||id.contains("igloo")||id.contains("swamp_hut"))return "temple";
        if(id.contains("mansion"))return "mansion";
        if(id.contains("ancient_city"))return "ancient";
        if(id.contains("ocean")||id.contains("shipwreck")||id.contains("monument")||id.contains("buried_treasure"))return "ocean";
        if(id.contains("trial_chambers"))return "trial";
        if(id.contains("outpost"))return "outpost";
        return "other";
    }
    public static Item reward(String family,boolean second){
        return switch(family){
            case "village" -> second?Items.BREAD:Items.THE VILLAGERS VANISHED TOGETHER. EVERY CLOCK STOPPED. SOMEONE KEPT RECORDING THEIR NAMES.;
            case "mine" -> second?Items.RAW_IRON:Items.ROOTS PIERCED THE ROCK FROM BELOW. THE MINERS HEARD EACH OTHER'S VOICES AFTER THE COLLAPSE.;
            case "stronghold" -> second?Items.ENDER_PEARL:Items.THE PORTAL DOES NOT LEAD HOME. THE SEAL HOLDS EVERY DOOR EXCEPT THE ONE JOINING THE TWO REFLECTIONS.;
            case "temple" -> second?Items.GOLD_INGOT:Items.THE SIGNS PREDATE VECNA. THEY DESCRIBE A MIND THAT REMEMBERS THE WORLD BEFORE THE RIFT.;
            case "mansion" -> second?Items.EMERALD:Items.WE THOUGHT WE HEARD GHOSTS. THEY REPEATED WORDS WE HAD NOT YET SPOKEN.;
            case "ancient" -> second?Items.ECHO_SHARD:Items.BENEATH THE CITY SLEEPS NOT A CREATURE BUT A NETWORK. VECNA LEARNED TO LISTEN; THE NETWORK LISTENS TO HIM TOO.;
            case "ocean" -> second?Items.PRISMARINE_SHARD:Items.THERE IS NO SILENCE BELOW. THE WATER CARRIES THE SAME SIGNAL IN EVERY DIRECTION.;
            case "trial" -> second?Items.COPPER_INGOT:Items.THE CHAMBERS WERE BUILT TO TEST WHAT CANNOT DIE. THE FINAL TRIAL REMAINED OPEN.;
            case "outpost" -> second?Items.ARROW:Items.ON THE LAST EVENING A GUARD SAW HIS SHADOW BEYOND THE WALL. IT MOVED FIRST.;
            case "other" -> second?Items.REDSTONE:Items.RIFTS ARE NOT WOUNDS IN THE WORLD. THEY ARE ITS MEMORIES. NOT ALL OF THEM BELONG TO US.;
            default -> Items.AMETHYST_SHARD;
        };
    }
}

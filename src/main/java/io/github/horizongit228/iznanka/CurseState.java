package io.github.horizongit228.iznanka;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.PersistentState;
import java.util.*;

final class CurseState extends PersistentState {
    static final Type<CurseState> TYPE=new Type<>(CurseState::new,CurseState::read,null);
    static final class Entry {
        int remaining,total,immunity,music,nightmare,nightmareSeen,lastStage;
        Entry(int total){this.total=total;remaining=total;}
    }
    private final Map<UUID,Entry> entries=new HashMap<>();
    Entry get(UUID id){return entries.get(id);}
    Entry create(UUID id,int total){var e=new Entry(total);entries.put(id,e);markDirty();return e;}
    void remove(UUID id){if(entries.remove(id)!=null)markDirty();}
    private static CurseState read(NbtCompound n,RegistryWrapper.WrapperLookup lookup){
        var state=new CurseState();
        for(String key:n.getKeys())try{
            var t=n.getCompound(key);var e=new Entry(Math.max(1,t.getInt("total")));
            e.remaining=Math.max(0,Math.min(e.total,t.getInt("remaining")));e.immunity=Math.max(0,t.getInt("immunity"));
            e.nightmareSeen=t.getInt("nightmareSeen");e.lastStage=t.getInt("lastStage");
            state.entries.put(UUID.fromString(key),e);
        }catch(IllegalArgumentException ignored){}
        return state;
    }
    @Override public NbtCompound writeNbt(NbtCompound n,RegistryWrapper.WrapperLookup lookup){
        entries.forEach((id,e)->{var t=new NbtCompound();t.putInt("total",e.total);t.putInt("remaining",e.remaining);t.putInt("immunity",e.immunity);t.putInt("nightmareSeen",e.nightmareSeen);t.putInt("lastStage",e.lastStage);n.put(id.toString(),t);});
        return n;
    }
}

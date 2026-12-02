package io.github.horizongit228.iznanka;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.PersistentState;
import java.util.*;
public final class HivePressureState extends PersistentState {
    public static final Type<HivePressureState> TYPE=new Type<>(HivePressureState::new,HivePressureState::read,null);
    private final Map<UUID,Integer> pressure=new HashMap<>();
    public int get(UUID id){return pressure.getOrDefault(id,0);}
    public void set(UUID id,int value){
        int next=Math.max(0,Math.min(100,value));
        if(next==get(id))return;
        if(next==0)pressure.remove(id);else pressure.put(id,next);
        markDirty();
    }
    private static HivePressureState read(NbtCompound nbt,RegistryWrapper.WrapperLookup lookup){
        var state=new HivePressureState();
        for(String key:nbt.getKeys())try{state.pressure.put(UUID.fromString(key),Math.max(0,Math.min(100,nbt.getInt(key))));}catch(IllegalArgumentException ignored){}
        return state;
    }
    @Override public NbtCompound writeNbt(NbtCompound nbt,RegistryWrapper.WrapperLookup lookup){
        pressure.forEach((id,value)->nbt.putInt(id.toString(),value));return nbt;
    }
}

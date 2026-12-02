package io.github.horizongit228.iznanka;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.PersistentState;
import net.minecraft.util.math.BlockPos;
import java.util.*;

final class RiftSiteIndex extends PersistentState {
    static final Type<RiftSiteIndex> TYPE=new Type<>(RiftSiteIndex::new,RiftSiteIndex::read,null);
    private final Set<Long> sites=new LinkedHashSet<>();
    void add(BlockPos p){if(sites.add(p.asLong()))markDirty();}
    void remove(BlockPos p){if(sites.remove(p.asLong()))markDirty();}
    List<BlockPos> nearest(BlockPos origin){
        var result=new ArrayList<BlockPos>();
        for(long key:sites)result.add(BlockPos.fromLong(key));
        result.sort(Comparator.comparingDouble(p->Math.pow((double)p.getX()-origin.getX(),2)+Math.pow((double)p.getZ()-origin.getZ(),2)));
        return result;
    }
    private static RiftSiteIndex read(NbtCompound nbt,RegistryWrapper.WrapperLookup lookup){
        var result=new RiftSiteIndex();
        for(long key:nbt.getLongArray("sites"))result.sites.add(key);
        return result;
    }
    @Override public NbtCompound writeNbt(NbtCompound nbt,RegistryWrapper.WrapperLookup lookup){
        nbt.putLongArray("sites",sites.stream().mapToLong(Long::longValue).toArray());return nbt;
    }
}

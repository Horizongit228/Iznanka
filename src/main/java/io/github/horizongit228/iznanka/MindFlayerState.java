package io.github.horizongit228.iznanka;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import java.util.*;

final class MindFlayerState extends PersistentState {
    static final Type<MindFlayerState> TYPE=new Type<>(MindFlayerState::new,MindFlayerState::read,null);
    BlockPos center=BlockPos.ORIGIN;
    final Set<BlockPos> nodes=new LinkedHashSet<>();
    final Set<BlockPos> cleanup=new LinkedHashSet<>();
    int remaining,total,initial,angle;
    long next;
    static MindFlayerState read(NbtCompound n,RegistryWrapper.WrapperLookup lookup){
        var s=new MindFlayerState();
        s.center=BlockPos.fromLong(n.getLong("center"));
        s.remaining=Math.max(0,n.getInt("remaining"));s.total=Math.max(1,n.getInt("total"));
        s.initial=Math.max(0,n.getInt("initial"));s.angle=n.getInt("angle");s.next=n.getLong("next");
        for(long p:n.getLongArray("nodes"))s.nodes.add(BlockPos.fromLong(p));
        for(long p:n.getLongArray("cleanup"))s.cleanup.add(BlockPos.fromLong(p));
        return s;
    }
    @Override public NbtCompound writeNbt(NbtCompound n,RegistryWrapper.WrapperLookup lookup){
        n.putLong("center",center.asLong());n.putInt("remaining",remaining);n.putInt("total",total);
        n.putInt("initial",initial);n.putInt("angle",angle);n.putLong("next",next);
        n.putLongArray("nodes",nodes.stream().mapToLong(BlockPos::asLong).toArray());
        n.putLongArray("cleanup",cleanup.stream().mapToLong(BlockPos::asLong).toArray());return n;
    }
}

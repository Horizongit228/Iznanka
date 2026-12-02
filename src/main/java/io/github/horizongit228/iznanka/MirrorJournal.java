package io.github.horizongit228.iznanka;

import net.minecraft.block.BlockState;
import net.minecraft.nbt.*;
import net.minecraft.registry.*;
import net.minecraft.util.math.*;
import net.minecraft.world.PersistentState;
import java.util.*;

public final class MirrorJournal extends PersistentState {
    public static final Type<MirrorJournal> TYPE=new Type<>(MirrorJournal::new,MirrorJournal::read,null);
    public static final int MAX_PENDING=500000;
    private final Map<Long,LinkedHashMap<Long,BlockState>> chunks=new LinkedHashMap<>();
    private int size;
    public int size(){return size;}
    public boolean put(BlockPos pos,BlockState state){
        long chunk=new ChunkPos(pos).toLong(),key=pos.asLong();
        var map=chunks.get(chunk);
        if(map==null||!map.containsKey(key)){
            if(size>=MAX_PENDING)return false;
            size++;
        }
        chunks.computeIfAbsent(chunk,k->new LinkedHashMap<>()).put(key,state);markDirty();return true;
    }
    public LinkedHashMap<Long,BlockState> get(long chunk){return chunks.get(chunk);}
    public void remove(long chunk,long pos){
        var m=chunks.get(chunk);
        if(m!=null&&m.remove(pos)!=null){size--;markDirty();if(m.isEmpty())chunks.remove(chunk);}
    }
    private static MirrorJournal read(NbtCompound nbt,RegistryWrapper.WrapperLookup lookup){
        var result=new MirrorJournal();
        NbtList list=nbt.getList("edits",10);
        for(int i=0;i<list.size();i++){
            var entry=list.getCompound(i);
            result.put(BlockPos.fromLong(entry.getLong("pos")),NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(),entry.getCompound("state")));
        }
        return result;
    }
    @Override public NbtCompound writeNbt(NbtCompound nbt,RegistryWrapper.WrapperLookup lookup){
        var list=new NbtList();
        for(var map:chunks.values())for(var entry:map.entrySet()){
            var tag=new NbtCompound();tag.putLong("pos",entry.getKey());tag.put("state",NbtHelper.fromBlockState(entry.getValue()));list.add(tag);
        }
        nbt.put("edits",list);return nbt;
    }
}

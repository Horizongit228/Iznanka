package io.github.horizongit228.iznanka;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.PersistentState;

public final class CorruptionState extends PersistentState {
    public static final Type<CorruptionState> TYPE = new Type<>(CorruptionState::new, CorruptionState::read, null);
    private final LongOpenHashSet done = new LongOpenHashSet();
    public boolean contains(long key) { return done.contains(key); }
    public void add(long key) { if (done.add(key)) markDirty(); }
    private static CorruptionState read(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        CorruptionState result = new CorruptionState();
        for (long key : nbt.getLongArray("chunks")) result.done.add(key);
        return result;
    }
    @Override public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putLongArray("chunks",done.toLongArray());
        return nbt;
    }
}

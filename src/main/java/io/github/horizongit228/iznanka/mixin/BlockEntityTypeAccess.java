package io.github.horizongit228.iznanka.mixin;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Set;
@Mixin(BlockEntityType.class)
public interface BlockEntityTypeAccess {
    @Accessor("blocks") Set<Block> iznanka$getBlocks();
    @Mutable @Accessor("blocks") void iznanka$setBlocks(Set<Block> blocks);
}

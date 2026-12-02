package io.github.horizongit228.iznanka.mixin;
import io.github.horizongit228.iznanka.InfectedMobVisuals;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(TextureManager.class)
public abstract class InfectedMobTextureMixin {
    @ModifyVariable(method="getTexture(Lnet/minecraft/util/Identifier;)Lnet/minecraft/client/texture/AbstractTexture;",at=@At("HEAD"),argsOnly=true)
    private Identifier iznanka$infectedTexture(Identifier original){
        return InfectedMobVisuals.choose(original);
    }
}

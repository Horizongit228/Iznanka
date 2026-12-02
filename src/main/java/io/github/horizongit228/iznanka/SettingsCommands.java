package io.github.horizongit228.iznanka;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.command.*;
import net.minecraft.text.Text;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.util.math.BlockPos;

public final class SettingsCommands {
    private SettingsCommands(){}
    public static LiteralArgumentBuilder<ServerCommandSource> settings(){
        var root=CommandManager.literal("settings").executes(c->{
            for(var o:IznankaSettings.SERVER)c.getSource().sendFeedback(()->Text.literal(o.name()+" = "+IznankaSettings.GAME.get(o.name())),false);
            return 1;
        });
        root.then(CommandManager.literal("reload").executes(c->{IznankaSettings.GAME.load();c.getSource().sendFeedback(()->Text.translatable("config.iznanka.reloaded"),false);return 1;}));
        for(var o:IznankaSettings.SERVER)root.then(CommandManager.literal(o.name())
            .executes(c->{c.getSource().sendFeedback(()->Text.literal(o.name()+" = "+IznankaSettings.GAME.get(o.name())),false);return 1;})
            .then(CommandManager.argument("value",IntegerArgumentType.integer(o.min(),o.max())).executes(c->{
                int value=IntegerArgumentType.getInteger(c,"value");
                IznankaSettings.GAME.set(o.name(),value);
                c.getSource().sendFeedback(()->Text.literal(o.name()+" = "+value),true);return 1;
            })));
        return root;
    }
    public static LiteralArgumentBuilder<ServerCommandSource> mirror(){
        return CommandManager.literal("mirror").then(CommandManager.literal("copy")
            .then(CommandManager.argument("from",BlockPosArgumentType.blockPos()).then(CommandManager.argument("to",BlockPosArgumentType.blockPos())
                .executes(c->{
                    var source=c.getSource();
                    int result=BuildMirror.snapshot(source.getWorld(),BlockPosArgumentType.getBlockPos(c,"from"),BlockPosArgumentType.getBlockPos(c,"to"));
                    if(result<0){source.sendError(Text.translatable("mirror.iznanka.invalid"));return 0;}
                    source.sendFeedback(()->Text.translatable("mirror.iznanka.queued",result),true);return result;
                }))));
    }
}

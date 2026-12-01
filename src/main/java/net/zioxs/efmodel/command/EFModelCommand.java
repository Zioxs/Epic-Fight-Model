package net.zioxs.efmodel.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.zioxs.efmodel.model.ModelPreset;
import net.zioxs.efmodel.model.ModelRegistry;
import net.zioxs.efmodel.server.ServerModelData;

import java.util.Collection;

public class EFModelCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("efmodel")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("player")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("model_id", StringArgumentType.string())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(ModelRegistry.getAll().stream().map(ModelPreset::getId).toList(), builder))
                                        .executes(context -> setPlayerModel(context, EntityArgument.getPlayers(context, "targets"), StringArgumentType.getString(context, "model_id")))
                                )
                        )
                )
                .then(Commands.literal("npc")
                        .then(Commands.argument("targets", EntityArgument.entities())
                                .then(Commands.argument("model_id", StringArgumentType.string())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(ModelRegistry.getAll().stream().map(ModelPreset::getId).toList(), builder))
                                        .executes(context -> setEntityModel(context, EntityArgument.getEntities(context, "targets"), StringArgumentType.getString(context, "model_id")))
                                )
                        )
                )
        );
    }

    private static int setPlayerModel(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> players, String modelId) {
        boolean found = ModelRegistry.getAll().stream().anyMatch(p -> p.getId().equals(modelId));
        if (!found) {
            context.getSource().sendFailure(Component.literal("Unknown model ID: " + modelId));
            return 0;
        }

        for (ServerPlayer player : players) {
            ServerModelData.setPlayerModel(player, modelId);
        }

        if (players.size() == 1) {
            context.getSource().sendSuccess(() -> Component.literal("Set model of " + players.iterator().next().getDisplayName().getString() + " to " + modelId), true);
        } else {
            context.getSource().sendSuccess(() -> Component.literal("Set model of " + players.size() + " players to " + modelId), true);
        }

        return players.size();
    }

    private static int setEntityModel(CommandContext<CommandSourceStack> context, Collection<? extends net.minecraft.world.entity.Entity> entities, String modelId) {
        boolean found = ModelRegistry.getAll().stream().anyMatch(p -> p.getId().equals(modelId));
        if (!found) {
            context.getSource().sendFailure(Component.literal("Unknown model ID: " + modelId));
            return 0;
        }

        for (net.minecraft.world.entity.Entity entity : entities) {
            ServerModelData.setModel(entity, modelId);
        }

        if (entities.size() == 1) {
            context.getSource().sendSuccess(() -> Component.literal("Set model of " + entities.iterator().next().getDisplayName().getString() + " to " + modelId), true);
        } else {
            context.getSource().sendSuccess(() -> Component.literal("Set model of " + entities.size() + " entities to " + modelId), true);
        }

        return entities.size();
    }
}

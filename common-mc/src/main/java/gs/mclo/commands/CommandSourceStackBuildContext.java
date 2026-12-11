package gs.mclo.commands;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import gs.mclo.components.MinecraftComponent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.permissions.PermissionProviderCheck;

import java.util.function.Predicate;

/**
 * Commands on the server go through vanilla's command boxes, which only accept vanilla requirements,
 * argument types and suggestion providers.
 */
public class CommandSourceStackBuildContext extends BuildContext<CommandSourceStack, MinecraftComponent> {
    public CommandSourceStackBuildContext(CommandEnvironment environment) {
        super(environment);
    }

    @Override
    public ICommandSourceAccessor<MinecraftComponent> mapSource(CommandSourceStack source) {
        return new CommandSourceStackAccessor(source);
    }

    @Override
    public Predicate<CommandSourceStack> requirement(Permission permission) {
        return new PermissionProviderCheck<>(new MinecraftPermissionCheck(permission));
    }

    @Override
    public ArgumentType<String> wordArgument() {
        return StringArgument.word();
    }

    @Override
    public ArgumentType<String> greedyStringArgument() {
        return StringArgument.greedyString();
    }

    @Override
    public SuggestionProvider<CommandSourceStack> suggestions(Suggester suggester) {
        return SuggestionProviders.serverOnly((server, context, builder) -> suggester.suggest(
                builder,
                () -> LogDirectory.getVanillaLogDirectories(server.getServerDirectory())
        ));
    }
}

package gs.mclo.commands;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import gs.mclo.components.IComponent;

import java.util.function.Predicate;

/**
 * A context for building commands.
 *
 * @param <T> Type of the "command source".
 * @param <ComponentType> Type of the components used in this context.
 */
public abstract class BuildContext<T, ComponentType extends IComponent<ComponentType, ?, ?>> {
    /**
     * The environment in which the command is being built.
     */
    public final CommandEnvironment environment;

    /**
     * Constructs a new build context.
     * @param environment The environment in which the command is being built.
     */
    public BuildContext(CommandEnvironment environment) {
        this.environment = environment;
    }

    /**
     * Maps a command source to a command source accessor.
     * @param source The command source to map.
     * @return A command source accessor.
     */
    public abstract ICommandSourceAccessor<ComponentType> mapSource(T source);

    /**
     * Creates the requirement for a command node that needs a permission.
     * @param permission The required permission.
     * @return A predicate checking whether a command source has the permission.
     */
    public Predicate<T> requirement(Permission permission) {
        return source -> mapSource(source).hasPermission(permission);
    }

    /**
     * @return An argument type for a single word.
     */
    public ArgumentType<String> wordArgument() {
        return StringArgumentType.word();
    }

    /**
     * @return An argument type for the rest of the input.
     */
    public ArgumentType<String> greedyStringArgument() {
        return StringArgumentType.greedyString();
    }

    /**
     * Creates a suggestion provider for a command argument.
     * @param suggester The suggestions to provide.
     * @return A suggestion provider.
     */
    public SuggestionProvider<T> suggestions(Suggester suggester) {
        return (context, builder) -> suggester.suggest(builder, () -> mapSource(context.getSource()).getLogDirectories());
    }

    /**
     * Are click events with client commands supported in this context?
     * older Forge and NeoForge versions did not support this.
     * @return True if click events are supported, false otherwise.
     */
    public boolean supportsClientCommandClickEvents() {
        return true;
    }
}

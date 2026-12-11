package gs.mclo.commands;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import gs.mclo.components.MinecraftComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;

import java.util.concurrent.CompletableFuture;

public class ClientCommandSourceStackBuildContext extends CommandSourceStackBuildContext {
    public ClientCommandSourceStackBuildContext() {
        super(CommandEnvironment.CLIENT);
    }

    @Override
    public ICommandSourceAccessor<MinecraftComponent> mapSource(CommandSourceStack source) {
        return new ClientCommandSourceStackAccessor(source);
    }

    @Override
    public SuggestionProvider<CommandSourceStack> suggestions(Suggester suggester) {
        return new ClientSuggestion(suggester).toBrigadier();
    }

    /**
     * Suggestions that are generated on the client. Client commands are never sent to the server, so the type
     * of this suggestion isn't registered. It must not be {@link net.minecraft.commands.suggestions.AskServer},
     * because client commands can't ask the server for suggestions.
     *
     * @param suggester The suggestions to provide.
     */
    private record ClientSuggestion(Suggester suggester) implements SerializableCustomSuggestion {
        @Override
        public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
            return suggester.suggest(
                    builder,
                    () -> LogDirectory.getVanillaLogDirectories(Minecraft.getInstance().gameDirectory.toPath())
            );
        }

        @Override
        public Type<ClientSuggestion> type() {
            return SerializableCustomSuggestion.singletonType(this);
        }
    }
}

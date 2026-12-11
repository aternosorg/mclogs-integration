package gs.mclo.commands;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * Platform-agnostic suggestions for a command argument, turned into a suggestion provider by
 * {@link BuildContext#suggestions(Suggester)}.
 */
@FunctionalInterface
public interface Suggester {
    /**
     * Adds suggestions to the builder.
     * @param builder The suggestions builder.
     * @param logDirectories The log directories of the command source.
     * @return The suggestions.
     */
    CompletableFuture<Suggestions> suggest(SuggestionsBuilder builder, Supplier<Collection<LogDirectory>> logDirectories);
}

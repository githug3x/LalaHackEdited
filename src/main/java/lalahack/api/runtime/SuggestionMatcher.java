package lalahack.api.runtime;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Stream;

public final class SuggestionMatcher {
   public static CompletableFuture<Suggestions> suggestMatching(Stream<String> candidates, SuggestionsBuilder builder) {
      return suggestMatching(candidates.toList(), builder);
   }

   public static CompletableFuture<Suggestions> suggestMatching(Iterable<String> candidates, SuggestionsBuilder builder) {
      return suggestMatching(candidates, Function.identity(), builder);
   }

   public static <T> CompletableFuture<Suggestions> suggestMatching(Iterable<T> candidates, Function<? super T, String> name, SuggestionsBuilder builder) {
      String remaining = builder.getRemainingLowerCase();
      for (T candidate : candidates) {
         String suggestion = name.apply(candidate).toLowerCase(Locale.ROOT);
         if (suggestion.equals(remaining)) {
            builder.suggest(suggestion);
            return builder.buildFuture();
         }
      }
      for (T candidate : candidates) {
         String suggestion = name.apply(candidate).toLowerCase(Locale.ROOT);
         if (suggestion.contains(remaining)) {
            builder.suggest(suggestion);
         }
      }
      return builder.buildFuture();
   }
}

package tool;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public final class Rand {
    public static <T> Optional<T> pickRandom(List<T> items) {
        if (items == null || items.isEmpty()) {
            return Optional.empty();
        }
        int index = ThreadLocalRandom.current().nextInt(items.size());
        return Optional.ofNullable(items.get(index));
    }
}

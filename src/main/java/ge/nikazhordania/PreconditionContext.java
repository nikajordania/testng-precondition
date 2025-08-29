package ge.nikazhordania;

import java.util.HashMap;
import java.util.Map;

public class PreconditionContext {
    private static final ThreadLocal<Map<Class<?>, Object>> storage = ThreadLocal.withInitial(HashMap::new);

    public static void put(Class<?> clazz, Object instance) {
        storage.get().put(clazz, instance);
    }

    public static <T> T get(Class<T> clazz) {
        return clazz.cast(storage.get().get(clazz));
    }

    public static <T> void clear(Class<T> clazz) {
        storage.get().remove(clazz);
    }
}

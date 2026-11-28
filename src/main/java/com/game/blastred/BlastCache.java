package com.game.blastred;

public final class BlastCache {
    private static final ThreadLocal<Boolean> CURRENT = ThreadLocal.withInitial(() -> false);

    private BlastCache() {}

    public static void push(boolean hasBlast) { CURRENT.set(hasBlast); }
    public static boolean get() { return CURRENT.get(); }
    public static void clear() { CURRENT.set(false); }
}

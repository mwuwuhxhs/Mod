package dev.mwuwuhxhs.visualcosmetics;

public final class CosmeticSelection {
    public enum Cape { NONE, BLACK, WHITE }
    public enum Wings { NONE, BLACK, WHITE }
    public enum Headwear { NONE, STRAW_HAT, ROYAL_CROWN, DEVIL_HORNS }
    public enum Mask { NONE, BLACK, WHITE, RED }

    public static Cape cape = Cape.NONE;
    public static Wings wings = Wings.NONE;
    public static Headwear headwear = Headwear.NONE;
    public static Mask mask = Mask.NONE;
    public static boolean jumpCircle = true;
    public static boolean aura = false;

    private CosmeticSelection() {}

    public static void load() { CosmeticStore.load(); }
    public static void save() { CosmeticStore.save(); }

    public static Cape next(Cape current) {
        Cape[] values = Cape.values();
        return values[(current.ordinal() + 1) % values.length];
    }
    public static Wings next(Wings current) {
        Wings[] values = Wings.values();
        return values[(current.ordinal() + 1) % values.length];
    }
    public static Mask next(Mask current) {
        Mask[] values = Mask.values();
        return values[(current.ordinal() + 1) % values.length];
    }
    public static Headwear next(Headwear current) {
        Headwear[] values = Headwear.values();
        return values[(current.ordinal() + 1) % values.length];
    }
}

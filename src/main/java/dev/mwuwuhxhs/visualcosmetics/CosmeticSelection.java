package dev.mwuwuhxhs.visualcosmetics;

public final class CosmeticSelection {
    public enum Cape { NONE, BLACK, WHITE }
    public enum Wings { NONE, BLACK, WHITE }
    public enum Headwear { NONE, STRAW_HAT, ROYAL_CROWN, DEVIL_HORNS }
    public enum Mask { NONE, BLACK, WHITE, RED }
    public enum Color {
        CYAN("Голубой", 0xFF73E9FF), BLUE("Синий", 0xFF397BFF), PURPLE("Фиолетовый", 0xFFB05CFF),
        PINK("Розовый", 0xFFFF65B8), RED("Красный", 0xFFFF4545), ORANGE("Оранжевый", 0xFFFF9A35),
        YELLOW("Жёлтый", 0xFFFFE45C), GREEN("Зелёный", 0xFF55E68A), WHITE("Белый", 0xFFF4F7FF);
        public final String label;
        public final int argb;
        Color(String label, int argb) { this.label = label; this.argb = argb; }
    }

    public static Cape cape = Cape.NONE;
    public static Wings wings = Wings.NONE;
    public static Headwear headwear = Headwear.NONE;
    public static Mask mask = Mask.NONE;
    public static boolean jumpCircle = true;
    public static boolean aura = false;
    public static Color jumpCircleColor = Color.CYAN;
    public static Color auraColor = Color.CYAN;
    public static int hudTitleX = 8, hudTitleY = 8;
    public static int hudCosmeticsX = 8, hudCosmeticsY = 30;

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
    public static Color next(Color current) {
        Color[] values = Color.values();
        return values[(current.ordinal() + 1) % values.length];
    }
    public static Headwear next(Headwear current) {
        Headwear[] values = Headwear.values();
        return values[(current.ordinal() + 1) % values.length];
    }
}

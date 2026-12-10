package freehold.marketplace.domain;

public enum GoodsSubcategory {

    SLJIVOVICA(GoodsCategory.RAKIJA),
    LOZOVACA(GoodsCategory.RAKIJA),
    DUNJEVACA(GoodsCategory.RAKIJA),
    KAJSIJEVACA(GoodsCategory.RAKIJA),
    VILJAMOVKA(GoodsCategory.RAKIJA),
    KLEKOVACA(GoodsCategory.RAKIJA),

    APPLE_JUICE(GoodsCategory.JUICE),
    PEAR_JUICE(GoodsCategory.JUICE),
    RASPBERRY_JUICE(GoodsCategory.JUICE),
    SOUR_CHERRY_JUICE(GoodsCategory.JUICE),

    AJVAR(GoodsCategory.PRESERVE),
    PINDJUR(GoodsCategory.PRESERVE),
    LJUTENICA(GoodsCategory.PRESERVE),
    SLATKO(GoodsCategory.PRESERVE),
    PEKMEZ(GoodsCategory.PRESERVE),

    KAJMAK(GoodsCategory.DAIRY),
    PRLJO(GoodsCategory.DAIRY),
    ZLATIBORSKI_SIR(GoodsCategory.DAIRY),

    UZICKA_PRSUTA(GoodsCategory.MEAT),
    SREMSKA_KOBASICA(GoodsCategory.MEAT),
    DIMLJENO_MESO(GoodsCategory.MEAT),
    SUDZUK(GoodsCategory.MEAT),

    LIPOV_MED(GoodsCategory.HONEY),
    BAGREMOV_MED(GoodsCategory.HONEY),
    LIVADSKI_MED(GoodsCategory.HONEY),

    PLUMS(GoodsCategory.FRUIT),
    RASPBERRIES(GoodsCategory.FRUIT),
    QUINCE(GoodsCategory.FRUIT),
    APPLES(GoodsCategory.FRUIT),
    WALNUTS(GoodsCategory.FRUIT),

    PEPPERS(GoodsCategory.VEGETABLE),
    TOMATOES(GoodsCategory.VEGETABLE),
    CUCUMBERS(GoodsCategory.VEGETABLE),
    POTATOES(GoodsCategory.VEGETABLE);

    private final GoodsCategory category;

    GoodsSubcategory(GoodsCategory category) {
        this.category = category;
    }

    public GoodsCategory getCategory() {
        return category;
    }
}

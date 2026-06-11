package org.example.webfinalwork.common;

public final class ShopItemTypes {

    private ShopItemTypes() {
    }

    public static final String AVATAR_FRAME = "AVATAR_FRAME";
    public static final String BADGE = "BADGE";
    public static final String COUPON = "COUPON";
    public static final String GENERIC = "GENERIC";

    public static String label(String type) {
        if (type == null) {
            return "道具";
        }
        return switch (type) {
            case AVATAR_FRAME -> "头像框";
            case BADGE -> "徽章";
            case COUPON -> "优惠券";
            default -> "道具";
        };
    }
}

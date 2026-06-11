package org.example.webfinalwork.support;

/** 消息通知类型：展示标签与样式 */
public final class NotificationType {

    private NotificationType() {
    }

    public static String label(String type) {
        if (type == null) {
            return "系统";
        }
        return switch (type) {
            case "REPLY" -> "回复";
            case "MENTION" -> "@提及";
            case "REWARD" -> "悬赏";
            case "AUDIT_REJECT" -> "审核驳回";
            case "ACCOUNT_BANNED" -> "账号封禁";
            case "ACCOUNT_UNBANNED" -> "账号解禁";
            case "BOARD_BANNED" -> "板块封禁";
            case "BOARD_UNBANNED" -> "板块解封";
            case "APPEAL_APPROVED" -> "申诉通过";
            case "APPEAL_REJECTED" -> "申诉驳回";
            case "BOARD_BAN_APPEAL_APPROVED" -> "板块申诉通过";
            case "BOARD_BAN_APPEAL_REJECTED" -> "板块申诉驳回";
            case "BOARD_OWNER_APPOINTED" -> "版主任命";
            case "BOARD_OWNER_REMOVED" -> "版主调整";
            default -> "系统";
        };
    }

    public static String cssClass(String type) {
        if (type == null) {
            return "type-system";
        }
        return switch (type) {
            case "REPLY" -> "type-reply";
            case "MENTION" -> "type-mention";
            case "REWARD" -> "type-reward";
            case "AUDIT_REJECT", "APPEAL_REJECTED", "BOARD_BAN_APPEAL_REJECTED" -> "type-audit-reject";
            case "ACCOUNT_BANNED", "BOARD_BANNED" -> "type-account-banned";
            case "ACCOUNT_UNBANNED", "BOARD_UNBANNED", "APPEAL_APPROVED", "BOARD_BAN_APPEAL_APPROVED",
                 "BOARD_OWNER_APPOINTED" -> "type-account-unbanned";
            case "BOARD_OWNER_REMOVED" -> "type-audit-reject";
            default -> "type-system";
        };
    }
}

/**
 * 封禁用户只读：保留交互按钮，点击时弹窗提示。
 */
window.BBS_BAN_MESSAGE = window.BBS_BAN_MESSAGE || '你的账号已经被封禁，无法进行此操作';
window.BBS_BOARD_BAN_MESSAGE = window.BBS_BOARD_BAN_MESSAGE || '你已被本板块封禁，无法在本板块进行此操作';

function guardBannedAction() {
    if (window.BBS_USER_BANNED) {
        alert(window.BBS_BAN_MESSAGE);
        return false;
    }
    if (window.BBS_BOARD_BAN_ACTIVE) {
        alert(window.BBS_BOARD_BAN_MESSAGE);
        return false;
    }
    return true;
}

package cn.weirdsky.jx3.jjcbot.enums;

import cn.hutool.core.util.StrUtil;

public enum QQRole {
    MEMBER("member", 1),
    ADMIN("admin", 2),
    OWNER("owner", 4);

    private final String role;
    private final int perm;

    QQRole(String role, int perm) {
        this.role = role;
        this.perm = perm;
    }

    public static int getPermission(String role) {
        QQRole[] qqRoles = QQRole.values();
        for (QQRole qqRole : qqRoles) {
            if (StrUtil.equals(qqRole.role, role)) {
                return qqRole.perm;
            }
        }
        return 0;
    }
}

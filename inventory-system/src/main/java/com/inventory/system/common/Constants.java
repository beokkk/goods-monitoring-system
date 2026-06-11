package com.inventory.system.common;

public class Constants {

    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    public static final Integer STATUS_NORMAL = 1;
    public static final Integer STATUS_EXPIRING = 2;
    public static final Integer STATUS_EXPIRED = 3;
    public static final Integer STATUS_USED_UP = 4;
    public static final Integer STATUS_DISCARDED = 5;

    public static final Integer REMIND_TYPE_EXPIRING = 1;
    public static final Integer REMIND_TYPE_EXPIRED = 2;

    public static final Integer USER_STATUS_ENABLED = 1;
    public static final Integer USER_STATUS_DISABLED = 0;

    public static final Integer MAX_LOGIN_FAIL_COUNT = 5;
    public static final Long LOCK_TIME_MINUTES = 10L;

    public static final String REDIS_TOKEN_PREFIX = "token:";
    public static final String REDIS_LOGIN_FAIL_PREFIX = "login_fail:";
    public static final String REDIS_REPEAT_PREFIX = "repeat:";

    public static final Long TOKEN_EXPIRATION = 86400000L;
}

package ru.kraser.job_parser.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Constant {

    // URL
    public static final String ROOT_URL = "/";
    public static final String REGISTER_URL = "/register";
    public static final String LOGIN_URL = "/login";
    public static final String LOGOUT_URL = "/logout";
    public static final String ERROR_URL = "/error";

    public static final String ADMIN_URL = "/admin";
    public static final String USER_LIST_URL = "/users";

    public static final String USER_URL = "/user";
    public static final String SUBSCRIPTIONS_URL = "/subscriptions";

    // VIEW
    public static final String INDEX_VIEW = "index";
    public static final String REGISTER_VIEW = "register";
    public static final String LOGIN_VIEW = "login";
    public static final String ERROR_VIEW = "error";

    // ATTRIBUTE
    public static final String CREATE_USER_ATTRIBUTE = "createUserDto";

    // PREFIX
    public static final String ROLE_PREFIX = "ROLE_";
}

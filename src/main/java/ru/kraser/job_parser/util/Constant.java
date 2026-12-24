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
    public static final String CREATE_URL = "/create";

    public static final String ADMIN_URL = "/admin";
    public static final String USER_LIST_URL = "/users";

    public static final String USER_URL = "/user";
    public static final String SUBSCRIPTIONS_URL = "/subscriptions";

    public static final String PROFILE_EDIT_URL = "/profile/edit";
    public static final String CHANGE_PASSWORD_URL = "/profile/change-password";

    // VIEW
    public static final String INDEX_VIEW = "index";
    public static final String REGISTER_VIEW = "register";
    public static final String LOGIN_VIEW = "login";
    public static final String ERROR_VIEW = "error";
    public static final String PROFILE_EDIT_VIEW = "user/profile-edit";
    public static final String CHANGE_PASSWORD_VIEW = "user/change-password";

    // ATTRIBUTE
    public static final String CREATE_USER_ATTRIBUTE = "createUserDto";
    public static final String UPDATE_USER_ATTRIBUTE = "updateUserDto";
    public static final String CHANGE_USER_PASSWORD_ATTRIBUTE = "changeUserPasswordDto";

    // PREFIX
    public static final String ROLE_PREFIX = "ROLE_";
}

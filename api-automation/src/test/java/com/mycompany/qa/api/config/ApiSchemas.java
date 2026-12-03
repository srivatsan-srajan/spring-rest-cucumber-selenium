package com.mycompany.qa.api.config;

public final class ApiSchemas {

    private ApiSchemas() {
    }

    public static final String USERS_LIST =
            "contract/schema/users-list-schema.json";

    public static final String SINGLE_USER =
            "contract/schema/single-user-schema.json";

    public static final String CREATE_USER_REQUEST =
            "contract/schema/create-user-request-schema.json";

    public static final String CREATE_USER =
            "contract/schema/create-user-schema.json";

    public static final String LOGIN_SUCCESS =
            "contract/schema/login-success-schema.json";

    public static final String LOGIN_ERROR =
            "contract/schema/login-error-schema.json";
}
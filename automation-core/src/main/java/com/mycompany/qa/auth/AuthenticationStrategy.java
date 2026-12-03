package com.mycompany.qa.auth;

public interface AuthenticationStrategy<C> {
    void apply(C context);
}
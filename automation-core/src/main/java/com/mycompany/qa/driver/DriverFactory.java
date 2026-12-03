package com.mycompany.qa.driver;

public interface DriverFactory<T, O> {
    T createDriver(O options);
}
package com.banking.model;

public interface AccountOperations {

    boolean deposit(double amount);

    boolean withdraw(double amount);

    double getBalance();
}
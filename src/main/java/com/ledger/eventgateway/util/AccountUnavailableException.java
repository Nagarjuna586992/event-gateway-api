package com.ledger.eventgateway.util;

public class AccountUnavailableException extends RuntimeException {
    public AccountUnavailableException(String message) { super(message); }
}
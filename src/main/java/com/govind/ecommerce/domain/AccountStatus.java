package com.govind.ecommerce.domain;

public enum AccountStatus {
    PENDING_VERIFICATION,  //Account created but not verified
    ACTIVE, //Acc is active and good standing
    SUSPENDED, //temp suspended due to violations
    DEACTIVATED, //user may have deactivated
    BANNED, //banned due to severe violations
    CLOSED  //user permanently closed teh account
}

package com.codebuddy.rules.model;

public enum RuleAction {
    NO_ACTION,
    IMMEDIATE_EXECUTION,
    HOLD_FOR_REVIEW,
    NOTIFY_ONLY,
    PASS_THRU,
    OVER_WRITE_BLOCK,
    OVER_WRITE_ALERT,
    OVER_WRITE_PASSTHRU;
}

package com.codebuddy.rules.model;

import lombok.Data;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@ToString
public class RulePayload<T> {
    private Boolean hasExceptionDateConditions;
    private T payload;
    private RuleAction finalDecision = RuleAction.NO_ACTION;
    private List<TriggeredRule> rulesTriggered = new ArrayList<>();

    private RulePayload() {}
    public RulePayload(T payload) {
        this.payload = payload;
    }
    public RulePayload(T payload, Boolean hasExceptionDateConditions) {
        this.payload = payload;
        this.hasExceptionDateConditions = hasExceptionDateConditions;
    }
}

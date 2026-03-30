package com.codebuddy.rules.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serializable;

@Data
@ToString
@EqualsAndHashCode
public class TriggeredRule implements Serializable {
    private static final long serialVersionUID = 10L;

    private String ruleId;
    private String version;
    private TriggerdRuleType type;

    public TriggeredRule(String ruleId, String version) {
        this.type = TriggerdRuleType.DEFAULT;
        this.ruleId = ruleId;
        this.version = version;
    }
}

package com.codebuddy.rules.model;

import lombok.Data;

@Data
public class RuleDataCell {
    private String key;
    private Operator operator;
    private Object value;
    private boolean caseSensitive = false;
}

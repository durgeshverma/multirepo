package com.codebuddy.rules.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
@AllArgsConstructor
public class RuleGroupProperty {
    private Map<String, String> ruleGroupMap;
}

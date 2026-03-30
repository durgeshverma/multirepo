package com.codebuddy.rules.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;
import java.util.Properties;

@Data
@AllArgsConstructor
public class RuleKeyDataProperty {
    private Map<String, String> ruleKeyDataPropMap;
    private Properties ruleKeyDataProp;
}

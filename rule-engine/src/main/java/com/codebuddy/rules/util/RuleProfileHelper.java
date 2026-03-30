package com.codebuddy.rules.util;

import com.codebuddy.rules.model.*;
import com.codebuddy.rules.transformer.RuleDRLFormatHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Slf4j
public class RuleProfileHelper {

    public static String toJson(RuleProfile ruleProfile) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.writer().writeValueAsString(ruleProfile);
    }

    public static RuleProfile toRuleProfile(String json) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.reader().readValue(json);
    }

    public static List<Rule> getDrlFormatRules (RuleProfile rulePofile, RuleKeyDataProperty ruleKeyDataProperty) {
        Map<String, String> ruleKeyDataPropMap = ruleKeyDataProperty.getRuleKeyDataPropMap();
        return RuleDRLFormatHelper.createRulesNew(rulePofile.getRules(), ruleKeyDataPropMap, ruleKeyDataPropMap,
                ruleKeyDataPropMap.get("multi_value_separator"));
    }

    public static List<Rule> getDrlFormatRules(List<RuleDataRecord> ruleDataRecords,
                                               RuleKeyDataProperty ruleKeyDataProperty,
                                               RuleGroupProperty ruleGroupProperty) {
        Map<String, String> ruleKeyDataPropMap = ruleKeyDataProperty.getRuleKeyDataPropMap();
        Map<String, String> ruleGroupPropMap = ruleGroupProperty.getRuleGroupMap();
        return RuleDRLFormatHelper.createRulesNew(ruleDataRecords, ruleKeyDataPropMap, ruleGroupPropMap,
                ruleKeyDataPropMap.get("multi_value_separator"));
    }
}

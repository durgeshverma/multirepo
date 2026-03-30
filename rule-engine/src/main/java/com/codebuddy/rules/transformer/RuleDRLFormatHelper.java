package com.codebuddy.rules.transformer;

import com.codebuddy.rules.model.SomeBusinessDomain;
import com.codebuddy.rules.util.CommonUtil;
import com.codebuddy.rules.model.*;
import com.codebuddy.rules.util.DateObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
public class RuleDRLFormatHelper {
    public static List<Rule> createRulesNew(List<RuleDataRecord> ruleSet, Map<String, String> ruleKeyPropMap,
                                            Map<String, String> ruleGroupMapProp, String valueArraySeparator) {
        List<Rule> rules = new ArrayList<>();
        for (RuleDataRecord ruleSetRow : ruleSet) {
            String ruleId = ruleSetRow.getRuleId();
            String action = CommonUtil.safeConvertObjectToStr(ruleSetRow.getAction());//mandatory
            String version = String.valueOf(ruleSetRow.getVersion());
            Rule rule = new Rule(ruleId, ruleSetRow.getConditions().get(0).getKey(), action, version);
            rule.setClientId(ruleSetRow.getClientId());
            rule.setDrlName(ruleId);
            rule.setSalience(10L);
            rule.setAgendaGroup(MapUtils.isNotEmpty(ruleGroupMapProp) && ruleGroupMapProp.containsKey(rule.getName().toUpperCase()) ?
                    ruleGroupMapProp.get(rule.getName().toUpperCase()) : StringUtils.EMPTY);
            rule.setObject(SomeBusinessDomain.class.getName());
            try {
                for (RuleDataCell condition : ruleSetRow.getConditions()) {
                    Operator operator = condition.getOperator();
                    Object value = ruleConditionValueFactoryGet(condition.getKey(), condition.getValue(),
                            ruleKeyPropMap, valueArraySeparator);
                    boolean isCaseSensitive = condition.isCaseSensitive();
                    if ("EXCEPTION_DATES".equalsIgnoreCase(condition.getKey())) {
                        isInExceptionTimingRuleNew(ruleId, ruleSetRow, action, version, rules, condition,
                                ruleKeyPropMap, ruleGroupMapProp, valueArraySeparator);
                        isNotInExceptionTimingRuleNew(ruleId, ruleSetRow, action, version, rules, condition,
                                ruleKeyPropMap, ruleGroupMapProp, valueArraySeparator);
                        continue;
                    }
                    if (value != null) {
                        rule.addCondition(ruleKeyPropMap.get(condition.getKey()), operator, value, isCaseSensitive);
                    }
                }
                rules.add(rule);
            } catch (Exception ex) {
                log.error("Error loading rule id {}", ruleId, ex);
            }
        }
        return rules;
    }

    private static void isInExceptionTimingRuleNew(String ruleId, RuleDataRecord ruleDataRecord,
                                                    String action, String version, List<Rule> rules,
                                                    RuleDataCell condition, Map<String, String> ruleKeyPropMap,
                                                    Map<String, String> ruleGroupMapProp,
                                                    String valueArraySeparator) {
        try {
            Rule rule = new Rule(ruleId, ruleDataRecord.getTitle(), action, version);
            rule.setDrlName(ruleId + "." + ruleDataRecord.getTitle()) ;
            rule.setClientId(ruleDataRecord.getClientId()) ;
            rule.setObject(SomeBusinessDomain.class.getName());
            rule.setSalience(Long.valueOf(2));
            rule.setAgendaGroup(StringUtils.EMPTY);//FIXME
//            rule.setAgentGroup(MapUtils.isNotEmpty(ruleGroupMapProp) && ruleGroupMapProp.containsKey(RuleConstants.IS_IN_EXCEPTION_TIMING) ?
//                    ruleGroupMapProp.get(RuleConstants.IS_IN_EXCEPTION_TIMING) : StringUtils.EMPTY);
            Operator operator = condition.getOperator();
            Object value = ruleConditionValueFactoryGet(condition.getKey(), condition.getValue(), ruleKeyPropMap, valueArraySeparator);
            boolean isCaseSensitive = condition.isCaseSensitive();
            rule.addCondition(ruleKeyPropMap.get(condition.getKey()), operator, value, isCaseSensitive);
            log.info ("Rule Details {}", rule);
            rules.add(rule);
        } catch (Exception ex) {
            log. error ("Exception in isInExceptionTimingRuleNew ", ex) ;
        }
    }

    private static void isNotInExceptionTimingRuleNew (String ruleId, RuleDataRecord ruleDataRecord,
                                                       String action, String version, List<Rule> rules,
                                                       RuleDataCell condition,
                                                       Map<String, String> ruleKeyPropMap,
                                                       Map<String, String> ruleGroupMapProp,
                                                       String valueArraySeparator) {
        try {
            Rule rule = new Rule (ruleId, ruleDataRecord.getTitle(), action, version) ;
            rule.setClientId (ruleDataRecord.getClientId()) ;
//            rule.setRuleAssociations(ruleDataRecord.getAssociations());
            rule.setObject(SomeBusinessDomain.class.getName());
            rule.setDrlName(ruleId + "." + "IS NOT_IN EXCEPTION TIMING") ;
            rule.setSalience(Long.valueOf (-1));
            rule.setAgendaGroup(StringUtils.EMPTY);//FIXME
//            rule.setAgentGroup(MapUtils.isNotEmpty(ruleGroupMapProp) &&
//                    ruleGroupMapProp.containsKey(RuleConstants.IS_IN_EXCEPTION_TIMING) ?
//                    ruleGroupMapProp.get(RuleConstants.IS_NOI_IN_EXCEPTION_TIMING) : StringUtils.EMPTY);
//            rule.setActionPriority(ActionPriority.OVER_WRITE_BLOCK);
            Operator operator = condition.getOperator();
            Object value = ruleConditionValueFactoryGet(condition.getKey(), condition.getValue(), ruleKeyPropMap, valueArraySeparator);
            boolean isCaseSensitive = condition.isCaseSensitive();
            rule.addCondition(ruleKeyPropMap.get(condition.getKey()), operator, value, isCaseSensitive);
            log.info ("Rule Details {}", rule.toString());
            rules. add (rule);
        } catch (Exception ex) {
            log.error("Exception in isNotInExceptionTimingrule", ex);
        }
    }

    public static Object ruleConditionValueFactoryGet (String key, Object value, Map<String, String> ruleKeyPropMap, String valueArraySeparator) throws IOException {
        //TODO: factory that understand key and datatype expected
        List<String> textTypekeys = Arrays.asList(CommonUtil.splitString(ruleKeyPropMap.get("rules_keys_type_text"), ","));
        List<String> textArrayTypeKeys = Arrays.asList(CommonUtil.splitString(ruleKeyPropMap.get("rules_keys_type_textarray"), ","));
        List<String > numberTypeKeys = Arrays.asList(CommonUtil.splitString(ruleKeyPropMap.get("rules_keys_type_number"), ","));
        List<String> timeWindowTypeKeys = Arrays.asList(CommonUtil.splitString(ruleKeyPropMap.get("rules_keys_type_timewindows"), ","));
        if (textTypekeys. contains (key)) {
            return value. toString();
        } else if (textArrayTypeKeys. contains (key) ) {
            if (value instanceof String) {
                return CommonUtil.splitString(value.toString(), valueArraySeparator);
            } else if (value instanceof ArrayList) {
                return CommonUtil.convertListToStringArray((List<String>) value) ;
            }
            return value;
        } else if (numberTypeKeys.contains (key)) {
            return Double.parseDouble(value.toString());
        } else if (timeWindowTypeKeys. contains (key) ) {
            if (value instanceof String) {
                return toTimeWindows(value.toString());
            }
            return value;
        }
        return null;
    }

    public static TimeWindow[] toTimeWindows(String input) throws IOException {
        ObjectMapper mapper = new DateObjectMapper().getMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        List<TimeWindow> list = mapper.readValue(input, new TypeReference<List<TimeWindow>>() {
        });
        return list.toArray(new TimeWindow[list.size()]);
    }
}

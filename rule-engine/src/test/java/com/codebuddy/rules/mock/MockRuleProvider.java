package com.codebuddy.rules.mock;

import com.codebuddy.rules.model.Rule;
import com.codebuddy.rules.model.RuleKeyDataProperty;
import com.codebuddy.rules.model.RuleProfile;
import com.codebuddy.rules.util.CommonUtil;
import com.codebuddy.rules.util.DateObjectMapper;
import com.codebuddy.rules.util.RuleProfileHelper;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
public class MockRuleProvider {

    public static RuleKeyDataProperty createRuleKeyDataProperty() {
        Properties properties = new Properties();
        try {
            properties.load(Thread.currentThread().getContextClassLoader().getResourceAsStream("rule_keys_mappings.properties"));
        } catch (Exception ex) {
            log.error("failed to load rule_keys_mappings.properties", ex);
        }

        String propVal = properties.getProperty("rules_keys");//FIXME: rules_keys - define in prop file
//        log.info("propVal {}", propVal);
        Map<String, String> ruleKeyDataPropMap = new HashMap<>();
        if (propVal != null) {
            String[] ruleKeys = CommonUtil.splitString(propVal, ",");
//            log.info("ruleKeys {}", Arrays.toString(ruleKeys));
            for (String key : ruleKeys) {
//                log.info("key {}", key);
                ruleKeyDataPropMap.put(key, properties.getProperty(key));
            }
        }
        return new RuleKeyDataProperty(ruleKeyDataPropMap, properties);
    }

    public static Map<String, List<Rule>> mockRules(String fileName) throws Exception {
        String rulePayloadJson = getResourceFileAsString(fileName);
        DateObjectMapper mapper = new DateObjectMapper();
        Map<String, RuleProfile> ruleProfiles = mapper.getMapper().readValue(rulePayloadJson, new TypeReference<Map<String, RuleProfile>>() {
        });
        RuleKeyDataProperty ruleKeyDataProperty = createRuleKeyDataProperty();
        Map<String, List<Rule>> profileMap = new HashMap<>();
        Iterator<String> rpIt = ruleProfiles.keySet().iterator();
        while (rpIt.hasNext()) {
            String rpKey = rpIt.next();
//            log.info("rpKey={}", rpKey);
            List<Rule> rpRules = RuleProfileHelper.getDrlFormatRules(ruleProfiles.get(rpKey), ruleKeyDataProperty);
//            log.info("rpRules={}", rpRules);
            profileMap.put(rpKey, rpRules);
        }
//        ruleProfiles.keySet().forEach(k -> profileMap.put(k,
//                RuleProfileHelper.getDrlFormatRules(ruleProfiles.get(k), createRuleKeyDataProperty())));
        return profileMap;
    }

    private static String getResourceFileAsString(String fileName) {
        log.info("reading content from " + fileName);
        InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(fileName);
        if (is != null) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            return reader.lines().collect(Collectors.joining(System.lineSeparator()));
        }
        return null;
    }
}

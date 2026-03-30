package com.codebuddy.rules.executor;

import com.codebuddy.rules.mock.MockRuleProvider;
import com.codebuddy.rules.model.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

@Slf4j
public class RuleExecutorTest {

    private RuleExecutor<SomeBusinessDomain> simpleRuleExecutor;

    @BeforeEach
    public void setup() throws Exception {
        Map<String, List<Rule>> allRules = MockRuleProvider.mockRules("sample-rule-payload.json");
        this.simpleRuleExecutor = new RuleExecutor<>();
        String profileName = allRules.keySet().stream().findFirst().isPresent()?allRules.keySet().stream().findFirst().get():"simple";
        List<Rule> profileRules = allRules.get(profileName);
        simpleRuleExecutor.loadRules("sample-rule-payload.drt", profileName, profileRules);
    }

    @Test
    public void testWhenCurrencyAllowed() {
        SomeBusinessDomain testObject = new SomeBusinessDomain();
        testObject.setCountry("USA");
        testObject.setCurrency("CAD");
        RulePayload<SomeBusinessDomain> payloadWrapper = new RulePayload<>(testObject);
        simpleRuleExecutor.execute(payloadWrapper);
        Assertions.assertEquals(RuleAction.PASS_THRU, payloadWrapper.getFinalDecision(), "rule condition met");
    }

    @Test
    public void testBlockWhenCurrencyNotAllowed() {
        SomeBusinessDomain testObject = new SomeBusinessDomain();
        testObject.setCountry("USA");
        testObject.setCurrency("MEX");
        RulePayload<SomeBusinessDomain> payloadWrapper = new RulePayload<>(testObject);
        simpleRuleExecutor.execute(payloadWrapper);
        Assertions.assertNotEquals(RuleAction.PASS_THRU, payloadWrapper.getFinalDecision(), "rule condition NOT met");
    }
}

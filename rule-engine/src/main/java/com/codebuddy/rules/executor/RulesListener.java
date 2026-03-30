package com.codebuddy.rules.executor;

import lombok.extern.slf4j.Slf4j;
import org.kie.api.event.kiebase.AfterRuleAddedEvent;
import org.kie.api.event.kiebase.AfterRuleRemovedEvent;
import org.kie.api.event.kiebase.DefaultKieBaseEventListener;

@Slf4j
public class RulesListener extends DefaultKieBaseEventListener {
    @Override
    public void afterRuleAdded (AfterRuleAddedEvent event) {
        if (event.getRule() != null) {
            log.info("{} added successfully", event.getRule().getName());
            return;
        }
        log. info ("HawkRulesListener: :afterRuleAdded, should not come here");
    }

    @Override
    public void afterRuleRemoved (AfterRuleRemovedEvent event) {
        if (event.getRule () != null) {
            log.info ("{} removed successfully ", event.getRule().getName());
            return;
        }
        log.info ("HawkRulesListener::afterRuleRemoved, should not come here");
    }
}

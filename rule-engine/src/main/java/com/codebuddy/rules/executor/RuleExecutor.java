package com.codebuddy.rules.executor;

import com.codebuddy.rules.model.Rule;
import com.codebuddy.rules.model.RulePayload;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.drools.core.impl.InternalKnowledgeBase;
import org.drools.core.impl.KnowledgeBaseFactory;
import org.drools.template.ObjectDataCompiler;
import org.kie.api.io.ResourceType;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.rule.Agenda;
import org.kie.internal.builder.KnowledgeBuilder;

import org.kie.internal.builder.KnowledgeBuilderErrors;
import org.kie.internal.builder.KnowledgeBuilderFactory;
import org.kie.internal.io.ResourceFactory;

import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.util.*;

/**
 * holds compiled drools knowledge base for given drools
 * template file; and app rules
 */
@Slf4j
public class RuleExecutor<T> {
    private static final String KBASE_RULE_PKG = "com.codebuddy.rules.templates";

    //TODO: ruleProfileId
    private InternalKnowledgeBase kBase;

    /**
     * recreates drools knowledge bse
     * TODO: thread safety, update by rule id, track which rule is fired
     * @param ruleTemplateFile
     * @param rules
     * @throws Exception
     */
    public void loadRules(String ruleTemplateFile, Map<String, List<Rule>> rules) throws Exception {
        log.info("Loading rule template from {}", ruleTemplateFile);
        Iterator<String> it = rules.keySet().iterator();
        while (it.hasNext()) {
            String profileName = it.next();
            try {
                this.loadRules(ruleTemplateFile, profileName, rules.get(profileName));
            } catch (Exception ex) {
                log.error("failed to load rules for profile {}", profileName, ex);
            }
        }
    }
    /**
     * converts this rule to map
     * @return -
     * @throws IllegalStateException -
     */
    public Map<String, Object> generateRulesAttributeMap(Rule rule) throws IllegalStateException {
        if (rule.getName() == null || rule.getObject() == null || rule.getAction() == null) {
            throw new IllegalArgumentException("The rule has no name, object to be evaluated or action to be accomplished.");
        }

        Map<String, Object> attributes = new HashMap<>();
        attributes.put(Attribute.RULE_NAME.toString(), rule.getName());
        attributes.put(Attribute.DATA_OBJECT.toString(), rule.getObject());
        attributes.put(Attribute.CONDITIONAL.toString(), rule.conditionAsDRL());
        attributes.put(Attribute.RULE_ID.toString(), rule.getRuleId());
        attributes.put(Attribute.VERSION.toString(), rule.getVersion());
        attributes.put(Attribute.ACTION.toString(), rule.getAction());
        attributes.put(Attribute.SALIENCE.toString(), rule.getSalience());
        attributes.put(Attribute.AGENDAGROUP.toString(), rule.getAgendaGroup());
        attributes.put(Attribute.DRLNAME.toString(), rule.getDrlName());
        return attributes;
    }

    public void loadRules(String ruleTemplatefile, String profileName, List<Rule> rules) throws Exception {
        log.info("Profile(" + profileName + "］ - Loading rule template from " + ruleTemplatefile +"; Received rule set, size=" + rules.size());
        List<Map<String, Object>> maps = new ArrayList<>(rules.size());
        for (Rule rule : rules) {
            maps.add(this.generateRulesAttributeMap(rule));
        }

        ObjectDataCompiler converter = new ObjectDataCompiler() ;
        InputStream templateStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(ruleTemplatefile) ;
        String drl = converter.compile(maps, templateStream) ;
        log.info("compiled DRL file\n" + drl) ;
        Reader rdr = new StringReader(drl);
        KnowledgeBuilder kBuilder = KnowledgeBuilderFactory.newKnowledgeBuilder();
        kBuilder.add (ResourceFactory.newReaderResource(rdr), ResourceType.DRL);
        if (kBuilder.hasErrors()) {
            KnowledgeBuilderErrors errors = kBuilder.getErrors();
            errors.forEach(e -> log.error(e.getMessage()));
            throw new IllegalStateException ("DRI errors") ;
        }

        if (this.kBase == null) {//FIXME: need map cache
            this.kBase = KnowledgeBaseFactory.newKnowledgeBase();
            this.kBase.addEventListener(new RulesListener());
        }
        kBase.addPackages (kBuilder.getKnowledgePackages());
        if (templateStream != null) templateStream.close();
    }

    /**
     *
     * @param ruleNameInDrools
     * @param isExceptionDatePresent
     */
    public void unloadRule(String ruleNameInDrools, Boolean isExceptionDatePresent) {
        if(this.kBase == null) {
            log.info("KBASE IS NULL");
            return;
        }
        org.kie.api.definition.rule.Rule rule = this.kBase.getRule(KBASE_RULE_PKG, ruleNameInDrools);
        if (Objects.isNull(rule)) {
            log.info("COULD NOT FIND THE RULE {} IN KBASE", ruleNameInDrools);
            return;
        }
        this.kBase.removeRule (KBASE_RULE_PKG, ruleNameInDrools);
        if (isExceptionDatePresent) {
            this.kBase.removeRule (KBASE_RULE_PKG, ruleNameInDrools + "." + "IS_IN_EXCEPTION TIMING");
            this.kBase.removeRule ("com.bnym.tss.eba.hawk.templates", ruleNameInDrools + "." + "IS_NOT_IN EXCEPTION_TIMING");
        }
        log.info("RULE {} SUCCESSFULLY REMOVED FROM KBASE", ruleNameInDrools);
    }

    /**
     * clean up rules knowledge base
     */
    public void unloadRules() {
        if (this.kBase != null) {
            log.info("cleaning existing rule packages...");
            this.kBase.getPackagesMap().clear() ;
        }
    }

    /**
     * scans input payload against rules knowledge base
     * @param input
     */
    public void execute(RulePayload<T> input) {
        if (this.kBase == null) {
            throw new IllegalStateException ("HawkRuleProperties are not initialized") ;
        }
        log.info ("before fire rule on >>>»>›" + input);
        KieSession ksession = this.kBase.newKieSession();
        Agenda agenda = ksession.getAgenda();
        if (agenda.getAgendaGroup(AppRuleGroups.CURRENCY.name()) != null) agenda.getAgendaGroup(AppRuleGroups.CURRENCY.name()).setFocus();
        if (agenda.getAgendaGroup(AppRuleGroups.AMOUNT.name()) != null) agenda.getAgendaGroup(AppRuleGroups.AMOUNT.name()).setFocus();
        if (agenda.getAgendaGroup(AppRuleGroups.MESSAGETYPE.name()) != null) agenda.getAgendaGroup(AppRuleGroups.MESSAGETYPE.name()).setFocus();
        if (agenda.getAgendaGroup(AppRuleGroups.TIME_WINDOWS.name()) != null) agenda.getAgendaGroup(AppRuleGroups.TIME_WINDOWS.name()).setFocus();
        if (agenda.getAgendaGroup(AppRuleGroups.FORMATTING.name()) != null) agenda.getAgendaGroup(AppRuleGroups.FORMATTING.name()).setFocus();
        if (agenda.getAgendaGroup(AppRuleGroups.HISTORY.name()) != null) agenda.getAgendaGroup(AppRuleGroups.HISTORY.name()).setFocus();
        if (agenda.getAgendaGroup(AppRuleGroups.TRANSACTIONTYPE.name()) != null) agenda.getAgendaGroup(AppRuleGroups.TRANSACTIONTYPE.name()).setFocus();
        if (agenda.getAgendaGroup(AppRuleGroups.SECCODE.name()) != null) agenda.getAgendaGroup(AppRuleGroups.SECCODE.name()).setFocus();
        if (agenda.getAgendaGroup(AppRuleGroups.AVS.name()) != null) agenda.getAgendaGroup(AppRuleGroups.AVS.name()).setFocus();
        ksession.insert(input);
        ksession.fireAllRules();
        ksession.dispose () ;
    }

    /**
     * scans input payload against rules knowledge base
     * @param input
     */
    public void execute(List<RulePayload<T>> input) {
        if (this. kBase == null) {
            throw new IllegalStateException ("HawkRuleProperties are not initialized") ;
        }
        log.info ("before fire rule on >>›>>›" + input) ;
        KieSession ksession = this.kBase.newKieSession();
        input.forEach(ksession::insert);
        ksession. fireAllRules ();
        log.info("after fire rule on >>>>>›" + input) ;
    }

    /**
     *
     * @return
     */
    public List<String> getAllRules() {
        List<String > ruleNames = new ArrayList<>();
        CollectionUtils.emptyIfNull(this.kBase.getKiePackages ()).forEach(kiePackage -> {
            CollectionUtils.emptyIfNull(kiePackage.getRules()).forEach(rule -> {
                ruleNames.add(rule.getName());
            }) ;
        });
        return ruleNames;
    }

    public enum Attribute {
        //TODO: load from config
        RULE_ID("ruleId"),
        RULE_NAME("name"),
        DATA_OBJECT("object"),
        CONDITIONAL("conditional"),
        VERSION("version"),
        ACTION("action"),
        SALIENCE("salience"),
        AGENDAGROUP("agendaGroup"),
        DRLNAME("drlName");

        private final String name;
        Attribute(String name) {
            this.name = name;
        }
        @Override
        public String toString() {
            return name;
        }
    }

    public enum AppRuleGroups {
        //TODO: load from config
        CURRENCY, AMOUNT, MESSAGETYPE, TIME_WINDOWS, FORMATTING, HISTORY, SECCODE, TRANSACTIONTYPE, AVS;
    }
}

package com.codebuddy.rules.model;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
public class Rule {
    @NotNull
    private String ruleId; //FIXME: it was final
    @NotNull
    private String name;//FIXME: it was final
    private String object;
    private List<Condition> conditions = new ArrayList<>();
    private String action;
    private Long salience;
    private String agendaGroup;
    private String version;
    private String clientId;
    private String drlName;

    //FIXME; default for jackson to work
    public Rule() {
    }

    public Rule(String ruleld, String name, String action, String version) {
        this.ruleId = ruleld;
        this.name = name;
        this.action = action;
        this.version = version;
    }

    @Override
    public String toString () {
        StringBuilder me = new StringBuilder(" [" + this.getClass().getName());
        me.append(" | RuleId = ");
        me.append(ruleId);
        me.append(" | name = ");
        me.append(name);
        me.append(" / object = ");
        me.append(object);
        me.append(" | conditionAsDRL = ");
        me.append(conditionAsDRL());
        me.append(" | action = ");
        me.append(action);
        me.append("]");
        return me.toString();
    }

    /**
     * converts conditions to DRL format and formatted condition in "java" dialect
     * @return - conditional expression
     * @throws IllegalStateException -
     * @throws IllegalArgumentException -
     */
    public String conditionAsDRL() throws IllegalStateException, IllegalArgumentException {
        if ((conditions == null) || (conditions.isEmpty())) {
            throw new IllegalStateException("You must declare at least one condition to be evaluated.");
        }

        Map<String, List<String>> conditionMap = new HashMap<>();
        for (int i = 0; i < conditions.size(); i++) {
            StringBuilder drl = new StringBuilder();
            Condition condition = conditions.get(i);
            drl.append(" (");
            drl.append(condition.buildExpression(name));
            drl.append(") ");
            if (condition.getOperator() == Operator.NOT_IN_TIME_WINDOW &&
                    !name.equalsIgnoreCase("IS_IN_EXCEPTION_ TIMING") &&
                    !name.equalsIgnoreCase("IS_NOT_IN_EXCEPTION_TIMING")) {
                drl.insert(0, "!");
            }
            conditionMap.computeIfAbsent(condition.getProperty(), k -> new ArrayList<>()).add(drl.toString());
        }
        return conditionMap.entrySet().stream().map(values -> "(" + String.join(" ||", values.getValue()) + ") ").collect(Collectors.joining(" && "));
    }

    /**
     * create new condition and add to this rule
     * @param property -
     * @param operator -
     * @param value -
     * @param caseInsensitive -
     * @return - condition
     */
    public Condition addCondition (String property, Operator operator, Object value,boolean caseInsensitive){
        Condition condition = new Condition(property, operator, value, caseInsensitive);
        conditions.add(condition);
        return condition;
    }
}

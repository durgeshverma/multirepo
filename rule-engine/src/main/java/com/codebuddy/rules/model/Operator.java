package com.codebuddy.rules.model;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
public enum Operator {
    NOT_EQUAL_TO("Not equal to", "!=", Arrays.asList(OperatorConstants.EQ_NEQ_OP_SET)),
    EQUAL_TO("Equal to", "==", Arrays.asList(OperatorConstants.EQ_NEQ_OP_SET)),
    CONTAINS("Contains this", "?", Arrays.asList(OperatorConstants.CONTAINS_IN_OP_SET)),
    NOT_CONTAINS("Not Contains this", "!?", Arrays.asList(OperatorConstants.NOT_CONTAINS_IN_OP_SET)),
    IN("In this", "in", Arrays.asList(OperatorConstants.IN_NOTIN_OP_SET)),
    NOT_IN("Not in this", "not in", Arrays.asList(OperatorConstants.IN_NOTIN_OP_SET)),
    GREATER_THAN("Greater than", ">", Arrays.asList(OperatorConstants.GR_LESS_OP_SET)),
    LESS_THAN("Less than", "<", Arrays.asList(OperatorConstants.GR_LESS_OP_SET)),
    GREATER_THAN_OR_EQUAL_TO("Greater or equal to", ">=", Arrays.asList(OperatorConstants.GR_LESS_OP_SET)),
    LESS_THAN_OR_EQUAL_TO("Less or equal to", "<=", Arrays.asList(OperatorConstants.GR_LESS_OP_SET)),
    IN_TIME_WINDOW("Is in time window", "between", Arrays.asList(OperatorConstants.IN_BLACKOUT_OP_SET)),
    NOT_IN_TIME_WINDOW("Is Not in time window", "between", Arrays.asList(OperatorConstants.IN_BLACKOUT_OP_SET));

    private final String description;
    private final String operation;
    private final List<Class> acceptables;

    Operator(String description, String operation, List<Class> acceptables) {
        this.description = description;
        this.operation = operation;
        this.acceptables = acceptables;
    }

    public boolean isComparable(Class clazz) {
        for (Class accept : acceptables) {
            if (accept.equals(clazz)) return true;
        }
        return false;
    }

    /**
     * creates opreator for given description
     * @param description -
     * @return -
     * @throws EnumConstantNotPresentException -
     */
    public static Operator fromDescription(String description) throws EnumConstantNotPresentException {
        for (Operator operator : Operator.values()) {
            if (operator.getDescription().equals(description)) {
                return operator;
            }
        }
        throw new EnumConstantNotPresentException(Operator.class, "? (" + description + ")");
    }

    @Override
    public String toString() {
        StringBuilder me = new StringBuilder("[" + this.getClass().getName());
        me.append(" | name = ").append(name());
        me.append(" | description = ").append(description);
        me.append(" | operation = ").append(operation);
        me.append(" | acceptables = ").append(Arrays.toString(acceptables.toArray()));
        me.append("]");
        return me.toString();
    }
}

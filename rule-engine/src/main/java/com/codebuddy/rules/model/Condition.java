package com.codebuddy.rules.model;

import com.codebuddy.rules.util.CommonUtil;
import com.codebuddy.rules.util.DateObjectMapper;
import com.codebuddy.rules.transformer.RuleDRLFormatHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;

import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Slf4j
@Data
@ToString
public class Condition {

    private String property;
    private Object value;
    private Operator operator;
    private boolean caseSensitive;

    public Condition() {
    }

    public Condition(String property, Operator operator,
                     Object value, boolean caseSensitive) {
        this.property = property;
        this.operator = operator;
        this.value = value;
        this.caseSensitive = caseSensitive;
    }

    public String buildExpression(String name) throws IllegalArgumentException {
        StringBuilder drl = new StringBuilder();
        if ((this.operator == Operator.IN_TIME_WINDOW) || (this.operator == Operator.NOT_IN_TIME_WINDOW)) {
            ObjectMapper mapper = new DateObjectMapper().getMapper();
            StringWriter sw = new StringWriter();
            try {
                mapper.writer().writeValue(sw, value);
                value = RuleDRLFormatHelper.toTimeWindows(sw.getBuffer().toString());
            } catch (Exception ex) {
                throw new IllegalArgumentException("The class " + value.getClass().getSimpleName() + " of value is not acceptable.");
            } finally {
                try {
                    sw.close();
                } catch (Exception ignore) {
                }
            }
            drl.append(expressionForTimeWindowValue(name));
        } else {
            if (value instanceof String) {
                drl.append(expressionForStringValue());
            } else if (value instanceof Number) {
                drl.append(expressionForNumberValue());
            } else if (value instanceof Date) {
                drl.append(expressionForDateValue());
            } else if (value instanceof String[]) {
                drl.append(expressionForStringArrayValue());
            } else {
                throw new IllegalArgumentException("The class " + value.getClass().getSimpleName() + " of value is not  acceptable.");
            }
        }
        return drl.toString();
    }

    private String expressionForStringValue() throws IllegalArgumentException {
        StringBuilder drl = new StringBuilder();
        if (operator.isComparable(String.class)) {
            if (operator.equals(Operator.EQUAL_TO) || operator.equals(Operator.NOT_EQUAL_TO)) {
                drl.append(property).append(" ").append(operator.getOperation()).append(" ").append("\"")
                        .append((Object) CommonUtil.removeEscChar(value)).append("\"");
            } else {
                drl.append(property).append(" ").append(operator.getOperation()).
                        append(" ").append(("\"")).append(value).append(("\""));
            }
        } else {
            throw new IllegalArgumentException("Is not possible to use the operator " +
                    operator.getDescription() + " to a " + value.getClass().getSimpleName() + " object.");
        }
        return drl.toString();
    }

    private String expressionForStringArrayValue() throws IllegalArgumentException {
        StringBuilder drl = new StringBuilder();
        if (operator.isComparable(String[].class)) {
            if (operator.equals(Operator.IN) || operator.equals(Operator.NOT_IN)) {
                String c = CommonUtil.doubleQuotedDelimitedString(CommonUtil.removeEscCharArray(value), ",");
                if (BooleanUtils.isFalse(caseSensitive)) {
                    drl.append(property).append(".toUpperCase() ").append(operator.getOperation())
                            .append(" ").append(" (").append(c.toUpperCase()).append(")");
                } else {
                    drl.append(property).append(" ").append(operator.getOperation())
                            .append(" ").append(" (").append(c).append(") ");
                }
            } else if (operator.equals(Operator.CONTAINS)) {
                List values = CommonUtil.removeEscList(value);
                if (CollectionUtils.isNotEmpty(values)) {
                    values.forEach(c -> {
                        if (BooleanUtils.isFalse(caseSensitive)) {
                            drl.append(property).append(".toUpperCase().contains (\"").append(c.toString().toUpperCase()).append("\") ").
                                    append(" ").append("|| ");
                        } else {
                            drl.append(property).append(".contains (\"").append(c).append("\") ").append(" ").append("|| ");
                        }
                    });
                    drl.replace(drl.length() - 4, drl.length(), "");
                }
            } else if (operator.equals(Operator.NOT_CONTAINS)) {
                List values = CommonUtil.removeEscList(value);
                if (CollectionUtils.isNotEmpty(values)) {
                    values.forEach(c -> {
                        if (BooleanUtils.isFalse(caseSensitive)) {
                            drl.append("!").append(property).append(".toUpperCase() contains (\"").append(c.toString().
                                    toUpperCase()).append("\") ").append(" ").append("|| ");
                        } else {
                            drl.append(" !").append(property).append(".contains(\"").append(c).append("\") ").append(" ").append("|| ");
                        }
                    });
                    drl.replace(drl.length() - 4, drl.length(), "");
                }
            } else {
                drl.append(property).append(" ").append(operator.getOperation()).append(" ").append("\"").append(value).append("\"");
            }
        } else {
            throw new IllegalArgumentException("Is not possible to use the operator"
                        + operator.getDescription() + " to a " + value.getClass().getSimpleName() + " object.");
        }
        return drl.toString();
    }

    private String expressionForNumberValue() throws IllegalArgumentException {
        StringBuilder drl = new StringBuilder();
        if ((operator.isComparable(Short.class)) || (operator.isComparable(Integer.class)) ||
                (operator.isComparable(Long.class)) || (operator.isComparable(Double.class)) ||
                (operator.isComparable(Float.class))) {
            drl.append(property).append(" ").append(operator.getOperation()).append(" ").append(value);
        } else {
            throw new IllegalArgumentException("Is not possible to use the operator "
                    + operator.getDescription() + " to a " + value.getClass().getSimpleName() + " object.");
        }
        return drl.toString();
    }

    private String expressionForDateValue() throws IllegalArgumentException {
        StringBuilder drl = new StringBuilder();
        if (operator.isComparable(Date.class)) {
            drl.append(property).append(" ").append(operator.getOperation())
                    .append(" (new SimpleDateFormat (\"dd/MM/yyyy HH:mm:ss\"))" + ".parse (\""
                            + (new SimpleDateFormat("dd/MM/yyyy HH:mm:ss")).format((Date) value) + "\") ");
        } else {
            throw new IllegalArgumentException("Is  not possible to use the operator "
                    + operator.getDescription() + " to a" + value.getClass().getSimpleName() + " object.");
        }
        return drl.toString();
    }

    private String expressionForTimeWindowValue(String name) throws IllegalArgumentException {
        StringBuilder drl = new StringBuilder();
        if (operator.isComparable(TimeWindow[].class)) {
            int i = 0;
            TimeWindow[] timeWindows = (TimeWindow[]) value;
            for (TimeWindow timeWindow : timeWindows) {
                if (timeWindow.getZoneId() == null) {
                    createTimeExpressionNoTimeZone(drl, timeWindow, name);
                } else {
                    if (timeWindow.getTargetDate() != null) {//specific date (default  whole day)
                        drl.append("isInTimeWindow('").append(timeWindow.getTargetDate()).append("',").append("'")
                                .append(timeWindow.getZoneId()).append("', ")
                                .append(timeWindow.getDuration() == Integer.MIN_VALUE ? 24 : timeWindow.getDuration())
                                .append(",").append(property).append(") ");
                    } else if (timeWindow.getDayOfWeek() != null) {//specific day of week
                        if (timeWindow.getDuration() > 0 && timeWindow.getStartHour() >= 0) {
                            //specific time window
                            drl.append("isInTimeWindow ('").append(timeWindow.getDayOfWeek()).append("',")
                                    .append(timeWindow.getStartHour()).append(",")
                                    .append(timeWindow.getStartMin() == Integer.MIN_VALUE ? 0 : timeWindow.getStartMin())
                                    .append(",")
                                    .append(timeWindow.getStartSec() == Integer.MIN_VALUE ? 0 : timeWindow.getStartSec())
                                    .append(",").append("<").
                                    append(timeWindow.getZoneId()).append("',")
                                    .append(timeWindow.getDuration()).append(",").append(property).append(") ");
                        } else {//whole day
                            drl.append("isDayOfWeekSame (").append(property).append(",'")
                                    .append(timeWindow.getDayOfWeek()).append("','")
                                    .append(timeWindow.getZoneId()).append("1) ");
                        }
                    } else if (timeWindow.getDayOfMonth() > 0) {//specific day of month
                        if (timeWindow.getDuration() > 0 && timeWindow.getStartHour() >= 0) {//specific time window
                            drl.append("isInTimeWindow(").append(timeWindow.getDayOfMonth()).append(",")
                                    .append(timeWindow.getStartHour()).append(",")
                                    .append(timeWindow.getStartMin() == Integer.MIN_VALUE ? 0 : timeWindow.getStartMin())
                                    .append(",")
                                    .append(timeWindow.getStartSec() == Integer.MIN_VALUE ? 0 : timeWindow.getStartSec())
                                    .append(",").append("'")
                                    .append(timeWindow.getZoneId()).append("', ")
                                    .append(timeWindow.getDuration())
                                    .append(",").append(property).append(") ");
                        } else {//whole day drl.
                            drl.append("isDayOfMonthSame (").append(property).append(",")
                                    .append(timeWindow.getDayOfMonth()).append(", ")
                                    .append("'").append(timeWindow.getZoneId()).append(") ");
                        }
                    } else {
                        throw new IllegalArgumentException("Condition 15  not defined  properly  to use the operator "
                                + operator.getDescription());
                    }
                }
                if (i < timeWindows.length - 1) {
                    drl.append(" || ");
                }
                i++;
            }
        } else {
            throw new IllegalArgumentException("Is not possible to use the operator "
                    + operator.getDescription() + " to a " + value.getClass().getSimpleName() + " object.");
        }
        return drl.toString();
    }

    private void createTimeExpressionNoTimeZone(StringBuilder drl, TimeWindow timeWindow, String name) {
        log.info(getProperty());
        if (timeWindow.getDayOfWeek() != null) {
            drl.append("isInTimeWindowForDayOfWeekNoTimeZone ('").
                    append(timeWindow.getDayOfWeek()).append("',")
                    .append(timeWindow.getStartHour()).append(",")
                    .append(timeWindow.getStartMin() == Integer.MIN_VALUE ? 0 : timeWindow.getStartMin()).append(",")
                    .append(timeWindow.getEndHour()).append(",")
                    .append(timeWindow.getEndMin() == Integer.MIN_VALUE ? 0 : timeWindow.getEndMin()).append(",")
                    .append(property).append(") ");
        } else if (timeWindow.getExceptionDate() != null && name.equalsIgnoreCase("IS_IN_EXCEPTION_TIMING")) {
            drl.append("isInExceptionTiming ('")
                    .append(timeWindow.getExceptionDate()).append("',")
                    .append(timeWindow.getStartHour()).append(",")
                    .append(timeWindow.getStartMin() == Integer.MIN_VALUE ? 0 : timeWindow.getStartMin()).append(",")
                    .append(timeWindow.getEndHour()).append(",")
                    .append(timeWindow.getEndMin() == Integer.MIN_VALUE ? 0 : timeWindow.getEndMin()).append(",")
                    .append(property).append(") ");
        } else if (timeWindow.getExceptionDate() != null && name.equalsIgnoreCase("IS NOT IN EXCEPTION TIMING")) {
            drl.append("isNotInExceptionTiming ('")
                    .append(timeWindow.getExceptionDate()).append("',")
                    .append(timeWindow.getStartHour()).append(",")
                    .append(timeWindow.getStartMin() == Integer.MIN_VALUE ? 0 : timeWindow.getStartMin()).append(",")
                    .append(timeWindow.getEndHour()).append(",")
                    .append(timeWindow.getEndMin() == Integer.MIN_VALUE ? 0 : timeWindow.getEndMin()).append(",")
                    .append(property).append(") ");
        }
    }
}

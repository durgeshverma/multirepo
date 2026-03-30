package com.codebuddy.rules.model;

import java.util.Date;

public interface OperatorConstants {
    Class[] EQ_NEQ_OP_SET = new Class[] {Double.class, Float.class, Integer.class, Short.class, Long.class, Date.class, String.class};
    Class[] GR_LESS_OP_SET = new Class[] {Double.class, Float.class, Integer.class, Short.class, Long.class, Date.class};
    Class[] CONTAINS_OP_SET = new Class[] {String.class};
    Class[] IN_NOTIN_OP_SET = new Class[] {String[].class};
    Class[] IN_BLACKOUT_OP_SET = new Class[] {TimeWindow[].class};
    Class[] CONTAINS_IN_OP_SET = new Class[] {String[].class};
    Class[] NOT_CONTAINS_IN_OP_SET = new Class[] {String[].class};
}

package com.codebuddy.rules.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.StringTokenizer;

@Slf4j
public class CommonUtil {
    public static String safeConvertObjectToStr(Object obj) {
        return obj == null? "" : obj. toString().trim();
    }

    public static String[] splitString(String input, String delim) {
        StringTokenizer tokenizer = new StringTokenizer(input, delim);
        String[] tokens = new String[tokenizer.countTokens()];
        int i = 0;
        while (tokenizer.hasMoreTokens()) {
            tokens[i++] = tokenizer.nextToken();
        }
        return tokens;
    }

    public static String[] convertListToStringArray(List<String > input) {
        return input.toArray(new String[input.size()]);
    }

    public static String doubleQuotedDelimitedString(String str, String delim) {
        return str == null ? "\"\" " : doubleQuotedDelimitedString (str.split(delim), delim);
    }

    public static String doubleQuotedDelimitedString(String[] list, String delim) {
        if (list == null) {
            return "\"\"";
        } else {
            StringBuilder sb = new StringBuilder();
            int i = 0;
            String[] var4 = list;
            int var5 = list.length;
            for (int var6 = 0; var6 < var5; ++var6) {
                String s = var4[var6];
                sb.append("\"").append(s).append("\"");
                if (i < list.length - 1) {
                    sb.append(delim);
                }
                ++i;
            }
            return sb.toString();
        }
    }

    public static String removeEscChar (Object obj){
        String value = StringUtils.EMPTY;
        try {
            if (Objects.nonNull(obj)) {
                value = StringEscapeUtils.escapeJava(StringUtils.chomp(obj.toString()));
            }
        } catch (Exception e) {
            log.warn("Error in removescChar ", e);
        }
        return value;
    }

    public static String[] removeEscCharArray (Object obj) {
        List<String> value = new ArrayList();
        try {
            String[] strArr = (String[]) obj;
            for (String str : strArr) {
                if (Objects.nonNull(str)) {
                    value.add(StringEscapeUtils.escapeJava(StringUtils.chomp(str)));
                }
            }
        } catch (Exception e) {
            log.warn("Error in removeEscCharArray ", e);
        }
        return value.toArray(new String[value.size()]);
    }

    public static List removeEscList (Object obj){
        List<String> value = new ArrayList();
        try {
            String[] strArr = (String[]) obj;
            for (String str: strArr) {
                if (Objects.nonNull(str)) {
                    value.add(StringEscapeUtils.escapeJava(StringUtils.chomp(str)));
                }
            }
        } catch (Exception e) {
            log.warn("Error in removeEscList ", e);
        } return value;
    }

    public static ZonedDateTime isoDateTimetoZonedDateTime(String isoDateTime) {
        ZonedDateTime zDT;
        try {
            TemporalAccessor temporalAccessor = toZonedDate(isoDateTime, DateTimeFormatter.ISO_DATE_TIME, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            try {
                zDT = ZonedDateTime.from(temporalAccessor);
            } catch (DateTimeException ex) {
                log.error("input date missing zone information, default  to UTC");
                zDT = ZonedDateTime.of(LocalDateTime.from(temporalAccessor), ZoneId.of("UTC"));
            }
        } catch (Exception ex) {
            zDT = isoDatetoZonedDateTime(isoDateTime);
        }
        return zDT;

    }

    public static ZonedDateTime isoDatetoZonedDateTime(String isoDate) {
        try {
            TemporalAccessor temporalAccessor = toZonedDate(isoDate, DateTimeFormatter.ISO_DATE, DateTimeFormatter.ISO_LOCAL_DATE);
            ZonedDateTime zDT;
            try {
                zDT = ZonedDateTime.from(temporalAccessor);
            } catch (DateTimeException var4) {
                log.error("input date missing zone information, default to UTC ");
                zDT = ZonedDateTime.of(LocalDateTime.of(LocalDate.from(temporalAccessor), LocalTime.MIDNIGHT),
                        ZoneId.of("UTC"));
            }
            return zDT;
        } catch (Exception ex) {
            log.error("error converting {} to ZonedDateTime", isoDate, ex);
            throw ex;
        }
    }

    public static TemporalAccessor toZonedDate(String isoDateTime, DateTimeFormatter formatter, DateTimeFormatter defaultFormatter) {
        TemporalAccessor temporalAccessor;
        try {
            log.debug("Input ISO datetime:" + isoDateTime);
            temporalAccessor = formatter.parse(isoDateTime);
        } catch (DateTimeParseException ex) {
            log.error("No zone  part in date" + isoDateTime);
            temporalAccessor = defaultFormatter.parse(isoDateTime);
        }
        return temporalAccessor;
    }
}

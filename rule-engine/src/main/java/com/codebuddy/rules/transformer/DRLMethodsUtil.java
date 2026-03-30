package com.codebuddy.rules.transformer;

import com.codebuddy.rules.util.CommonUtil;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.drools.core.spi.KnowledgeHelper;
import org.springframework.beans.factory.annotation.Value;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Slf4j
public class DRLMethodsUtil {
    private static String utcDateFormat = "УУУУ-MM-dd'T' HH:mm:ssXXX";

    @Value ("dateformat: YYYY-MM-dd'T' HH:mm:ssXXX")
    private String dateFormat;

    private DRLMethodsUtil () {
    }

    public static boolean isInTimeWindow(String referenceDate, String referenceDateZoneId,
                                          long allowedDurationInHrs, String dateToBeVerified) {
        if (StringUtils.isEmpty(dateToBeVerified)) return false;
        ZonedDateTime targetDate = CommonUtil.isoDateTimetoZonedDateTime(dateToBeVerified);
        ZonedDateTime sourceDate = ZonedDateTime.of(
                LocalDateTime.from(DateTimeFormatter.ISO_LOCAL_DATE_TIME.parse(referenceDate)),
                ZoneId.of(referenceDateZoneId));
        return isInTimeWindow(sourceDate, allowedDurationInHrs, targetDate);
    }

    public static boolean isInTimeWindow(String referenceDate, String referenceDateZoneId,
                                          long allowedDurationInHrs, Date dateToBeVerified) {
        ZonedDateTime sourceDate = ZonedDateTime.of(
                LocalDateTime. from (DateTimeFormatter.ISO_LOCAL_DATE_TIME.parse(referenceDate)),
                ZoneId.of(referenceDateZoneId)) ;
        ZonedDateTime targetDate = ZonedDateTime.ofInstant(dateToBeVerified.toInstant(),
                ZoneId.of(referenceDateZoneId));
        return isInTimeWindow(sourceDate, allowedDurationInHrs, targetDate);
    }

    public static boolean isInTimeWindow(ZonedDateTime sourceDate, long allowedDurationInHrs, ZonedDateTime targetDate) {
        long calcDuration = Duration.between(sourceDate, targetDate).getSeconds();
        log.debug("calcDuration=" + calcDuration + " secs; allowedDuration=" + (allowedDurationInHrs * 60 * 60) + " secs") ;
        boolean flag = (calcDuration > 0 && calcDuration <= (allowedDurationInHrs*60*60));
        log.debug("isInTimewindow('" + sourceDate + "'，" + allowedDurationInHrs + "/"+ targetDate + "）=>" + flag) ;
        return flag;
    }

    public static boolean isInTimeWindow(String dayOfWeek, int startHr, int startMin, int startSec,
                                          String referenceDateZoneId, long allowedDurationInHrs,
                                          String dateToBeVerified) {
        if (StringUtils.isEmpty(dateToBeVerified)) return false;
        ZonedDateTime targetDate = CommonUtil.isoDateTimetoZonedDateTime(dateToBeVerified);
        if (isDayOfWeekSame(targetDate, dayOfWeek, referenceDateZoneId)) {
            ZonedDateTime sourceDate = ZonedDateTime.of(
                    LocalDateTime.of(
                            LocalDate.of(targetDate.getYear(), targetDate.getMonth(), targetDate.getDayOfMonth()),
                            LocalTime.of(startHr, startMin, startSec)),
                    ZoneId.of(referenceDateZoneId));
            return isInTimeWindow(sourceDate, allowedDurationInHrs, targetDate);
        }
        return false;
    }

    public static boolean isInTimeWindow(String dayOfWeek, int startHr, int startMin, int startSec,
                                         String referenceDateZoneId, long allowedDurationInHrs, Date dateToBeVerified) {
        if (dateToBeVerified == null) return false;
        SimpleDateFormat sdf = new SimpleDateFormat(utcDateFormat);
        String formattedDate = sdf.format(dateToBeVerified);
        ZonedDateTime targetDate = CommonUtil.isoDateTimetoZonedDateTime(formattedDate);
        if (isDayOfWeekSame(targetDate, dayOfWeek, referenceDateZoneId)) {
            ZonedDateTime sourceDate = ZonedDateTime.of(
                    LocalDateTime.of(LocalDate.of(targetDate.getYear(), targetDate.getMonth(), targetDate.getDayOfMonth()),
                            LocalTime.of(startHr, startMin, startSec)),
                    ZoneId.of(referenceDateZoneId));
            return isInTimeWindow(sourceDate, allowedDurationInHrs, targetDate);
        }
        return false;
    }

    public static boolean isInTimeWindow(int dayOfMonth, int startHr, int startMin, int startSec,
                                         String referenceDateZoneId, long allowedDurationInHrs,
                                         String dateToBeVerified) {
        if (StringUtils.isEmpty(dateToBeVerified)) return false;
        ZonedDateTime targetDate = CommonUtil.isoDateTimetoZonedDateTime(dateToBeVerified);
        if (isDayOfMonthSame(targetDate, dayOfMonth, referenceDateZoneId)) {
            ZonedDateTime sourceDate = ZonedDateTime.of(
                    LocalDateTime.of(
                            LocalDate.of(targetDate.getYear(), targetDate.getMonth(), targetDate.getDayOfMonth ()),
                            LocalTime. of(startHr, startMin, startSec)),
                    ZoneId.of(referenceDateZoneId));
            return isInTimeWindow(sourceDate, allowedDurationInHrs, targetDate);
        }
        return false;
    }

    public static boolean isInTimeWindow(int dayOfMonth, int startHr, int startMin, int startSec,
                                          String referenceDateZoneId, long allowedDurationInHrs,
                                          Date dateToßeVerified) {
        if (dateToßeVerified == null) return false;
        SimpleDateFormat sdf = new SimpleDateFormat(DateTimeFormatter.ISO_DATE_TIME.toString());
        SimpleDateFormat saf = new SimpleDateFormat(utcDateFormat);
        String formattedDate = sdf.format (dateToßeVerified);
        ZonedDateTime targetDate = CommonUtil.isoDateTimetoZonedDateTime(formattedDate);
        if (isDayOfMonthSame(targetDate, dayOfMonth, referenceDateZoneId)) {
            ZonedDateTime sourceDate = ZonedDateTime.of(
                LocalDateTime.of(
                        LocalDate.of(targetDate.getYear(), targetDate.getMonth(), targetDate.getDayOfMonth()),
                        LocalTime.of(startHr, startMin, startSec)),
                    ZoneId.of(referenceDateZoneId));
            return isInTimeWindow(sourceDate, allowedDurationInHrs, targetDate);
        }
        return false;
    }

    public static boolean isDayOfWeekSame(String dateToBeVerified, String dayOfWeek, String referenceDateZoneId) {
        if (StringUtils.isEmpty(dateToBeVerified)) return false;
        ZonedDateTime targetDate = CommonUtil.isoDateTimetoZonedDateTime(dateToBeVerified);
        return isDayOfWeekSame(targetDate, dayOfWeek, referenceDateZoneId);
    }

    public static boolean isDayOfWeekSame(ZonedDateTime targetDate, String dayOfWeek, String referenceDateZoneId) {
        Instant utc = Instant.now();
        int target2UTCOffset = targetDate.getZone().getRules().getOffset(utc).getTotalSeconds();
        int source2UTCOffset = ZoneId.of(referenceDateZoneId).getRules().getOffset(utc).getTotalSeconds();
        //adjust target date wrt referenceDateZoneId
        int adjustment = target2UTCOffset - source2UTCOffset;
        if (adjustment > 0) {//target is after source/reference
            targetDate = targetDate.minusSeconds(adjustment);
        } else if (adjustment < 0) {
            targetDate = targetDate.plusSeconds(adjustment);
        }
        return targetDate.getDayOfWeek().compareTo(DayOfWeek.valueOf(dayOfWeek))==0;
    }
    
    public static boolean isDayOfMonthSame(String dateToBeVerified, int dayOfMonth, String referenceDateZoneId) {
        if (StringUtils. isEmpty(dateToBeVerified)) return false;
        ZonedDateTime targetDate = CommonUtil.isoDateTimetoZonedDateTime(dateToBeVerified);
        return isDayOfMonthSame(targetDate, dayOfMonth, referenceDateZoneId);
    }
    public static boolean isDayOfMonthSame(ZonedDateTime targetDate, int dayOfMonth, String referenceDateZoneId) {
        Instant utc = Instant.now();
        int target2UTCOffset = targetDate.getZone().getRules().getOffset(utc).getTotalSeconds();
        int source2UTCOffset = ZoneId.of(referenceDateZoneId).getRules().getOffset(utc).getTotalSeconds();
        //adjust target date wrt referenceDateZoneId
        int adjustment = target2UTCOffset - source2UTCOffset;
        if (adjustment > 0) {//target is after source/reference
            targetDate = targetDate.minusSeconds(adjustment);
        } else if (adjustment < 0) {
            targetDate = targetDate.plusSeconds(adjustment);
        }
        return targetDate.getDayOfMonth()==dayOfMonth;
    }

    public static void debugRule(final KnowledgeHelper helper) {
        log.info("Triggered rule id {} and name  {}", helper.getRule().getId(), helper.getRule().getName());
        if (helper.getMatch() != null && helper.getMatch().getObjects() != null) {
            for (Object object : helper.getMatch().getObjects()) {
                log.debug("Data object {}", object);
            }
        }
    }

    public static boolean isInExceptionTiming(String exceptionDate, int startHour, int startMin, int endHour, int endMin,
                                              Date dateToBeVerified) throws ParseException {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat ("YYYY-MM-dd") ;
            long expStartDateInLong = sdf.parse(exceptionDate).getTime();
            expStartDateInLong += TimeUnit.HOURS.toMillis(startHour);
            expStartDateInLong += TimeUnit.MINUTES.toMillis(startMin);
            long expEndDateInLong = sdf.parse(exceptionDate).getTime();
            expEndDateInLong += TimeUnit.HOURS.toMillis(endHour);
            expEndDateInLong += TimeUnit.MINUTES.toMillis(endMin);
            if (isInSameDay(exceptionDate, startHour, startMin, endHour, endMin, dateToBeVerified)) return false;
            return (dateToBeVerified.getTime () >= expStartDateInLong && dateToBeVerified.getTime () <= expEndDateInLong) ;
        }catch (Exception ex) {
            log.error("isInExceptionDateAndNotInTime failed", ex);
        }
        return false;
    }

    public static boolean isInSameDay(String exceptionDate, int startHour, int startMin, int endHour, int endMin, Date dateToBeVerified) throws ParseException {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            long expStartDateInLong = sdf.parse(exceptionDate).getTime();
            long dateToVerifyInLong = sdf.parse(sdf.format(dateToBeVerified)).getTime();
            if (dateToVerifyInLong == expStartDateInLong) {
                return true;
            }
        } catch (Exception exp) {
            log.error("IsInExceptionDateAndNotInTime failed", exp);
        }
        return false;
    }
}

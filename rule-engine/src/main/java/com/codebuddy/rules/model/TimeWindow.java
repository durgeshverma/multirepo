package com.codebuddy.rules.model;

import lombok.Data;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Data
public class TimeWindow {
    private int dayOfMonth = Integer.MIN_VALUE;
    private LocalDateTime targetDate;
    private int duration = Integer.MIN_VALUE;
    private int startSec = Integer.MIN_VALUE;
    private ZoneId zoneId = null;
    private DayOfWeek dayOfWeek;
    private int startHour = Integer.MIN_VALUE;
    private int startMin = Integer.MIN_VALUE;
    private int endHour = Integer.MIN_VALUE;
    private int endMin = Integer.MIN_VALUE;
    private String exceptionDate;
}

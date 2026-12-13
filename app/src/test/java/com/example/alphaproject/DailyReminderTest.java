package com.example.alphaproject;

import org.junit.Test;

import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DailyReminderTest {
    private static final TimeZone ZONE = TimeZone.getTimeZone("Asia/Jerusalem");

    @Test
    public void usesTodayForFutureTimeAndTomorrowForPastTime() {
        long now = time(13, 12, 30);
        assertEquals(time(13, 18, 0), DailyReminder.nextTime(now, 18, 0, ZONE));
        assertEquals(time(14, 12, 30), DailyReminder.nextTime(now, 12, 30, ZONE));
        assertEquals(time(14, 9, 0), DailyReminder.nextTime(now, 9, 0, ZONE));
    }

    @Test
    public void playedStatusDoesNotCarryPastLocalMidnight() {
        assertTrue(DailyReminder.sameDay(time(13, 0, 2), time(13, 23, 59), ZONE));
        assertFalse(DailyReminder.sameDay(time(13, 23, 59), time(14, 0, 1), ZONE));
    }

    private static long time(int day, int hour, int minute) {
        Calendar local = Calendar.getInstance(ZONE);
        local.clear();
        local.set(2026, Calendar.DECEMBER, day, hour, minute, 0);
        return local.getTimeInMillis();
    }
}

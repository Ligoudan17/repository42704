package com.training.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "training.attendance")
public class AttendanceConfig {

    private double lateScoreWeight = 0.5;
    private boolean includeNonCompletedSchedules = false;
    private int checkInWindowMinutes = 30;

    public double getLateScoreWeight() {
        return lateScoreWeight;
    }

    public void setLateScoreWeight(double lateScoreWeight) {
        this.lateScoreWeight = lateScoreWeight;
    }

    public boolean isIncludeNonCompletedSchedules() {
        return includeNonCompletedSchedules;
    }

    public void setIncludeNonCompletedSchedules(boolean includeNonCompletedSchedules) {
        this.includeNonCompletedSchedules = includeNonCompletedSchedules;
    }

    public int getCheckInWindowMinutes() {
        return checkInWindowMinutes;
    }

    public void setCheckInWindowMinutes(int checkInWindowMinutes) {
        this.checkInWindowMinutes = checkInWindowMinutes;
    }
}

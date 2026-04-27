package com.training.exception;

public enum ErrorCode {

    ENROLLMENT_NOT_FOUND("enrollment.not.found"),
    SCHEDULE_NOT_FOUND("schedule.not.found"),
    ATTENDANCE_NOT_FOUND("attendance.not.found"),
    COURSE_NOT_FOUND("course.not.found"),
    USER_NOT_FOUND("user.not.found"),
    DUPLICATE_CHECK_IN("duplicate.check.in"),
    ALREADY_CHECKED_OUT("already.checked.out"),
    INVALID_OPERATION("invalid.operation"),
    DATA_INTEGRITY_VIOLATION("data.integrity.violation");

    private final String code;

    ErrorCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

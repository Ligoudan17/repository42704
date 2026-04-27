package com.training.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> handleBusinessException(BusinessException ex) {
        logger.error("Business exception occurred: {}", ex.getErrorCode(), ex);
        
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Business Error");
        body.put("errorCode", ex.getErrorCode());
        body.put("message", getErrorMessage(ex.getErrorCode(), ex.getArgs()));
        
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralException(Exception ex, RedirectAttributes redirectAttributes) {
        logger.error("Unexpected error occurred", ex);
        redirectAttributes.addFlashAttribute("error", "系统发生错误，请稍后重试");
        return "redirect:/error";
    }

    private String getErrorMessage(String errorCode, Object[] args) {
        Map<String, String> errorMessages = new HashMap<>();
        errorMessages.put(ErrorCode.ENROLLMENT_NOT_FOUND.getCode(), "报名记录不存在");
        errorMessages.put(ErrorCode.SCHEDULE_NOT_FOUND.getCode(), "课程安排不存在");
        errorMessages.put(ErrorCode.ATTENDANCE_NOT_FOUND.getCode(), "考勤记录不存在");
        errorMessages.put(ErrorCode.COURSE_NOT_FOUND.getCode(), "课程不存在");
        errorMessages.put(ErrorCode.USER_NOT_FOUND.getCode(), "用户不存在");
        errorMessages.put(ErrorCode.DUPLICATE_CHECK_IN.getCode(), "该课程安排已签到，请勿重复签到");
        errorMessages.put(ErrorCode.ALREADY_CHECKED_OUT.getCode(), "已签退，请勿重复操作");
        errorMessages.put(ErrorCode.INVALID_OPERATION.getCode(), "无效操作");
        errorMessages.put(ErrorCode.DATA_INTEGRITY_VIOLATION.getCode(), "数据完整性冲突");
        
        return errorMessages.getOrDefault(errorCode, "发生未知错误");
    }
}

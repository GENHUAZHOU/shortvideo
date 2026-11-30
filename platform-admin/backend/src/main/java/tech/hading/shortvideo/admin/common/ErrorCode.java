package tech.hading.shortvideo.admin.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 全局错误码枚举。
 * <p>约定：1xxx 通用错误，2xxx 认证授权，3xxx 用户，4xxx 视频，5xxx 审核，9xxx 系统。</p>
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(0, "成功"),
    PARAM_ERROR(1001, "参数错误"),
    SYSTEM_ERROR(1002, "系统繁忙，请稍后重试"),

    UNAUTHORIZED(2001, "未登录或登录已过期"),
    FORBIDDEN(2002, "没有操作权限"),
    LOGIN_FAILED(2003, "用户名或密码错误"),
    TOKEN_INVALID(2004, "令牌无效"),

    USER_NOT_FOUND(3001, "用户不存在"),
    USER_DISABLED(3002, "用户已被禁用"),
    USER_EXISTS(3003, "用户已存在"),

    VIDEO_NOT_FOUND(4001, "视频不存在"),
    UPLOAD_FAILED(4002, "文件上传失败"),
    TRANSCODE_FAILED(4003, "视频转码失败"),

    AUDIT_REJECTED(5001, "内容审核未通过"),
    OPERATION_TOO_FAST(5002, "操作过于频繁"),

    DB_ERROR(9001, "数据库异常"),
    REMOTE_ERROR(9002, "远程服务调用异常");

    private final int code;
    private final String message;
}

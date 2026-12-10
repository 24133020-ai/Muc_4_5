package vn.iotstar.exception;

/** Lỗi nghiệp vụ có thông báo tiếng Việt hiển thị thẳng cho người dùng (trùng tên, thiếu dữ liệu...). */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}

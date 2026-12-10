package vn.iotstar.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Định dạng JSON thống nhất cho mọi REST API: { status, message, body } */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Response {

    private Boolean status;
    private String message;
    private Object body;
}

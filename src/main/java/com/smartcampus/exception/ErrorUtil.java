package com.smartcampus.exception;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.LinkedHashMap;
import java.util.Map;

public class ErrorUtil {

    private ErrorUtil() {}

    public static Response build(int status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status",  status);
        body.put("error",   error);
        body.put("message", message);
        return Response.status(status)
                       .entity(body)
                       .type(MediaType.APPLICATION_JSON)
                       .build();
    }
}
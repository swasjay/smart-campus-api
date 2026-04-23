package com.smartcampus.exception;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG =
            Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        LOG.log(Level.SEVERE,
                "[500] Unexpected error caught by global safety net", ex);
        return ErrorUtil.build(500, "Internal Server Error",
                "An unexpected error occurred. Please contact the administrator.");
    }
}
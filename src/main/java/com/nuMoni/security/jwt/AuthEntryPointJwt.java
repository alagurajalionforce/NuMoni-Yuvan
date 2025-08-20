package com.nuMoni.security.jwt;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
public class AuthEntryPointJwt implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(AuthEntryPointJwt.class);

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        logger.error("Unauthorized error: {}", authException.getMessage());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        final Map<String, Object> body = new HashMap<>();
        body.put("error", "Unauthorized");
        if (request.getServletPath().equalsIgnoreCase("/api/app/updatePassword")) {
            body.put("status", HttpServletResponse.SC_FORBIDDEN);
            body.put("path", request.getServletPath());
            body.put("message", "Old Password Not Match!!!!");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        } else if (authException.getMessage().equalsIgnoreCase("Full authentication is required to access this resource")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            body.put("status", HttpServletResponse.SC_UNAUTHORIZED);
            body.put("path", request.getServletPath());
            body.put("message", authException.getMessage());
        } else if (authException.getMessage().equalsIgnoreCase("Bad credentials")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            body.put("status", HttpServletResponse.SC_UNAUTHORIZED);
            body.put("path", request.getServletPath());
            body.put("message", authException.getMessage());
        }else  {
            response.setStatus(response.getStatus());
            body.put("status", HttpServletResponse.SC_UNAUTHORIZED);
            body.put("path", request.getServletPath());
            body.put("message", authException.getMessage());
        }

        final ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getOutputStream(), body);

    }

}

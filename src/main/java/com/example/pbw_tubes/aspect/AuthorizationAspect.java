package com.example.pbw_tubes.aspect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.sun.nio.sctp.IllegalUnbindException;

import jakarta.servlet.http.HttpSession;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

@Aspect
@Component
public class AuthorizationAspect {
  @Autowired
  HttpSession session;

  @Before("@annotation(requiredRole)")
  public void authorizeUser(RequiredRole requiredRole)
      throws IllegalAccessException {
    if (session.getAttribute("role") == null) {
      throw new SecurityException("Login terlebih dahulu");
    }

    String[] permitted = requiredRole.value();
    for (String role : permitted) {
      if (role.equals(session.getAttribute("role"))) {
        return;
      }
    }

    throw new IllegalAccessException("NO NO, GABISA MASUK");
  }
}

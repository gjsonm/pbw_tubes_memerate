package com.example.pbw_tubes.aspect;

import org.springframework.stereotype.Component;

import com.sun.nio.sctp.IllegalUnbindException;

import jakarta.servlet.http.HttpSession;

import org.aopalliance.intercept.Joinpoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

@Aspect
@Component
public class AuthorizationAspect {
  @Before("annotation(RequiredRole)")
  public void AuthorizeUser(HttpSession session, RequiredRole requiredRole, Joinpoint joinpoint)
      throws IllegalAccessException {
    if (session == null) {
      throw new IllegalUnbindException("Login terlebih dahulu");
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

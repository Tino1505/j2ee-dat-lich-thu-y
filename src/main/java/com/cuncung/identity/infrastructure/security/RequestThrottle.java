package com.cuncung.identity.infrastructure.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import org.springframework.web.filter.OncePerRequestFilter;

public class RequestThrottle extends OncePerRequestFilter {
  private record Window(long openedAt, int count) {}

  private final Map<String, Window> windows = new HashMap<>();

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String path = request.getRequestURI();
    int limit =
        path.equals("/login") ? 15 : path.equals("/register") ? 5 : path.equals("/booking") ? 8 : 0;
    if (limit > 0 && request.getMethod().equals("POST")) {
      long now = System.currentTimeMillis();
      String key = request.getRemoteAddr() + ":" + path;
      synchronized (windows) {
        windows.entrySet().removeIf(e -> now - e.getValue().openedAt() > 60_000);
        Window window = windows.getOrDefault(key, new Window(now, 0));
        if (window.count() >= limit || windows.size() > 10_000) {
          response.setStatus(429);
          response.setHeader("Retry-After", "60");
          response.setContentType("text/plain;charset=UTF-8");
          response.getWriter().write("Bạn gửi yêu cầu quá nhanh. Vui lòng thử lại sau một phút.");
          return;
        }
        windows.put(key, new Window(window.openedAt(), window.count() + 1));
      }
    }
    chain.doFilter(request, response);
  }
}

package com.splitsmart.config;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
@Component
public class CsrfFilter implements Filter {
 private final SecureRandom random=new SecureRandom();
 public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain) throws IOException,ServletException {
 HttpServletRequest req=(HttpServletRequest)request;HttpServletResponse res=(HttpServletResponse)response;
 if(req.getRequestURI().equals("/style.css")){chain.doFilter(request,response);return;}
 HttpSession session=req.getSession();String token;
 synchronized(session){token=(String)session.getAttribute("csrfToken");if(token==null){byte[] bytes=new byte[32];random.nextBytes(bytes);token=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);session.setAttribute("csrfToken",token);}}
 req.setAttribute("csrfToken",token);res.setHeader("Cache-Control","no-store");res.setHeader("X-Content-Type-Options","nosniff");res.setHeader("X-Frame-Options","DENY");
 if(!java.util.Set.of("GET","HEAD","OPTIONS").contains(req.getMethod())){String supplied=req.getParameter("_csrf");if(supplied==null||!MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8),supplied.getBytes(StandardCharsets.UTF_8))){res.sendError(403,"Invalid form token. Reload the page and try again.");return;}}
 chain.doFilter(request,response);
 }
}

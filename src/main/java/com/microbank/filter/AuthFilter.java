package com.microbank.filter;

import com.microbank.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/*" )
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest ) request;
        HttpServletResponse httpResponse = (HttpServletResponse ) response;

        String contextPath = httpRequest.getContextPath( );
        String requestUri = httpRequest.getRequestURI( );
        String path = requestUri.substring(contextPath.length());

        boolean publicPath = path.equals("/login")
                || path.equals("/")
                || path.equals("/index.jsp")
                || path.startsWith("/assets/");

        if (publicPath) {
            httpResponse.setHeader("Cache-Control", "no-cache, no-store, must-revalidate" );
            httpResponse.setHeader("Pragma", "no-cache" );
            httpResponse.setDateHeader("Expires", 0 );
            
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession(false );
        User currentUser = session == null
                ? null
                : (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            httpResponse.sendRedirect(contextPath + "/login" );
            return;
        }
        httpResponse.setHeader("Cache-Control", "no-cache, no-store, must-revalidate" );
        httpResponse.setHeader("Pragma", "no-cache" );
        httpResponse.setDateHeader("Expires", 0 );
        
        chain.doFilter(request, response);
    }
}

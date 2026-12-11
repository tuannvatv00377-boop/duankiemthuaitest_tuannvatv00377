package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

@Listeners(ServletExtentReportListener.class)
public class LoginServletTestNG {

    private AuthService authService;
    private LoginServlet loginServlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher loginDispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        loginServlet = new LoginServlet(authService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        loginDispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(loginDispatcher);
    }

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập (session == null) forward tới login.jsp"
    )
    public void tcNg01_doGetUnauthenticatedForwardsToLoginJsp() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        loginServlet.doGet(request, response);

        verify(loginDispatcher, times(1)).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_NG_02: LoginServlet.doPost đăng nhập thành công lưu currentUser vào session và redirect /books"
    )
    public void tcNg02_doPostValidCredentialsStoresSessionAndRedirects() throws Exception {
        User admin = new User(1, "admin", "admin@library.local", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(request.getSession(true)).thenReturn(session);

        loginServlet.doPost(request, response);

        verify(session, times(1)).setAttribute("currentUser", admin);
        verify(response, times(1)).sendRedirect("/books");
        verify(loginDispatcher, never()).forward(request, response);
    }

    @Test(
            groups = {"regression"},
            description = "TC_NG_03: LoginServlet.doPost khi tài khoản bị khóa hoặc sai thông tin gán error và forward login.jsp"
    )
    public void tcNg03_doPostLockedOrInvalidUserForwardsWithError() throws Exception {
        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        loginServlet.doPost(request, response);

        verify(request, times(1)).setAttribute("error", "Tài khoản đã bị khóa");
        verify(loginDispatcher, times(1)).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }
}

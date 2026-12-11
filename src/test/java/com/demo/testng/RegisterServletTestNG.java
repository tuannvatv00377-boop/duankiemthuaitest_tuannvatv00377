package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

@Listeners(ServletExtentReportListener.class)
public class RegisterServletTestNG {

    private AuthService authService;
    private RegisterServlet registerServlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private RequestDispatcher loginDispatcher;
    private RequestDispatcher registerDispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        registerServlet = new RegisterServlet(authService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        loginDispatcher = mock(RequestDispatcher.class);
        registerDispatcher = mock(RequestDispatcher.class);

        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(loginDispatcher);
        when(request.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(registerDispatcher);
    }

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_NG_04: RegisterServlet.doPost đăng ký hợp lệ gán success và forward sang login.jsp"
    )
    public void tcNg04_doPostValidRegistrationForwardsToLoginWithSuccess() throws Exception {
        User newUser = new User(4, "student02", "s2@library.local", "Pass123", "USER", true);
        when(request.getParameter("username")).thenReturn("student02");
        when(request.getParameter("email")).thenReturn("s2@library.local");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("student02", "s2@library.local", "Pass123", "Pass123")).thenReturn(newUser);

        registerServlet.doPost(request, response);

        verify(request, times(1)).setAttribute(eq("success"), anyString());
        verify(loginDispatcher, times(1)).forward(request, response);
    }

    @Test(
            groups = {"regression"},
            description = "TC_NG_05: RegisterServlet.doPost dữ liệu lỗi gán error, giữ lại username/email và forward register.jsp"
    )
    public void tcNg05_doPostInvalidRegistrationPreservesFormAndForwardsToRegister() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("email")).thenReturn("dup@library.local");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("admin", "dup@library.local", "Pass123", "Pass123"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập đã tồn tại"));

        registerServlet.doPost(request, response);

        verify(request, times(1)).setAttribute("error", "Tên đăng nhập đã tồn tại");
        verify(request, times(1)).setAttribute("username", "admin");
        verify(request, times(1)).setAttribute("email", "dup@library.local");
        verify(registerDispatcher, times(1)).forward(request, response);
    }
}

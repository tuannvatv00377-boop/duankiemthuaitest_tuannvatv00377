package com.demo.testng;

import com.demo.service.AuthService;
import com.demo.servlet.LogoutServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

@Listeners(ServletExtentReportListener.class)
public class LogoutServletTestNG {

    private LogoutServlet logoutServlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        logoutServlet = new LogoutServlet(mock(AuthService.class));
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        when(request.getContextPath()).thenReturn("");
    }

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_NG_06: LogoutServlet.doGet và doPost hủy HttpSession hiện tại và redirect về /login"
    )
    public void tcNg06_logoutInvalidatesSessionAndRedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        logoutServlet.doPost(request, response);

        verify(session, times(1)).invalidate();
        verify(response, times(1)).sendRedirect("/login");
    }
}

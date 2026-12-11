package com.demo.testng;

import com.demo.model.Book;
import com.demo.model.User;
import com.demo.service.BookService;
import com.demo.servlet.BookServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.Mockito.*;

@Listeners(ServletExtentReportListener.class)
public class BookServletTestNG {

    private BookService bookService;
    private BookServlet bookServlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher booksDispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        bookService = mock(BookService.class);
        bookServlet = new BookServlet(bookService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        booksDispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/books.jsp")).thenReturn(booksDispatcher);
    }

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_NG_07: [BR-BOOK-01] BookServlet.doGet khi chưa đăng nhập phải redirect về /login"
    )
    public void tcNg07_doGetUnauthenticatedRedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        bookServlet.doGet(request, response);

        verify(response, times(1)).sendRedirect("/login");
        verifyNoInteractions(bookService);
        verify(booksDispatcher, never()).forward(request, response);
    }

    @Test(
            groups = {"regression"},
            description = "TC_NG_08: BookServlet.doGet khi đã đăng nhập có keyword gọi bookService.search và forward books.jsp"
    )
    public void tcNg08_doGetAuthenticatedWithKeywordSearchesAndForwards() throws Exception {
        User user = new User(1, "admin", "admin@library.local", "Admin123", "ADMIN", true);
        List<Book> matched = List.of(new Book(1, "BK-001", "Clean Code", 15000, 10, "Software Engineering"));

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(user);
        when(request.getParameter("keyword")).thenReturn("Clean");
        when(bookService.search("Clean")).thenReturn(matched);

        bookServlet.doGet(request, response);

        verify(bookService, times(1)).search("Clean");
        verify(request, times(1)).setAttribute("books", matched);
        verify(request, times(1)).setAttribute("keyword", "Clean");
        verify(booksDispatcher, times(1)).forward(request, response);
    }

    @Test(
            groups = {"regression"},
            description = "TC_NG_09: BookServlet.doPost khi đã đăng nhập thêm mới sách hợp lệ gọi bookService.create và gán success"
    )
    public void tcNg09_doPostAuthenticatedCreateBookSuccess() throws Exception {
        User user = new User(1, "admin", "admin@library.local", "Admin123", "ADMIN", true);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(user);

        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("BK-009");
        when(request.getParameter("title")).thenReturn("Domain-Driven Design");
        when(request.getParameter("price")).thenReturn("25000");
        when(request.getParameter("copies")).thenReturn("5");
        when(request.getParameter("category")).thenReturn("Architecture");

        bookServlet.doPost(request, response);

        verify(bookService, times(1)).create("BK-009", "Domain-Driven Design", 25000.0, 5, "Architecture");
        verify(request, times(1)).setAttribute("success", "Thêm sách mới thành công");
        verify(booksDispatcher, times(1)).forward(request, response);
    }

    @Test(
            groups = {"regression"},
            description = "TC_NG_10: [BR-BOOK-01] BookServlet.doPost khi chưa đăng nhập phải redirect /login và không được xóa/sửa dữ liệu"
    )
    public void tcNg10_doPostUnauthenticatedMustRedirectToLoginWithoutMutatingData() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");

        bookServlet.doPost(request, response);

        // Theo BR-BOOK-01: Mọi POST /books khi chưa đăng nhập đều phải redirect /login và tuyệt đối không xóa dữ liệu
        verify(response, times(1)).sendRedirect("/login");
        verify(bookService, never()).delete(anyInt());
    }
}

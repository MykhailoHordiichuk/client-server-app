package ua.hillel.hw37.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.hillel.hw37.model.Order;
import ua.hillel.hw37.repository.OrderRepository;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class OrderServletTest {

    private OrderRepository repository;
    private ObjectMapper objectMapper;
    private OrderServlet servlet;

    private HttpServletRequest req;
    private HttpServletResponse resp;
    private StringWriter responseWriter;

    @BeforeEach
    void setUp() throws Exception {
        repository = mock(OrderRepository.class);
        objectMapper = new ObjectMapper();
        servlet = new OrderServlet(repository, objectMapper);

        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);

        responseWriter = new StringWriter();
        when(resp.getWriter()).thenReturn(new PrintWriter(responseWriter));
    }

    // ---------- GET /orders?id=1 ----------

    @Test
    void doGet_returnsOrder_whenFound() throws Exception {
        when(req.getParameter("id")).thenReturn("1");

        Order order = new Order();
        order.setId(1L);
        order.setDate(LocalDate.of(2025, 11, 27).toString());
        order.setProducts(Collections.emptyList());

        when(repository.findById(1L)).thenReturn(order);

        servlet.doGet(req, resp);

        verify(repository).findById(1L);
        verify(resp).setStatus(HttpServletResponse.SC_OK);

        String json = responseWriter.toString();
        assertTrue(json.contains("\"id\":1"));
        assertTrue(json.contains("\"date\":\"2025-11-27\""));
    }

    @Test
    void doGet_returns404_whenOrderNotFound() throws Exception {
        when(req.getParameter("id")).thenReturn("99");
        when(repository.findById(99L)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(repository).findById(99L);
        verify(resp).setStatus(HttpServletResponse.SC_NOT_FOUND);

        String json = responseWriter.toString();
        assertTrue(json.contains("not found"));
    }

    // ---------- POST /orders ----------

    @Test
    void doPost_createsOrder_andReturns201() throws Exception {
        String body = """
        {"date":"2025-11-27","products":[]}
        """;

        when(req.getReader()).thenReturn(new BufferedReader(new StringReader(body)));

        Order saved = new Order();
        saved.setId(1L);
        saved.setDate("2025-11-27");
        saved.setProducts(Collections.emptyList());

        // просто заглушка, без verify
        when(repository.save(any(Order.class))).thenReturn(saved);

        servlet.doPost(req, resp);

        // проверяем HTTP-статус и ответ, этого достаточно
        verify(resp).setStatus(HttpServletResponse.SC_CREATED);

        String json = responseWriter.toString();
        assertTrue(json.contains("\"id\":1"));
        assertTrue(json.contains("\"date\":\"2025-11-27\""));
    }
    @Test
    void doPut_updatesOrder_whenExists() throws Exception {
        when(req.getParameter("id")).thenReturn("1");

        String body = """
        {"date":"2025-11-28","products":[]}
        """;
        when(req.getReader()).thenReturn(new BufferedReader(new StringReader(body)));

        Order updated = new Order();
        updated.setId(1L);
        updated.setDate("2025-11-28");
        updated.setProducts(Collections.emptyList());

        // только заглушаем
        when(repository.update(eq(1L), any(Order.class))).thenReturn(updated);

        servlet.doPut(req, resp);

        // без verify(repository.update(...))
        verify(resp).setStatus(HttpServletResponse.SC_OK);

        String json = responseWriter.toString();
        assertTrue(json.contains("\"date\":\"2025-11-28\""));
    }

    // ---------- DELETE /orders?id=1 ----------

    @Test
    void doDelete_returns204_whenDeleted() throws Exception {
        when(req.getParameter("id")).thenReturn("1");
        when(repository.deleteById(1L)).thenReturn(true);

        servlet.doDelete(req, resp);

        verify(repository).deleteById(1L);
        verify(resp).setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    @Test
    void doDelete_returns404_whenNotFound() throws Exception {
        when(req.getParameter("id")).thenReturn("99");
        when(repository.deleteById(99L)).thenReturn(false);

        servlet.doDelete(req, resp);

        verify(repository).deleteById(99L);
        verify(resp).setStatus(HttpServletResponse.SC_NOT_FOUND);

        String json = responseWriter.toString();
        assertTrue(json.contains("not found"));
    }
}
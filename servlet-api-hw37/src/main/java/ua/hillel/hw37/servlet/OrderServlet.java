package ua.hillel.hw37.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import ua.hillel.hw37.model.Order;
import ua.hillel.hw37.repository.OrderRepository;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@WebServlet(name = "orderServlet", urlPatterns = "/orders")
public class OrderServlet extends HttpServlet {

    private final OrderRepository repository;
    private final ObjectMapper objectMapper;

    public OrderServlet() {
        this(new OrderRepository(), new ObjectMapper());
    }

    public OrderServlet(OrderRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    private PrintWriter writer(HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        return resp.getWriter();
    }

    // ---------- CREATE (POST /orders) ----------
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        try {
            // 1. Читаем тело запроса как Order
            Order order = objectMapper.readValue(req.getReader(), Order.class);

            // 2. Сохраняем заказ через репозиторий
            Order saved = repository.save(order);

            // 3. Если всё ок — 201 CREATED и возвращаем объект
            resp.setStatus(HttpServletResponse.SC_CREATED); // 201
            objectMapper.writeValue(resp.getWriter(), saved);

        } catch (Exception e) {
            // Любая ошибка парсинга/сохранения -> 400 + сообщение об ошибке
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400
            objectMapper.writeValue(
                    resp.getWriter(),
                    java.util.Collections.singletonMap("error", "Invalid request body")
            );
        }
    }

    // ---------- READ (GET /orders?id=1) ----------
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idParam = req.getParameter("id");
        if (idParam == null) {
            // вернуть все заказы
            List<Order> orders = repository.findAll();
            resp.setStatus(HttpServletResponse.SC_OK);
            writer(resp).write(objectMapper.writeValueAsString(orders));
            return;
        }

        try {
            Long id = Long.parseLong(idParam);
            Order order = repository.findById(id);

            if (order == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND); // 404
                writer(resp).write(objectMapper.writeValueAsString(
                        Map.of("error", "Order not found"))
                );
                return;
            }

            resp.setStatus(HttpServletResponse.SC_OK);
            writer(resp).write(objectMapper.writeValueAsString(order));
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writer(resp).write(objectMapper.writeValueAsString(
                    Map.of("error", "Parameter 'id' must be a number"))
            );
        }
    }

    // ---------- UPDATE (PUT /orders?id=1) ----------
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idParam = req.getParameter("id");
        if (idParam == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            objectMapper.writeValue(resp.getWriter(),
                    Collections.singletonMap("error", "Parameter 'id' is required"));
            return;
        }

        Long id = Long.parseLong(idParam);
        Order body = objectMapper.readValue(req.getReader(), Order.class);

        Order updated = repository.update(id, body);
        if (updated == null) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            objectMapper.writeValue(resp.getWriter(),
                    Collections.singletonMap("error", "Order not found"));
            return;
        }

        resp.setStatus(HttpServletResponse.SC_OK); // ← ВАЖНО. Только 200!
        objectMapper.writeValue(resp.getWriter(), updated);
    }

    // ---------- DELETE (DELETE /orders?id=1) ----------
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String idParam = req.getParameter("id");
        if (idParam == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writer(resp).write(objectMapper.writeValueAsString(
                    Map.of("error", "Parameter 'id' is required"))
            );
            return;
        }

        try {
            Long id = Long.parseLong(idParam);
            boolean deleted = repository.deleteById(id);

            if (deleted) {
                resp.setStatus(HttpServletResponse.SC_NO_CONTENT); // 204
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                writer(resp).write(objectMapper.writeValueAsString(
                        Map.of("error", "Order not found"))
                );
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writer(resp).write(objectMapper.writeValueAsString(
                    Map.of("error", "Parameter 'id' must be a number"))
            );
        }
    }
}
package com.yemek;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class DeliverOrderServlet extends HttpServlet {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final String ORDER_FILE = "menu-data/order.json";

    private List<Map<String, Object>> readOrders() throws IOException {
        String content = "[]";
        java.io.File file = new java.io.File(ORDER_FILE);
        if (file.exists()) {
            content = new String(Files.readAllBytes(Paths.get(ORDER_FILE)), StandardCharsets.UTF_8);
            if (content.startsWith("\uFEFF")) {
                content = content.substring(1);
            }
        }
        if (content.isEmpty()) {
            return new ArrayList<>();
        }
        Type listType = new TypeToken<List<Map<String, Object>>>(){}.getType();
        List<Map<String, Object>> orders = gson.fromJson(content, listType);
        return orders != null ? orders : new ArrayList<>();
    }

    private void writeOrders(List<Map<String, Object>> orders) throws IOException {
        String jsonOutput = gson.toJson(orders);
        Files.write(Paths.get(ORDER_FILE), jsonOutput.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        
        try {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = req.getReader().readLine()) != null) {
                sb.append(line);
            }
            String body = sb.toString();
            Type type = new TypeToken<Map<String, String>>(){}.getType();
            Map<String, String> requestData = gson.fromJson(body, type);
            String orderId = requestData.get("orderId");
            
            List<Map<String, Object>> orders = readOrders();
            for (Map<String, Object> order : orders) {
                Object orderIdToCheck = order.get("orderId");
                if (orderIdToCheck != null && orderId.equals(orderIdToCheck.toString())) {
                    order.put("orderStatus", "Siparişiniz Kargoya Verildi");
                    String shippedDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    order.put("orderShippedDate", shippedDate);
                    break;
                }
            }
            writeOrders(orders);
            
            resp.setStatus(HttpServletResponse.SC_OK);
            gson.toJson(java.util.Collections.singletonMap("success", true), resp.getWriter());
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            gson.toJson(java.util.Collections.singletonMap("error", e.getMessage()), resp.getWriter());
        }
    }
}
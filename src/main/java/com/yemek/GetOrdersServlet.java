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
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class GetOrdersServlet extends HttpServlet {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final String ORDER_FILE = "menu-data/order.json";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String content = "[]";
            java.io.File file = new java.io.File(ORDER_FILE);
            if (file.exists()) {
                content = new String(Files.readAllBytes(Paths.get(ORDER_FILE)), StandardCharsets.UTF_8);
                if (content.startsWith("\uFEFF")) {
                    content = content.substring(1);
                }
            }
            if (content.isEmpty()) {
                content = "[]";
            }
            
            Type listType = new TypeToken<List<Map<String, Object>>>(){}.getType();
            List<Map<String, Object>> orders = gson.fromJson(content, listType);
            if (orders == null) {
                orders = new ArrayList<>();
            }
            
            resp.setStatus(HttpServletResponse.SC_OK);
            gson.toJson(orders, resp.getWriter());
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            gson.toJson(java.util.Collections.singletonMap("error", e.getMessage()), resp.getWriter());
        }
    }
}
package com.yemek;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public class RestaurantServlet extends HttpServlet {
    private static final Gson gson = new Gson();
    private static Map<String, Map<String, Object>> menuData;

    static {
        try {
            String path = "menu-data/restaurant-menu.json";
            String content = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
            if (content.startsWith("\uFEFF")) {
                content = content.substring(1);
            }
            Type type = new TypeToken<Map<String, Map<String, Object>>>(){}.getType();
            menuData = gson.fromJson(content, type);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load restaurant menu data", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String category = req.getParameter("category");
        
        if (category != null && !category.isEmpty()) {
            List<String> restaurants = new ArrayList<>();
            for (Map.Entry<String, Map<String, Object>> entry : menuData.entrySet()) {
                String restCategory = (String) entry.getValue().get("category");
                if (category.equals(restCategory)) {
                    restaurants.add(entry.getKey());
                }
            }
            gson.toJson(restaurants, resp.getWriter());
        } else {
            Set<String> all = new LinkedHashSet<>(menuData.keySet());
            gson.toJson(all, resp.getWriter());
        }
    }
}
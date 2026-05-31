package com.yemek;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public class MenuServlet extends HttpServlet {
    private static final Gson gson = new Gson();
    private static Map<String, Map<String, Object>> menuData;

    static {
        try {
            String path = "menu-data/restaurant-menu.json";
            System.out.println("Trying to load menu data from: " + new java.io.File(path).getAbsolutePath());
            String content = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
            if (content.startsWith("\uFEFF")) {
                content = content.substring(1);
            }
            Type type = new TypeToken<Map<String, Map<String, Object>>>(){}.getType();
            menuData = gson.fromJson(content, type);
            System.out.println("Menu data loaded successfully. Keys: " + menuData.keySet());
        } catch (Exception e) {
            System.err.println("Failed to load menu data: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String restaurant = req.getParameter("restaurant");
        String category = req.getParameter("category");
        
        if (restaurant != null && menuData.containsKey(restaurant)) {
            Map<String, Object> restaurantData = menuData.get(restaurant);
            if (category != null && !category.equals(restaurantData.get("category"))) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                gson.toJson(java.util.Collections.singletonMap("error", "Seçilen kategoride menü bulunamadı."), resp.getWriter());
            } else {
                gson.toJson(restaurantData, resp.getWriter());
            }
        } else if (category != null) {
            Map<String, Map<String, Object>> filteredMenu = new LinkedHashMap<>();
            for (Map.Entry<String, Map<String, Object>> entry : menuData.entrySet()) {
                if (category.equals(entry.getValue().get("category"))) {
                    filteredMenu.put(entry.getKey(), entry.getValue());
                }
            }
            if (filteredMenu.isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                gson.toJson(java.util.Collections.singletonMap("error", "Seçilen kategoride menü bulunamadı."), resp.getWriter());
            } else {
                gson.toJson(filteredMenu, resp.getWriter());
            }
        } else {
            gson.toJson(menuData, resp.getWriter());
        }
    }
}
package com.example.pbw_tubes.categories;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    //nampilin semua kateogri untuk dropdown, chips di frontend
    @GetMapping
    public List<Category> getAllCategories() {
        String sql = "SELECT * FROM categories ORDER BY name ASC";
        
        return jdbcTemplate.query(sql, (rs, rowNum) -> new Category(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description")
        ));
    }
}
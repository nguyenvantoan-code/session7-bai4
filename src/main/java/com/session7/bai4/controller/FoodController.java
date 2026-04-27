package com.session7.bai4.controller;

import com.session7.bai4.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.io.File;
import java.io.IOException;
import java.util.*;

@Controller
@RequestMapping("/merchant/food")
public class FoodController {

    private static List<Food> foodList = new ArrayList<>();
    private static final String UPLOAD_DIR = "/Users/Shared/RikkeiFood_Temp/";

    @ModelAttribute("categories")
    public List<String> categories() {
        return Arrays.asList("Khai vị", "Món chính", "Đồ uống", "Tráng miệng");
    }

    @GetMapping("/add")
    public String showAddForm() {
        return "food-add";
    }

    @PostMapping("/add")
    public String processAdd(@RequestParam("name") String name,
                             @RequestParam("category") String category,
                             @RequestParam("price") double price,
                             @RequestParam("image") MultipartFile file,
                             RedirectAttributes redirectAttributes) {

        if (file.isEmpty() || price < 0) {
            redirectAttributes.addFlashAttribute("message", "Dữ liệu không hợp lệ!");
            return "redirect:/merchant/food/add";
        }

        try {
            String uniqueName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

            File folder = new File(UPLOAD_DIR);
            if (!folder.exists()) folder.mkdirs();
            file.transferTo(new File(UPLOAD_DIR + uniqueName));

            int newId = foodList.size() + 1;
            Food newFood = new Food(newId, name, category, price, UPLOAD_DIR + uniqueName);
            foodList.add(newFood);

            redirectAttributes.addFlashAttribute("successMsg", "Thêm món thành công!");
            return "redirect:/merchant/food/detail?id=" + newId;

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("message", "Lỗi: " + e.getMessage());
            return "redirect:/merchant/food/add";
        }
    }

    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") int id, Model model) {
        Food food = foodList.stream().filter(f -> f.getId() == id).findFirst().orElse(null);
        model.addAttribute("food", food);
        return "food-detail";
    }
}

// http://localhost:8080/merchant/food/add

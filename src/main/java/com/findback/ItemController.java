
package com.findback;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ItemController {

    private final ItemRepository itemRepository;

    public ItemController(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @GetMapping("/report")
    public String showReportForm(
            @RequestParam(required = false) String type,
            Model model) {
        model.addAttribute("item", new Item());
        model.addAttribute("type", type);
        return "report";
    }

    @PostMapping("/report")
    public String submitItem(
            @ModelAttribute Item item,
            RedirectAttributes redirectAttributes) {

        itemRepository.save(item);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your item has been reported successfully!"
        );

        return "redirect:/items";
    }

    @GetMapping("/items")
    public String showItems(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            Model model) {

        List<Item> items = itemRepository.findAll();

        if (search != null && !search.trim().isEmpty()) {
            items = items.stream()
                    .filter(item -> item.getItemName() != null
                            && item.getItemName().toLowerCase()
                            .contains(search.toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (type != null && !type.isEmpty()) {
            items = items.stream()
                    .filter(item -> type.equalsIgnoreCase(item.getItemType()))
                    .collect(Collectors.toList());
        }

        if (category != null && !category.isEmpty()) {
            items = items.stream()
                    .filter(item -> category.equalsIgnoreCase(item.getCategory()))
                    .collect(Collectors.toList());
        }

        model.addAttribute("items", items);
        model.addAttribute("search", search);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedCategory", category);

        return "items";
    }

    @GetMapping("/matches/{id}")
    public String showMatches(@PathVariable Long id, Model model) {

        Item selectedItem = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));

        List<Item> matches = itemRepository.findAll().stream()
                .filter(item -> !item.getId().equals(selectedItem.getId()))
                .filter(item -> item.getCategory() != null
                        && item.getCategory().equalsIgnoreCase(selectedItem.getCategory()))
                .filter(item -> item.getLocation() != null
                        && selectedItem.getLocation() != null
                        && item.getLocation().equalsIgnoreCase(selectedItem.getLocation()))
                .filter(item -> item.getItemType() != null
                        && selectedItem.getItemType() != null
                        && !item.getItemType().equalsIgnoreCase(selectedItem.getItemType()))
                .collect(Collectors.toList());

        model.addAttribute("selectedItem", selectedItem);
        model.addAttribute("matches", matches);

        return "matches";
    }

    @GetMapping("/admin")
    public String adminDashboard(Model model) {

        List<Item> allItems = itemRepository.findAll();

        long totalItems = allItems.size();

        long lostItems = allItems.stream()
                .filter(item -> "LOST".equalsIgnoreCase(item.getItemType()))
                .count();

        long foundItems = allItems.stream()
                .filter(item -> "FOUND".equalsIgnoreCase(item.getItemType()))
                .count();

        model.addAttribute("totalItems", totalItems);
        model.addAttribute("lostItems", lostItems);
        model.addAttribute("foundItems", foundItems);
        model.addAttribute("items", allItems);

        return "admin";
    }

    // REMOVE ITEM
    @PostMapping("/admin/delete/{id}")
    public String deleteItem(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (itemRepository.existsById(id)) {
            itemRepository.deleteById(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Item removed successfully!"
            );
        }

        return "redirect:/admin";
    }
}

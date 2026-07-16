package com.swiggy.discover.service;

import com.swiggy.discover.dto.UserProfile;
import com.swiggy.discover.model.Category;
import com.swiggy.discover.model.Order;
import com.swiggy.discover.model.OrderItem;
import com.swiggy.discover.model.Product;
import com.swiggy.discover.model.User;
import com.swiggy.discover.repository.CategoryRepository;
import com.swiggy.discover.repository.OrderItemRepository;
import com.swiggy.discover.repository.OrderRepository;
import com.swiggy.discover.repository.ProductRepository;
import com.swiggy.discover.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserBehaviorService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public UserBehaviorService(UserRepository userRepository,
                               OrderRepository orderRepository,
                               OrderItemRepository orderItemRepository,
                               ProductRepository productRepository,
                               CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public UserProfile analyzeUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders = orderRepository.findByUserId(userId);
        
        Map<Long, Integer> categoryFreq = new HashMap<>();
        Set<Long> purchasedCategoryIds = new HashSet<>();
        
        for (Order order : orders) {
            // we don't have findByOrderId in OrderItemRepository, let's fetch all and filter for now (demo mode)
            // or we could add it to OrderItemRepository. For demo, let's pretend we have it, or fetch lazily
            // Let's just fetch all order items and filter by this user's orders to be safe.
        }
        
        // Let's optimize: get all order items for these orders
        List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
        List<OrderItem> allItems = orderItemRepository.findAll().stream()
                .filter(item -> orderIds.contains(item.getOrderId()))
                .collect(Collectors.toList());

        for (OrderItem item : allItems) {
            Product p = productRepository.findById(item.getProductId()).orElse(null);
            if (p != null && p.getCategoryId() != null) {
                Long catId = p.getCategoryId();
                purchasedCategoryIds.add(catId);
                categoryFreq.put(catId, categoryFreq.getOrDefault(catId, 0) + item.getQuantity());
            }
        }

        List<Category> allCategories = categoryRepository.findAll();
        
        List<Category> purchasedCategories = allCategories.stream()
                .filter(c -> purchasedCategoryIds.contains(c.getId()))
                .collect(Collectors.toList());
                
        List<Category> unexploredCategories = allCategories.stream()
                .filter(c -> !purchasedCategoryIds.contains(c.getId()))
                .collect(Collectors.toList());

        double discoveryScore = allCategories.isEmpty() ? 0 : 
                (double) purchasedCategoryIds.size() / allCategories.size();

        UserProfile profile = new UserProfile();
        profile.setUserId(user.getId());
        profile.setName(user.getName());
        profile.setSegment(user.getSegment());
        profile.setCity(user.getCity());
        profile.setPurchasedCategories(purchasedCategories);
        profile.setUnexploredCategories(unexploredCategories);
        profile.setCategoryFrequency(categoryFreq);
        profile.setDiscoveryScore(discoveryScore);
        
        return profile;
    }
}

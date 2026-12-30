package org.yearup.controllers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.yearup.models.User;
import org.yearup.models.authentication.Order;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/orders")
@CrossOrigin
public class OrderController {


    private final UserService userService;
    private final OrderService orderService;
    @Autowired
    public OrderController(UserService userService,OrderService orderService) {
        this.userService = userService;
        this.orderService = orderService;

    }

    @PostMapping("")
    @PreAuthorize("isAuthenticated()")
    public Order createOrder(Principal principal){
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        Order userOrder = orderService.createUserOrder(userId);



    }



}

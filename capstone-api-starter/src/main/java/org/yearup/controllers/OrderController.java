package org.yearup.controllers;


import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.yearup.models.User;
import org.yearup.models.authentication.Order;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/orders")
public class OrderController {


    private final UserService userService;

    public OrderController(UserService userService) {
        this.userService = userService;

    }

    @PostMapping("")
    @PreAuthorize("isAuthenticated()")
    public Order createOrder(Principal principal){
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();



    }



}

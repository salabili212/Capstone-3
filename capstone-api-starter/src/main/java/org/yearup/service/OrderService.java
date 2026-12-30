package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.models.authentication.Order;
import org.yearup.repository.OrderRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;


@Service
public class OrderService {
    private final ProfileService profileService;
    private final ShoppingCartService shoppingCartService;
    private final OrderRepository orderRepository;

    // Injects the services and repository needed to create an order.
    public OrderService(ProfileService profileService, ShoppingCartService shoppingCartService, OrderRepository orderRepository){
        this.profileService = profileService;
        this.shoppingCartService = shoppingCartService;
        this.orderRepository = orderRepository;
    }



    // Creates an order using the user's profile information and saves it to the database.
    public Order createUserOrder(int userId){
        ShoppingCart shoppingCart = shoppingCartService.getByUserId(userId);
        if(shoppingCart.getItems().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        LocalDateTime date = LocalDateTime.now();

        Profile userProfile = profileService.getUserProfile(userId);
        Order order = new Order();
        order.setAddress(userProfile.getAddress());
        order.setCity(userProfile.getCity());
        order.setState(userProfile.getState());
        order.setZip(userProfile.getZip());
        order.setUserId(userProfile.getUserId());
        order.setDate(date);
        Order save = orderRepository.save(order);

        createOrderLineItems(shoppingCart,save.getOrderId(),userId);
        shoppingCartService.deleteAllProductsInShoppingCart(userId);

        return save;

    }

    // Converts shopping cart items into order line items.
    private void createOrderLineItems(ShoppingCart shoppingCart,int orderId,int userId){
        OrderLineItems orderLineItems = new OrderLineItems();
        for (ShoppingCartItem item: shoppingCart.getItems().values()){
            orderLineItems.setDiscount(item.getDiscountPercent());
            orderLineItems.setOrderId(orderId);
            orderLineItems.setProductId(item.getProductId());
            orderLineItems.setQuantity(item.getQuantity());
            orderLineItems.setProductPrice(item.getLineTotal());

        }



    }
}

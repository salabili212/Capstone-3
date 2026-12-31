package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.models.authentication.Order;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.time.LocalDateTime;


@Service
public class OrderService {
    private final ProfileService profileService;
    private final ShoppingCartService shoppingCartService;
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;

    // Injects the services and repository needed to create an order.
    public OrderService(ProfileService profileService, ShoppingCartService shoppingCartService, OrderRepository orderRepository,
                        OrderLineItemRepository orderLineItemRepository){
        this.profileService = profileService;
        this.shoppingCartService = shoppingCartService;
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
    }



    // Creates an order using the user's profile information and saves it to the database.
    public Order createUserOrder(int userId){
        ShoppingCart shoppingCart = shoppingCartService.getByUserId(userId);
        if(shoppingCart.getItems().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }



        LocalDateTime date = LocalDateTime.now();

        Profile userProfile = profileService.getUserProfile(userId);
        if (userProfile.getAddress() == null || userProfile.getAddress().isBlank() ||
                userProfile.getCity() == null || userProfile.getCity().isBlank() ||
                userProfile.getState() == null || userProfile.getState().isBlank() ||
                userProfile.getZip() == null || userProfile.getZip().isBlank()) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        Order order = new Order();
        order.setAddress(userProfile.getAddress());
        order.setCity(userProfile.getCity());
        order.setState(userProfile.getState());
        order.setZip(userProfile.getZip());
        order.setUserId(userProfile.getUserId());
        order.setDate(date);
        Order save = orderRepository.save(order);

        createOrderLineItems(shoppingCart,save.getOrderId());
        shoppingCartService.deleteAllProductsInShoppingCart(userId);

        return save;

    }

    // Converts shopping cart items into order line items.what 
    private void createOrderLineItems(ShoppingCart shoppingCart,int orderId){
        for (ShoppingCartItem item: shoppingCart.getItems().values()){
            OrderLineItems orderLineItem = new OrderLineItems();
            orderLineItem.setDiscount(item.getDiscountPercent());
            orderLineItem.setOrderId(orderId);
            orderLineItem.setProductId(item.getProductId());
            orderLineItem.setQuantity(item.getQuantity());
            orderLineItem.setProductPrice(item.getProduct().getPrice());
            orderLineItemRepository.save(orderLineItem);
        }



    }
}

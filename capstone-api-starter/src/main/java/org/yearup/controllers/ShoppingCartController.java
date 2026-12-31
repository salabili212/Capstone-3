package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;


@RestController
@RequestMapping("/cart")
@CrossOrigin
public class ShoppingCartController
{
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    @Autowired
    public ShoppingCartController(UserService userService,ShoppingCartService shoppingCartService){
        this.userService = userService;
        this.shoppingCartService = shoppingCartService;
    }





    // Retrieve the shopping cart for the authenticated user.
    @GetMapping("")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ShoppingCart> getCart(Principal principal)
    {
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();


        ShoppingCart shoppingCart = shoppingCartService.getByUserId(userId);
        return ResponseEntity.status(200).body(shoppingCart);
    }





    // Adds a product to the logged-in user's shopping cart.
    @PostMapping("/products/{productId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ShoppingCart> addProductToShoppingCart(@PathVariable int productId, Principal principal){
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();
        ShoppingCart shoppingCart = shoppingCartService.addProductToCart(productId,userId);

        return ResponseEntity.status(201).body(shoppingCart);

    }

    
    // Update only the quantity of an existing cart item.
    @PutMapping("/products/{productId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ShoppingCart> updateExistingProduct(@PathVariable int productId,
                                                              @RequestBody ShoppingCartItem shoppingCartItem,
                                                              Principal principal){
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        ShoppingCart shoppingCart = shoppingCartService.updateExistingProduct(productId, shoppingCartItem.getQuantity(),userId);

        return ResponseEntity.status(200).body(shoppingCart);
    }



    // Clears all products from the logged-in user's shopping cart.
    @DeleteMapping("")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ShoppingCart> deleteAllProductsInShoppingCart(Principal principal){
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();
        shoppingCartService.deleteAllProductsInShoppingCart(userId);
        return ResponseEntity.status(200).body(new ShoppingCart());
    }

}

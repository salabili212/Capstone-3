package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ProductService;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

// convert this class to a REST controller
// only logged in users should have access to these actions
@RestController
@RequestMapping("/cart")
@CrossOrigin
public class ShoppingCartController
{
    // a shopping cart controller depends on the service layer
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;

    @Autowired
    public ShoppingCartController(UserService userService,ShoppingCartService shoppingCartService){
        this.userService = userService;
        this.shoppingCartService = shoppingCartService;
    }





    // each method in this controller requires a Principal object as a parameter
    @GetMapping("")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ShoppingCart> getCart(Principal principal)
    {
        // get the currently logged in username
        String userName = principal.getName();
        // find database user by username
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // use the shoppingCartService to get all items in the cart and return the cart
        ShoppingCart shoppingCart = shoppingCartService.getByUserId(userId);
        return ResponseEntity.status(200).body(shoppingCart);
    }



    // add a POST method to add a product to the cart - the url should be
    // https://localhost:8080/cart/products/15  (15 is the productId to be added)
    // return the updated cart with status 201 Created

    // Adds a product to the logged-in user's shopping cart.
    @PostMapping("/products/{productId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ShoppingCart> addProductTOShoppingCart(@PathVariable int productId, Principal principal){
        String userName = principal.getName();
        // find database user by username
        User user = userService.getByUserName(userName);
        int userId = user.getId();
        ShoppingCart shoppingCart = shoppingCartService.addProductToCart(productId,userId);

        return ResponseEntity.status(201).body(shoppingCart);

    }

    // add a PUT method to update an existing product in the cart - the url should be
    // https://localhost:8080/cart/products/15  (15 is the productId to be updated)
    // the BODY should be a ShoppingCartItem - quantity is the only value that will be updated; return the cart (200 OK)

    // Updates a product in the logged-in user's shopping cart.
    @PutMapping("/products/{productId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ShoppingCart> updateExistingProduct(@PathVariable int productId,
                                                              @RequestBody ShoppingCartItem shoppingCartItem,
                                                              Principal principal){
        String userName = principal.getName();
        // find database user by username
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        ShoppingCart shoppingCart = shoppingCartService.updateExistingProduct(productId, shoppingCartItem.getQuantity(),userId);

        return ResponseEntity.status(200).body(shoppingCart);
    }


    // add a DELETE method to clear all products from the current users cart
    // https://localhost:8080/cart  - return the (now empty) cart so the front end can refresh it (200 OK)

    // Clears all products from the logged-in user's shopping cart.
    @DeleteMapping("")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> deleteAllProductsInShoppingCart(Principal principal){
        String userName = principal.getName();
        User user = userService.getByUserName(userName);
        int userId = user.getId();
        shoppingCartService.deleteAllProductsInShoppingCart(userId);
        return ResponseEntity.status(200).body("now empty");
    }

}

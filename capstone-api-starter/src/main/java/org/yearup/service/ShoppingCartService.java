package org.yearup.service;

import org.hibernate.boot.jaxb.hbm.internal.CacheAccessTypeConverter;
import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId)
    {
        // load the user's cart rows, look up each product, and build the ShoppingCart


        ShoppingCart shoppingCart = new ShoppingCart();
        ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
        List<CartItem> cartItems = shoppingCartRepository.findAll();

        int index = 0;
        while(index != 999){
            if(cartItems.get(index).getUserId() == userId){
                shoppingCartItem = addItemsToShoppingCartsItems(cartItems.get(index).getProductId(),
                        cartItems.get(index).getQuantity()
                        ,shoppingCart);

                shoppingCart.add(shoppingCartItem);


            };
        }



        return null;
    }

    // add additional methods here

    private ShoppingCartItem addItemsToShoppingCartsItems(int productID, int productQuantity,
                                                          ShoppingCart shoppingCart){
        ShoppingCartItem

    }
}

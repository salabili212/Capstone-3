package org.yearup.service;

import org.hibernate.boot.jaxb.hbm.internal.CacheAccessTypeConverter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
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

    // Builds the shopping cart using the products and quantities associated with the given user ID.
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
        return shoppingCart;
    }

    // add additional methods here

    // Creates a shopping cart item and combines quantities if the product already exists in the cart.
    private ShoppingCartItem addItemsToShoppingCartsItems(int productID, int productQuantity,
                                                          ShoppingCart shoppingCart){
        ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
        Product product = productService.getById(productID);
        int exitingProductQuantity = 0;

        if (shoppingCart.contains(productID)){
            exitingProductQuantity = shoppingCart.get(productID).getQuantity();
        }

        shoppingCartItem.setProduct(product);
        shoppingCartItem.setQuantity(productQuantity + exitingProductQuantity);

        return shoppingCartItem;
    }



    // Adds a product to the user's cart and returns the updated shopping cart.
    public ShoppingCart addProductToCart(int productId, int userId){
        CartItem cartItem = new CartItem();
        ShoppingCart shoppingCart;

        cartItem.setProductId(productId);
        cartItem.setUserId(userId);
        shoppingCartRepository.save(cartItem);

        shoppingCart = getByUserId(userId);
        return shoppingCart;
    }

    // Checks if the product exists in the cart before updating it.
    public ShoppingCart updateExistingProduct(int newProductId,
                                              ShoppingCartItem existingShoppingCartItem, int userId){
        ShoppingCart shoppingCart = getByUserId(userId);
        int existingProductId = existingShoppingCartItem.getProductId();
        if (!shoppingCart.contains(existingProductId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
        Product newProduct = productService.getById(newProductId);

        shoppingCartItem.setProduct(newProduct);


        shoppingCart.add(shoppingCartItem);

        return shoppingCart;
    }
}

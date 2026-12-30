package org.yearup.service;


import org.hibernate.boot.jaxb.hbm.internal.CacheAccessTypeConverter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;


import java.util.ArrayList;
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
        for (CartItem cartItem: cartItems){
            if(cartItem.getUserId() == userId){
                shoppingCartItem = addItemsToShoppingCartsItems(cartItem.getProductId(),
                        cartItem.getQuantity()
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



        ShoppingCart shoppingCart;
        int existProductQuantity = 0;
        shoppingCart = getByUserId(userId);

        if ((productService.getById(productId) == null) || productId <= 0){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        if (shoppingCart.contains(productId)){
            List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);
            for (CartItem cartItem: cartItems){
                if (cartItem.getProductId() == productId){
                    cartItem.setQuantity(cartItem.getQuantity() + 1);
                    shoppingCartRepository.save(cartItem);
                    break;
                }
            }

        }
        CartItem cartItem = new CartItem();

        cartItem.setProductId(productId);
        cartItem.setQuantity(cartItem.getQuantity() + existProductQuantity);
        cartItem.setUserId(userId);
        shoppingCartRepository.save(cartItem);
        shoppingCart = getByUserId(userId);

        return shoppingCart;
    }

    // Checks if the product exists in the cart and validates the quantity before updating.
    public ShoppingCart updateExistingProduct(int productId,
                                              int quantity, int userId){
        ShoppingCart shoppingCart = getByUserId(userId);
        if (!shoppingCart.contains(productId) || (quantity <= 0)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        updateCartItemInSql(userId,productId,quantity);
        shoppingCart = getByUserId(userId);

        return shoppingCart;
    }

    // Updates the quantity of an existing cart item in the database.
    private void updateCartItemInSql(int userId, int existingProductId,int quantity){
        List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);

        for (CartItem cartItem: cartItems){
            if (cartItem.getProductId() == existingProductId){
                cartItem.setQuantity(quantity);
                shoppingCartRepository.save(cartItem);
                break;
            }
        }
    }

    // Ensures the delete operation runs within a database transaction.
    @Transactional
    // Removes all cart items belonging to the given user.
    public void deleteAllProductsInShoppingCart(int userId){

        shoppingCartRepository.deleteByUserId(userId);
    }
}

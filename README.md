# EasyShop

EasyShop is an online store I worked on for my third Java capstone. I started with a Spring Boot API and a MySQL database. I fixed problems with product searches and stock updates, then added a shopping cart, customer profiles, and checkout.

The API returns product details, categories, and search results based on the user's filters. It also allows users to create an account, manage their shopping cart, update their profile, and place orders.

## Features

- Search by product name, filter by category or price, and save favorites in the browser.
- Add products to a cart, change quantities, and come back to the same cart after signing in again.
- Update a shipping address, review the order total, and place an order.
- Create, update, and delete categories and products through the API as an admin.

## Project Setup
1. Clone the repository.
```
https://github.com/salabili212/Capstone-3.git
```
2. Install Java 17, IntelliJ IDEA, MySQL Server, and MySQL Workbench.
3. Download the EasyShop database script from the course starter files.
4. Open `create_database_easyshop.sql` in MySQL Workbench and run it to create the database.
5. Open the `capstone-api-starter` folder in IntelliJ IDEA and wait for Maven to load.
6. Set `DB_USERNAME` and `DB_PASSWORD` to your MySQL username and password in the IntelliJ run configuration.
7. Run `ECommerceApplication.java` to start the backend.
8. Open `capstone-web-applications/index.html` in your browser to access the website.


## Screenshots

### Home page

The home page shows the product categories and a search bar.

![EasyShop home page with the featured headphones and product categories](screenshots/home.jpg)

### Product details

The product page shows the price, description, and available stock.

![Headphones with the price, available stock, and Add to cart button](screenshots/details.jpg)

### Shopping cart

The laptop and headphones cost $999.98 together without shipping cost.

![Cart with a laptop and headphones and quantity controls](screenshots/cart.webp)

### Review order

With $5.00 shipping, the order total comes to $1,004.98.

![Order review showing both items, shipping and the final total](screenshots/review.jpg)

## Code I’m proud of

I chose `getByUserId()` from `ShoppingCartService.java` because every time I call this method, it gets the user's cart items from the database, builds a new shopping cart with the products and their quantities, and returns it.

```java
public ShoppingCart getByUserId(int userId)
{
    ShoppingCart shoppingCart = new ShoppingCart();
    ShoppingCartItem shoppingCartItem;
    List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);
    for (CartItem cartItem: cartItems){

        shoppingCartItem = buildShoppingCartItem(cartItem.getProductId(),
                cartItem.getQuantity()
                ,shoppingCart);

        shoppingCart.add(shoppingCartItem);
    }
    return shoppingCart;
}
private ShoppingCartItem buildShoppingCartItem(int productID, int productQuantity,
                                               ShoppingCart shoppingCart){

    ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
    Product product = productService.getById(productID);
    int existingProductQuantity = 0;

    if (shoppingCart.contains(productID)){
        existingProductQuantity = shoppingCart.get(productID).getQuantity();
    }

    shoppingCartItem.setProduct(product);
    shoppingCartItem.setQuantity(productQuantity + existingProductQuantity);

    return shoppingCartItem;
}
```

## Challenges I Faced
One of the challenges I faced was figuring out why some products were showing up in the search results while others were missing. After comparing the returned products with the ones in the database, I noticed that only featured products were being returned. I then found the bug in the filtering logic and fixed it.


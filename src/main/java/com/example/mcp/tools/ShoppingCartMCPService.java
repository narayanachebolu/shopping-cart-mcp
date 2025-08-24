package com.example.mcp.tools;

import com.example.mcp.CartItemRepository;
import com.example.mcp.entity.CartItem;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ShoppingCartMCPService {
    private final CartItemRepository cartItemRepository;

    public ShoppingCartMCPService(CartItemRepository cartItemRepository) {
        this.cartItemRepository = cartItemRepository;
    }

    // catalog repo = temp db
    private static final Map<String, Double> PRODUCTS = Map.of(
            "Roborock", 1050.00,
            "TP-Link", 30.00,
            "Xiaomi", 450.00,
            "Rowenta", 107.00,
            "Apple", 886.00,
            "Lenovo", 700.00
    );
    /**
     * Tools:
     * 1) addToCart (add product to cart)
     * 2) removeFromCart (remove product from cart)
     * 3) getCart (get products from cart)
     * 4) getCartTotal (get total price from cart)
     */

    @Tool(name = "addToCart",
    description = "Add a product to the shopping cart. If product exists increase the quantity.")
    public String addToCart(@ToolParam String productName, @ToolParam int quantity) {
        if (!PRODUCTS.containsKey(productName)) {
            return "Product NOT found.";
        }

        Double price = PRODUCTS.get(productName);
        CartItem cartItem = cartItemRepository.findByProductId(productName);
        if (cartItem == null) {
            cartItem = new CartItem();
            cartItem.setProductId(productName);
            cartItem.setProductName(productName);
            cartItem.setQuantity(quantity);
        } else {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        }
        cartItem.setPrice(cartItem.getQuantity() * price);
        cartItemRepository.save(cartItem);
        return quantity + " " + productName + " added to cart. Total price: " + cartItem.getPrice();
    }

    @Tool(name = "removeFromCart",
    description = "Remove a product from the shopping cart.")
    public String removeFromCart(@ToolParam String productName) {
        cartItemRepository.deleteByProductId(productName);
        return productName + " deleted from cart.";
    }

    @Tool(name = "getCart",
    description = "Fetch a product from the shopping cart.")
    public List<CartItem> getCart(@ToolParam String productName) {
       return cartItemRepository.findAll();
    }

    @Tool(name = "getCartTotal",
    description = "Calculate the total price of all items in the shopping cart and return the total price.")
    public double getCartTotal() {
        return cartItemRepository.findAll().stream()
                .mapToDouble(CartItem::getPrice)
                .sum();
    }
}

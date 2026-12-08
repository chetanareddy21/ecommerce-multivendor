package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.model.Cart;
import com.govind.ecommerce.model.CartItem;
import com.govind.ecommerce.model.Product;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.repository.CartItemRepository;
import com.govind.ecommerce.repository.CartRepository;
import com.govind.ecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;

    @Override
    public CartItem addCartItem(User user, Product product, String size, int quantity) {
        Cart cart = findUserCart(user);
        CartItem isPresent = cartItemRepository.findByCartAndProductAndSize(cart, product, size);
        if (isPresent == null) {
            CartItem cartItem = new CartItem();
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
            cartItem.setUserId(user.getId());
            cartItem.setSize(size);
            cartItem.setMrpPrice(product.getMrpPrice() * quantity);
            cartItem.setSellingPrice(product.getSellingPrice() * quantity);
            cart.getCartItem().add(cartItem);
            cartItem.setCart(cart);

            CartItem savedItem = cartItemRepository.save(cartItem);

            // Recalculate and persist totals now that a new item was added
            findUserCart(user);

            return savedItem;
        }
        return isPresent;
    }

    @Override
    public Cart findUserCart(User user) {
        Cart cart = cartRepository.findByUserId(user.getId());

        int totalPrice = 0;
        int totalDiscountPrice = 0;
        int totalItem = 0;
        for (CartItem cartItem : cart.getCartItem()) {
            totalPrice += cartItem.getMrpPrice();
            totalDiscountPrice += cartItem.getSellingPrice();
            totalItem += cartItem.getQuantity();
        }
        cart.setTotalMrpPrice(totalPrice);
        cart.setTotalItem(totalItem);
        cart.setTotalSellingPrice(totalDiscountPrice);
        if (totalPrice > 0) {
            cart.setDiscount(calculateDiscountPercentage(totalPrice, totalDiscountPrice));
        } else {
            cart.setDiscount(0);
        }
        cart.setTotalItem(totalItem);

        // FIX: persist the recalculated totals back to the database.
        // Without this, the DB kept stale/zero values even though this
        // method computed the correct numbers in memory.
        return cartRepository.save(cart);
    }

    private int calculateDiscountPercentage(Integer mrpPrice, Integer sellingPrice) {
        if (mrpPrice <= 0) {
            throw new IllegalArgumentException("Actual price must be greater than 0");
        }
        double discount = mrpPrice - sellingPrice;
        double discountPercentage = (discount / mrpPrice) * 100;
        return (int) discountPercentage;
    }
}
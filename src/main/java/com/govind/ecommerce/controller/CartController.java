package com.govind.ecommerce.controller;

import com.govind.ecommerce.exceptions.ProductException;
import com.govind.ecommerce.model.Cart;
import com.govind.ecommerce.model.CartItem;
import com.govind.ecommerce.model.Product;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.request.AddItemRequest;
import com.govind.ecommerce.response.ApiResponse;
import com.govind.ecommerce.service.CartItemService;
import com.govind.ecommerce.service.CartService;
import com.govind.ecommerce.service.ProductService;
import com.govind.ecommerce.service.UserService;
import jdk.jshell.spi.ExecutionControl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;
    private final CartItemService cartItemService;
    private final UserService userService;
    private final ProductService productService;

    @GetMapping
    public ResponseEntity<Cart> findUserCartHandler(
            @RequestHeader("Authorization") String jwt) throws Exception {

    User user = userService.findUserByJwtToken(jwt);
    Cart cart = cartService.findUserCart(user);
    return new ResponseEntity<Cart>(cart,HttpStatus.OK);
}
@PutMapping("/add")
    public ResponseEntity<CartItem> addCartItem(@RequestBody AddItemRequest req,
                                                @RequestHeader("Authorization") String jwt) throws ProductException, Exception{
        User user = userService.findUserByJwtToken(jwt);
        Product product= productService.findProductById(req.getProductId());
        CartItem item=cartService.addCartItem(user,product,req.getSize(),req.getQuantity());
        ApiResponse res=new ApiResponse();
        res.setMessage("item added to cart sucessfully");
        return new ResponseEntity<>(item,HttpStatus.OK);
}
@DeleteMapping("/item/{cartItemId}")
    public ResponseEntity<ApiResponse>deleteCartItemHandler(
            @PathVariable Long cartItemId,
            @RequestHeader("Authorization") String jwt)
    throws Exception{
        User user=userService.findUserByJwtToken(jwt);
        cartItemService.removeCartItem(user.getId(),cartItemId);
        ApiResponse res=new ApiResponse();
        res.setMessage("item remove from the cart sucessfully");
        return new ResponseEntity<>(res,HttpStatus. ACCEPTED);
}
@PutMapping("/item/{cartItemId}")
    public ResponseEntity<CartItem>updateCartItemHandler(
            @PathVariable Long cartItemId,
            @RequestBody CartItem cartItem,
            @RequestHeader("Authorization") String jwt)
    throws Exception {
    User user = userService.findUserByJwtToken(jwt);
    CartItem updateCartItem = null;
    if (cartItem.getQuantity() > 0) {
        updateCartItem = cartItemService.updateCartItem(user.getId(),
                cartItemId, cartItem);

    }
    return new ResponseEntity<>(updateCartItem, HttpStatus.ACCEPTED);
}


}



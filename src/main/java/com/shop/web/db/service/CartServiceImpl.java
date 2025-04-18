package com.shop.web.db.service;

import com.shop.web.db.entity.Cart;
import com.shop.web.db.exception.CartException;
import com.shop.web.db.model.CartRequest;
import com.shop.web.db.repository.CartRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    CartRepository cartRepository;

    @Autowired
    CustomMongoTemplate customMongoTemplate;

    @Override
    public Cart addProductInCart(CartRequest cartRequest) {
        try {
            Cart cart;
            Optional<Cart> cartOptional = cartRepository.findById(cartRequest.getUserId());
            if (cartOptional.isPresent()) {
                boolean itemExists = cartOptional.get().getCartItems().stream()
                        .anyMatch(item -> item.getProductId().equals(cartRequest.getCartItem().getProductId()));

                if (!itemExists) {
                    cartOptional.get().getCartItems().add(cartRequest.getCartItem());
                    cart = cartRepository.save(cartOptional.get());
                } else {
                    throw new CartException("Item is already in the cart");
                }
            } else {
                cart = cartRepository.save(CartRequest.convertToCart(cartRequest));
            }
            return cart;
        } catch (Exception e) {
            throw new CartException(e.getMessage());
        }
    }

    @Override
    public Cart deleteProductsInCart(String userId, String productIds) {
        try {
            Cart cart = customMongoTemplate.deleteProductInCart(userId, productIds);
            if (Objects.isNull(cart)) {
                throw new CartException("Cart Is Empty");
            }
            return cart;
        } catch (Exception e) {
            throw new CartException(e.getMessage());
        }
    }

    @Override
    public void deleteCart(String userId) {
        cartRepository.deleteById(userId);
    }

    @Override
    public Cart updateProductQuantity(String userId, String productId, int newQuantity) {
        try {
            return customMongoTemplate.updateItemQuantity(userId, productId, newQuantity);
        } catch (Exception e) {
            throw new CartException(e.getMessage());
        }
    }

    @Override
    public Cart getCart(String userId) {
        return cartRepository.findById(userId).orElseGet(Cart::new);
    }
}

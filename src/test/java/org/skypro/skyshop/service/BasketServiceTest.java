package org.skypro.skyshop.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.exception.NoSuchProductException;
import org.skypro.skyshop.model.basket.BasketItem;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.skypro.skyshop.model.product.Product;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasketServiceTest {

    @InjectMocks
    private BasketService basketService;

    @Mock
    private ProductBasket productBasket;

    @Mock
    private StorageService storageService;

    private UUID existingProductId;
    private UUID nonExistingProductId;
    private Product existingProduct;

    @BeforeEach
    void setUp() {
        existingProductId = UUID.randomUUID();
        nonExistingProductId = UUID.randomUUID();
        existingProduct = mock(Product.class);
        when(existingProduct.getId()).thenReturn(existingProductId);
        when(existingProduct.getPrice()).thenReturn(1000);
    }

    @Test
    void addProductToBasket_whenProductExists_addsToBasket() {
        // StorageService возвращает Product, а не Optional<Product>
        when(storageService.getProductById(existingProductId))
                .thenReturn(existingProduct);

        basketService.addProductToBasket(existingProductId);

        verify(storageService, times(1)).getProductById(existingProductId);
        verify(productBasket, times(1)).addProduct(existingProductId);
    }

    @Test
    void addProductToBasket_whenProductDoesNotExist_throwsException() {
        // StorageService выбрасывает исключение, а не возвращает Optional.empty()
        when(storageService.getProductById(nonExistingProductId))
                .thenThrow(new NoSuchProductException("Товар не найден"));

        assertThrows(NoSuchProductException.class, () -> {
            basketService.addProductToBasket(nonExistingProductId);
        });

        verify(storageService, times(1)).getProductById(nonExistingProductId);
        verify(productBasket, never()).addProduct(any(UUID.class));
    }

    @Test
    void getUserBasket_whenBasketIsEmpty_returnsEmptyUserBasket() {
        Map<UUID, Integer> emptyMap = Collections.emptyMap();
        when(productBasket.getItems()).thenReturn(emptyMap);

        UserBasket result = basketService.getUserBasket();

        assertNotNull(result);
        assertTrue(result.getItems().isEmpty());
        assertEquals(0, result.getTotal());

        verify(storageService, never()).getProductById(any(UUID.class));
    }

    @Test
    void getUserBasket_whenBasketHasItems_returnsCorrectUserBasket() {
        int quantity = 2;
        Map<UUID, Integer> basketMap = Collections.singletonMap(existingProductId, quantity);
        when(productBasket.getItems()).thenReturn(basketMap);
        // Возвращаем Product, а не Optional<Product>
        when(storageService.getProductById(existingProductId))
                .thenReturn(existingProduct);

        UserBasket result = basketService.getUserBasket();

        assertNotNull(result);
        assertEquals(1, result.getItems().size());

        BasketItem item = result.getItems().get(0);
        assertEquals(existingProduct, item.getProduct());
        assertEquals(quantity, item.getQuantity());

        assertEquals(2000, result.getTotal());

        verify(storageService, times(1)).getProductById(existingProductId);
    }

    @Test
    void getUserBasket_whenStorageMissingItem_throwsException() {
        Map<UUID, Integer> basketMap = Collections.singletonMap(nonExistingProductId, 1);
        when(productBasket.getItems()).thenReturn(basketMap);

        // StorageService выбрасывает исключение для несуществующего товара
        when(storageService.getProductById(nonExistingProductId))
                .thenThrow(new NoSuchProductException("Товар не найден"));

        assertThrows(NoSuchProductException.class, () -> {
            basketService.getUserBasket();
        });

        verify(storageService, times(1)).getProductById(nonExistingProductId);
    }
}
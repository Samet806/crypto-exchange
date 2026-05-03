package com.crypto_exchange.matching_engine.service;

import com.cryptoexchange.matching_engine.grpc.MatchingOrderRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderBookService {

    private final RedisTemplate<String, String> redisTemplate;

    /**
     * Order'ı orderbook'a ekler.
     * Sorted set'e (fiyata göre sıralı) ve hash'e (detay) yazar.
     */


    public void addOrder(MatchingOrderRequest order) {
        String symbol = normalizeSymbol(order.getSymbol());
        String orderbookKey = buildOrderbookKey(symbol, order.getSide());
        String orderKey = buildOrderKey(order.getOrderId());

        double price = Double.parseDouble(order.getPrice());

        Boolean zaddResult = redisTemplate.opsForZSet().add(orderbookKey, order.getOrderId(), price);

        Map<String, String> orderData = new HashMap<>();
        orderData.put("orderId", order.getOrderId());
        orderData.put("userId", order.getUserId());
        orderData.put("symbol", order.getSymbol());
        orderData.put("side", order.getSide());
        orderData.put("price", order.getPrice());
        orderData.put("amount", order.getAmount());
        orderData.put("remainingAmount", order.getAmount());

        redisTemplate.opsForHash().putAll(orderKey, orderData);

        log.info("Order added to orderbook: orderId={}, symbol={}, side={}, price={}",
                order.getOrderId(), symbol, order.getSide(), price);
    }

    /**
     * Order'ı orderbook'tan siler.
     * Sorted set'ten ve hash'ten kaldırır.
     */
    public boolean removeOrder(String orderId, String symbol) {
        String normalized = normalizeSymbol(symbol);

        // Side bilinmediği için iki orderbook'tan da silmeyi dene
        Long removedFromBuy = redisTemplate.opsForZSet()
                .remove("orderbook:" + normalized + ":BUY", orderId);
        Long removedFromSell = redisTemplate.opsForZSet()
                .remove("orderbook:" + normalized + ":SELL", orderId);

        // Hash'ten sil
        Boolean hashDeleted = redisTemplate.delete(buildOrderKey(orderId));

        boolean removed = (removedFromBuy != null && removedFromBuy > 0) ||
                (removedFromSell != null && removedFromSell > 0);

        if (removed) {
            log.info("Order removed from orderbook: orderId={}, symbol={}", orderId, normalized);
        } else {
            log.warn("Order not found in orderbook: orderId={}, symbol={}", orderId, normalized);
        }

        return removed;
    }

    /**
     * Order detayını hash'ten çeker.
     */
    public Map<Object, Object> getOrderDetails(String orderId) {
        return redisTemplate.opsForHash().entries(buildOrderKey(orderId));
    }

    /**
     * Belirli orderbook'taki tüm orderId'leri (sıralı) döner.
     * BUY için yüksekten düşüğe, SELL için düşükten yükseğe.
     */
    public Set<String> getTopOrders(String symbol, String side, int count) {
        String normalized = normalizeSymbol(symbol);
        String key = "orderbook:" + normalized + ":" + side;

        if ("BUY".equals(side)) {
            // BUY: yüksek fiyat üstte (en iyi alıcı = en yüksek teklif)
            return redisTemplate.opsForZSet().reverseRange(key, 0, count - 1);
        } else {
            // SELL: düşük fiyat üstte (en iyi satıcı = en düşük teklif)
            return redisTemplate.opsForZSet().range(key, 0, count - 1);
        }
    }

    private String normalizeSymbol(String symbol) {
        return symbol.replace("/", "");
    }

    private String buildOrderbookKey(String symbol, String side) {
        String result= "orderbook:" + normalizeSymbol(symbol) + ":" + side;
        log.info("Debug orderkey:{}",result);
        return result;
    }

    private String buildOrderKey(String orderId) {
        return "order:" + orderId;
    }
}
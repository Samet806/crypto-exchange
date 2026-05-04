package com.crypto_exchange.order_service.mapper;


import com.crypto_exchange.order_service.dto.response.OrderResponse;
import com.crypto_exchange.order_service.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "remainingAmount", expression = "java(order.getRemainingAmount())")
    OrderResponse toResponse(Order order);
}

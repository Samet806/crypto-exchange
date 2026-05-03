package com.crypto_exchange.order_service.mapper;


import com.crypto_exchange.order_service.dto.response.OrderResponse;
import com.crypto_exchange.order_service.entity.Order;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderResponse toResponse(Order order);
}

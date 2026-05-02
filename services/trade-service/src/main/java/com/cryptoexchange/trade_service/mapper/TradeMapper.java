package com.cryptoexchange.trade_service.mapper;

import com.cryptoexchange.trade_service.dto.response.TradeSpecialResponse;
import com.cryptoexchange.trade_service.entity.Trade;
import com.cryptoexchange.trade_service.event.TradeExecutedEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TradeMapper {


    TradeSpecialResponse toResponse(Trade trade);

    @Mapping(target = "tradeId", source = "id")
    TradeExecutedEvent toEvent(Trade trade);

    @Mapping(target = "id", ignore = true)
    Trade toEntity(TradeExecutedEvent event);

    List<TradeSpecialResponse> toResponseList(List<Trade> trades);
}
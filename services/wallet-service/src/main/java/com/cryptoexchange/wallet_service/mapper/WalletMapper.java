package com.cryptoexchange.wallet_service.mapper;


import com.cryptoexchange.wallet_service.dto.response.BalanceResponse;
import com.cryptoexchange.wallet_service.dto.response.TransactionResponse;
import com.cryptoexchange.wallet_service.dto.response.WalletResponse;
import com.cryptoexchange.wallet_service.entity.Balance;
import com.cryptoexchange.wallet_service.entity.Wallet;
import com.cryptoexchange.wallet_service.entity.WalletTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel="spring")
public interface WalletMapper {


    @Mapping(target = "walletId" , source = "id")
   WalletResponse toWalletResponse(Wallet wallet);

    @Mapping(target = "totalAmount", expression = "java(balance.getTotalAmount())")
    BalanceResponse toBalanceResponse(Balance balance);

    TransactionResponse toTransactionResponse(WalletTransaction tx);
}

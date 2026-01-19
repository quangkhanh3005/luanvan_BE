package com.example.luanvan.mapper;

import com.example.luanvan.dto.response.VoucherDTOResponse;
import com.example.luanvan.entity.Voucher;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VoucherMapper {
    VoucherDTOResponse voucherToVoucherDTOResponse(Voucher voucher);
    List<VoucherDTOResponse> voucherDtoResponseList(List<Voucher> vouchers);
}

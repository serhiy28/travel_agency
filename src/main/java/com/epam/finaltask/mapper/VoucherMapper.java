package com.epam.finaltask.mapper;

import com.epam.finaltask.dto.VoucherDTO;
import com.epam.finaltask.model.Voucher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VoucherMapper {

    @Mapping(target = "user", ignore = true)
    Voucher toVoucher(VoucherDTO voucherDTO);

    @Mapping(source = "user.id", target = "userId")
    VoucherDTO toVoucherDTO(Voucher voucher);
}

package com.epam.finaltask.restcontroller;

import com.epam.finaltask.dto.ApiResponse;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.Role;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.VoucherStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/meta")
public class MetaRestController {

    @GetMapping("/voucher-options")
    public ApiResponse<Map<String, Object>> voucherOptions() {
        Map<String, Object> options = Map.of(
                "tourTypes", TourType.values(),
                "transferTypes", TransferType.values(),
                "hotelTypes", HotelType.values(),
                "voucherStatuses", VoucherStatus.values(),
                "roles", Role.values()
        );

        return ApiResponse.success("Voucher options fetched", options);
    }
}

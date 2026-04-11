package com.epam.finaltask.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class VoucherDTO {

    private String id;

    @NotBlank(message = "{validation.voucher.title.required}")
    private String title;

    @NotBlank(message = "{validation.voucher.description.required}")
    private String description;

    @NotNull(message = "{validation.voucher.price.required}")
    @Positive(message = "{validation.voucher.price.positive}")
    private Double price;

    @NotBlank(message = "{validation.voucher.tour.required}")
    private String tourType;

    @NotBlank(message = "{validation.voucher.transfer.required}")
    private String transferType;

    @NotBlank(message = "{validation.voucher.hotel.required}")
    private String hotelType;

    @NotBlank(message = "{validation.voucher.status.required}")
    private String status;

    @NotNull(message = "{validation.voucher.arrival.required}")
    private LocalDate arrivalDate;

    @NotNull(message = "{validation.voucher.eviction.required}")
    private LocalDate evictionDate;

	private Boolean isHot;
    private UUID userId;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Double getPrice() {
		return price;
	}

	public void setPrice(Double price) {
		this.price = price;
	}

	public String getTourType() {
		return tourType;
	}

	public void setTourType(String tourType) {
		this.tourType = tourType;
	}

	public String getTransferType() {
		return transferType;
	}

	public void setTransferType(String transferType) {
		this.transferType = transferType;
	}

	public String getHotelType() {
		return hotelType;
	}

	public void setHotelType(String hotelType) {
		this.hotelType = hotelType;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDate getArrivalDate() {
		return arrivalDate;
	}

	public void setArrivalDate(LocalDate arrivalDate) {
		this.arrivalDate = arrivalDate;
	}

	public LocalDate getEvictionDate() {
		return evictionDate;
	}

	public void setEvictionDate(LocalDate evictionDate) {
		this.evictionDate = evictionDate;
	}

	public UUID getUserId() {
		return userId;
	}

	public void setUserId(UUID userId) {
		this.userId = userId;
	}

	public Boolean getIsHot() {
		return isHot;
	}

	public void setIsHot(Boolean isHot) {
		this.isHot = isHot;
	}
}

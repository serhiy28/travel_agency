package com.epam.finaltask.service;

import com.epam.finaltask.dto.VoucherDTO;
import com.epam.finaltask.mapper.VoucherMapper;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.repository.VoucherRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class VoucherServiceImpl implements VoucherService {

    private static final Logger log = LoggerFactory.getLogger(VoucherServiceImpl.class);
    private static final Comparator<Voucher> HOT_FIRST_COMPARATOR = Comparator
            .comparing(Voucher::getIsHot)
            .reversed()
            .thenComparing(Voucher::getArrivalDate, Comparator.nullsLast(Comparator.naturalOrder()));

    private final VoucherRepository voucherRepository;
    private final VoucherMapper voucherMapper;
    private final UserRepository userRepository;

    @Autowired
    public VoucherServiceImpl(
            VoucherRepository voucherRepository,
            VoucherMapper voucherMapper,
            UserRepository userRepository
    ) {
        this.voucherRepository = voucherRepository;
        this.voucherMapper = voucherMapper;
        this.userRepository = userRepository;
    }

    @Override
    public VoucherDTO create(VoucherDTO voucherDTO) {
        Voucher voucher = voucherMapper.toVoucher(voucherDTO);
        if (voucherDTO.getUserId() != null) {
            User user = userRepository.findById(voucherDTO.getUserId())
                    .orElseThrow(() -> new RuntimeException("User with this ID was not found"));
            voucher.setUser(user);
        }

        Voucher savedVoucher = voucherRepository.save(voucher);
        log.info("Voucher '{}' created", savedVoucher.getTitle());
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Override
    @Transactional
    public VoucherDTO order(String id, String userId) {
        Voucher voucher = findVoucherById(id);
        User user = findUserById(userId);

        if (voucher.getUser() != null) {
            throw new IllegalStateException("voucher.already.ordered");
        }
        if (voucher.getStatus() == VoucherStatus.PAID) {
            throw new IllegalStateException("voucher.reorder.paid");
        }

        voucher.setUser(user);
        voucher.setStatus(VoucherStatus.REGISTERED);

        Voucher savedVoucher = voucherRepository.save(voucher);
        log.info("Voucher '{}' ordered by user '{}'", savedVoucher.getId(), user.getUsername());
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Override
    @Transactional
    public VoucherDTO pay(String id, String userId) {
        Voucher voucher = findVoucherById(id);
        User user = findUserById(userId);

        ensureVoucherBelongsToUser(voucher, user);
        if (voucher.getStatus() != VoucherStatus.REGISTERED) {
            throw new IllegalStateException("voucher.pay.status.invalid");
        }

        BigDecimal price = voucherPrice(voucher);
        BigDecimal balance = user.getBalance() == null ? BigDecimal.ZERO : user.getBalance();
        if (balance.compareTo(price) < 0) {
            throw new IllegalStateException("voucher.balance.insufficient");
        }

        user.setBalance(balance.subtract(price));
        voucher.setStatus(VoucherStatus.PAID);

        userRepository.save(user);
        Voucher savedVoucher = voucherRepository.save(voucher);
        log.info("Voucher '{}' paid by user '{}'", savedVoucher.getId(), user.getUsername());
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Override
    @Transactional
    public VoucherDTO cancel(String id, String userId) {
        Voucher voucher = findVoucherById(id);
        User user = findUserById(userId);

        ensureVoucherBelongsToUser(voucher, user);
        if (voucher.getStatus() != VoucherStatus.REGISTERED) {
            throw new IllegalStateException("voucher.cancel.status.invalid");
        }

        voucher.setStatus(VoucherStatus.CANCELED);
        voucher.setUser(null);

        Voucher savedVoucher = voucherRepository.save(voucher);
        log.info("Voucher '{}' canceled by user '{}'", savedVoucher.getId(), user.getUsername());
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Override
    public VoucherDTO update(String id, VoucherDTO voucherDTO) {
        Voucher voucher = findVoucherById(id);
        if (voucherDTO.getTitle() != null) {
            voucher.setTitle(voucherDTO.getTitle());
        }
        if (voucherDTO.getDescription() != null) {
            voucher.setDescription(voucherDTO.getDescription());
        }
        if (voucherDTO.getPrice() != null) {
            voucher.setPrice(voucherDTO.getPrice());
        }
        if (voucherDTO.getTourType() != null) {
            voucher.setTourType(TourType.valueOf(voucherDTO.getTourType()));
        }
        if (voucherDTO.getTransferType() != null) {
            voucher.setTransferType(TransferType.valueOf(voucherDTO.getTransferType()));
        }
        if (voucherDTO.getHotelType() != null) {
            voucher.setHotelType(HotelType.valueOf(voucherDTO.getHotelType()));
        }
        if (voucherDTO.getStatus() != null) {
            voucher.setStatus(VoucherStatus.valueOf(voucherDTO.getStatus()));
        }
        if (voucherDTO.getArrivalDate() != null) {
            voucher.setArrivalDate(voucherDTO.getArrivalDate());
        }
        if (voucherDTO.getEvictionDate() != null) {
            voucher.setEvictionDate(voucherDTO.getEvictionDate());
        }
        if (voucherDTO.getIsHot() != null) {
            voucher.setIsHot(voucherDTO.getIsHot());
        }
        if (voucherDTO.getUserId() != null) {
            User user = userRepository.findById(voucherDTO.getUserId())
                    .orElseThrow(() -> new RuntimeException("User with this ID was not found"));
            voucher.setUser(user);
        }

        Voucher updatedVoucher = voucherRepository.save(voucher);
        log.info("Voucher '{}' updated", updatedVoucher.getId());
        return voucherMapper.toVoucherDTO(updatedVoucher);
    }

    @Override
    public VoucherDTO getById(String id) {
        return voucherMapper.toVoucherDTO(findVoucherById(id));
    }

    @Override
    public void delete(String voucherId) {
        if (!voucherRepository.existsById(UUID.fromString(voucherId))) {
            throw new RuntimeException("Voucher with id " + voucherId + " not found!");
        }
        voucherRepository.deleteById(UUID.fromString(voucherId));
        log.info("Voucher '{}' deleted", voucherId);
    }

    @Override
    public VoucherDTO changeHotStatus(String id, VoucherDTO voucherDTO) {
        Voucher voucher = findVoucherById(id);
        voucher.setIsHot(Boolean.TRUE.equals(voucherDTO.getIsHot()));
        Voucher savedVoucher = voucherRepository.save(voucher);
        log.info("Voucher '{}' hot flag changed to {}", id, savedVoucher.getIsHot());
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Override
    @Transactional
    public VoucherDTO changeVoucherStatus(String id, VoucherDTO voucherDTO) {
        Voucher voucher = findVoucherById(id);
        if (voucherDTO.getStatus() == null) {
            throw new IllegalArgumentException("Voucher status can only be changed to PAID or CANCELED");
        }

        VoucherStatus newStatus = VoucherStatus.valueOf(voucherDTO.getStatus());
        if (newStatus != VoucherStatus.PAID && newStatus != VoucherStatus.CANCELED) {
            throw new IllegalArgumentException("Voucher status can only be changed to PAID or CANCELED");
        }
        if (voucher.getStatus() != VoucherStatus.REGISTERED) {
            throw new IllegalStateException("Only vouchers with REGISTERED status can be moved to PAID or CANCELED");
        }

        voucher.setStatus(newStatus);
        if (newStatus == VoucherStatus.CANCELED) {
            voucher.setUser(null);
        }
        Voucher savedVoucher = voucherRepository.save(voucher);
        log.info("Voucher '{}' business status changed to {}", id, savedVoucher.getStatus());
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Override
    public List<VoucherDTO> findAllByUserId(String userId) {
        List<Voucher> vouchers = voucherRepository.findAllByUserId(UUID.fromString(userId));
        return mapSorted(vouchers);
    }

    @Override
    public List<VoucherDTO> findAllByTourType(TourType tourType) {
        List<Voucher> vouchers = voucherRepository.findAllByTourType(tourType);
        return mapSorted(vouchers);
    }

    @Override
    public List<VoucherDTO> findAllByTransferType(String transferType) {
        List<Voucher> vouchers = voucherRepository.findAllByTransferType(TransferType.valueOf(transferType));
        return mapSorted(vouchers);
    }

    @Override
    public List<VoucherDTO> findAllByPrice(Double price) {
        List<Voucher> vouchers = voucherRepository.findAllByPrice(price);
        return mapSorted(vouchers);
    }

    @Override
    public List<VoucherDTO> findAllByHotelType(HotelType hotelType) {
        List<Voucher> vouchers = voucherRepository.findAllByHotelType(hotelType);
        return mapSorted(vouchers);
    }

    @Override
    public List<VoucherDTO> findAll() {
        List<Voucher> vouchers = voucherRepository.findAllByOrderByIsHotDescArrivalDateAsc();
        return mapSorted(vouchers);
    }

    private Voucher findVoucherById(String id) {
        return voucherRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new RuntimeException("Voucher with id " + id + " not found!"));
    }

    private User findUserById(String userId) {
        return userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException("User with this ID was not found"));
    }

    private void ensureVoucherBelongsToUser(Voucher voucher, User user) {
        if (voucher.getUser() == null || !voucher.getUser().getId().equals(user.getId())) {
            throw new IllegalStateException("voucher.owner.invalid");
        }
    }

    private BigDecimal voucherPrice(Voucher voucher) {
        if (voucher.getPrice() == null || voucher.getPrice() <= 0) {
            throw new IllegalStateException("voucher.price.invalid");
        }
        return BigDecimal.valueOf(voucher.getPrice());
    }

    private List<VoucherDTO> mapSorted(List<Voucher> vouchers) {
        return vouchers.stream()
                .sorted(HOT_FIRST_COMPARATOR)
                .map(voucherMapper::toVoucherDTO)
                .collect(Collectors.toList());
    }
}

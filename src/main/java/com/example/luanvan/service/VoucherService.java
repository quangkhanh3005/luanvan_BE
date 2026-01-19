package com.example.luanvan.service;

import com.example.luanvan.dto.request.CheckVoucherRequest;
import com.example.luanvan.dto.request.VoucherRequest;
import com.example.luanvan.dto.response.VoucherDTOResponse;
import com.example.luanvan.entity.Voucher;
import com.example.luanvan.enums.VoucherType;
import com.example.luanvan.mapper.VoucherMapper;
import com.example.luanvan.repository.OrderRepository;
import com.example.luanvan.repository.VoucherRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class VoucherService {
    private final VoucherRepository voucherRepository;
    private final VoucherMapper voucherMapper;
    private final OrderRepository orderRepository;
    public VoucherService(VoucherRepository voucherRepository, VoucherMapper voucherMapper, OrderRepository orderRepository) {
        this.voucherRepository = voucherRepository;
        this.voucherMapper = voucherMapper;
        this.orderRepository = orderRepository;
    }
    public List<VoucherDTOResponse> getAllVouchers() {
        List<Voucher> vouchers = voucherRepository.findAll();
        return voucherMapper.voucherDtoResponseList(vouchers);
    }
    public Voucher findVoucherById(int id) {
        Voucher voucher= voucherRepository.findById(id).orElseThrow(()->new NoSuchElementException("Mã giảm giá không tồn tại"));
        return voucher;
    }
    public VoucherDTOResponse checkVoucherByCode(CheckVoucherRequest checkVoucherRequest) {
        Voucher voucher= voucherRepository.findVoucherByCode(checkVoucherRequest.getCode()).orElseThrow(()->new NoSuchElementException("Mã giảm giá không tồn tại"));
        LocalDate dateNow = LocalDate.now();
        if(dateNow.isBefore(voucher.getStartDate())){
            throw new IllegalArgumentException("Mã giảm giá chưa đến ngày áp dụng");
        }
        if(dateNow.isAfter(voucher.getEndDate())){
            throw new IllegalArgumentException("Mã giảm giá đã hết hạn");
        }
        return voucherMapper.voucherToVoucherDTOResponse(voucher);
    }
    public VoucherDTOResponse createVoucher(VoucherRequest request) {
        String code = request.getCode();
        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();
        Integer value = request.getValue();
        LocalDate dateNow = LocalDate.now();
        if(code ==null ||code.trim().isEmpty()){
            throw new IllegalArgumentException("Mã khuyến mãi không được để trống");
        }
        if(startDate == null){
            throw new IllegalArgumentException("Ngày bắt đầu không được để trống");
        }
        if(endDate == null){
            throw new IllegalArgumentException("Ngày kết thúc không được để trống");
        }
        if(value == null){
            throw new IllegalArgumentException("Vui lòng nhập giá trị khuyến mãi");
        }
        if(voucherRepository.existsVoucherByCodeIgnoreCase(code.trim())){
            throw new IllegalArgumentException("Mã khuyến mã đã tồn tại");
        }
        if(startDate.isBefore(dateNow)){
            throw new IllegalArgumentException("Ngày bắt đầu phải lớn hơn hoặc bằng ngày hiện tại");
        }
        if(startDate.isAfter(endDate)){
            throw new IllegalArgumentException("Ngày kết thúc không được nhỏ hơn ngày bắt đầu");
        }
        if (value<1000) {
            throw new IllegalArgumentException("Giá trị giảm giá theo giá tiền phải lớn hơn 1000");
        }
        Voucher voucher=new Voucher();
        voucher.setCode(code.trim());
        voucher.setStartDate(startDate);
        voucher.setEndDate(endDate);
        voucher.setValue(value);
        voucher= voucherRepository.save(voucher);
        return voucherMapper.voucherToVoucherDTOResponse(voucher);
    }
    public VoucherDTOResponse editVoucher(int id,VoucherRequest request) {
        Voucher voucher=findVoucherById(id);
        String code = request.getCode();
        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();
        Integer value = request.getValue();
        LocalDate dateNow = LocalDate.now();
        if(code ==null ||code.trim().isEmpty()){
            throw new IllegalArgumentException("Mã khuyến mãi không được để trống");
        }
        if(startDate == null){
            throw new IllegalArgumentException("Ngày bắt đầu không được để trống");
        }
        if(endDate == null){
            throw new IllegalArgumentException("Ngày kết thúc không được để trống");
        }
        if(value == null){
            throw new IllegalArgumentException("Vui lòng nhập giá trị khuyến mãi");
        }
        if(voucher.getStartDate().isBefore(dateNow)){
            if(!code.equals(voucher.getCode())){
                throw new IllegalArgumentException("Mã giảm giá đã qua ngày bắt đầu không được sửa mã áp dụng");
            }
            if(value!=voucher.getValue()){
                throw new IllegalArgumentException("Mã giảm giá đã qua ngày bắt đầu sử dụng không được sửa giá trị");
            }
            if(!startDate.isEqual(voucher.getStartDate())){
                throw new IllegalArgumentException("Mã giảm giá đã qua ngày bắt đầu không thể sửa ngày bắt đầu");
            }
        }
        if(orderRepository.existsByVoucherId(voucher.getId())){
            if(!code.equals(voucher.getCode())){
                throw new IllegalArgumentException("Mã giảm giá đã được sử dụng không được sửa mã áp dụng");
            }
            if(value!=voucher.getValue()){
                throw new IllegalArgumentException("Mã giảm giá đã được sử dụng không được sửa giá trị");
            }
            if(!startDate.isEqual(voucher.getStartDate())){
                    throw new IllegalArgumentException("Mã giảm giá đã được sử dụng không được sửa ngày bắt đầu");
            }
        }

        if(!startDate.isEqual(voucher.getStartDate())){
            if(startDate.isBefore(dateNow)){
                throw new IllegalArgumentException("Ngày bắt đầu phải lớn hơn hoặc bằng ngày hiện tại");
            }
        }

        if(!code.trim().equalsIgnoreCase(voucher.getCode())){
            if(voucherRepository.existsVoucherByCodeIgnoreCase(code.trim())){
                throw new IllegalArgumentException("Mã khuyến mã đã tồn tại");
            }
        }
        if(!endDate.isEqual(voucher.getEndDate())){
            if(endDate.isBefore(dateNow)){
                throw new IllegalArgumentException("Ngày kết thúc phải lớn hơn hoặc bằng ngày hiện tại");
            }
        }
        if(startDate.isAfter(endDate)){
            throw new IllegalArgumentException("Ngày bắt đầu không được lớn hơn ngày kết thúc");
        }
        if (value<1000) {
            throw new IllegalArgumentException("Giá trị giảm giá theo giá tiền phải lớn hơn 1000");
        }
        voucher.setCode(code.trim());
        voucher.setStartDate(startDate);
        voucher.setEndDate(endDate);
        voucher.setValue(value);
        voucher=voucherRepository.save(voucher);
        return voucherMapper.voucherToVoucherDTOResponse(voucher);
    }
    public void deleteVoucher(int id) {
        Voucher voucher=findVoucherById(id);
        if(orderRepository.existsByVoucherId(id)){
            throw new IllegalArgumentException("Mã giảm giá đã được sử dụng trong đơn hàng không thể xóa");
        }
        voucherRepository.delete(voucher);
    }
}

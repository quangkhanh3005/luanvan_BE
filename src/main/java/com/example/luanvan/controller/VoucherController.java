package com.example.luanvan.controller;

import com.example.luanvan.dto.request.CheckVoucherRequest;
import com.example.luanvan.dto.request.VoucherRequest;
import com.example.luanvan.dto.response.ApiResponse;
import com.example.luanvan.dto.response.VoucherDTOResponse;
import com.example.luanvan.service.VoucherService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
public class VoucherController {
    private final VoucherService voucherService;

    public VoucherController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }
    @PostMapping("/check-voucher")
    public ResponseEntity<?> checkVoucher(@RequestBody CheckVoucherRequest checkVoucherRequest) {
        try {
            VoucherDTOResponse data=voucherService.checkVoucherByCode(checkVoucherRequest);
            ApiResponse<VoucherDTOResponse> response=ApiResponse.success(data,"Thành Công");
            return new ResponseEntity<>(response,HttpStatus.OK);
        }
        catch (NoSuchElementException e) {
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        catch (IllegalArgumentException e) {
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("/admin/voucher")
    public ResponseEntity<?> getAllVouchers() {
        return new ResponseEntity<>(voucherService.getAllVouchers(), HttpStatus.OK);
    }
    @PostMapping("/admin/voucher")
    public ResponseEntity<?> addVoucher(@RequestBody VoucherRequest request) {
        try {
            VoucherDTOResponse data=voucherService.createVoucher(request);
            ApiResponse<VoucherDTOResponse> response=ApiResponse.success(data, "Thêm thành công");
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        }
        catch (IllegalArgumentException e) {
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
    @PutMapping("/admin/voucher/{id}")
    public ResponseEntity<?> updateVoucher(@PathVariable int id,@RequestBody VoucherRequest request) {
        try {
            VoucherDTOResponse data=voucherService.editVoucher(id,request);
            ApiResponse<VoucherDTOResponse> response=ApiResponse.success(data, "Sửa thành công");
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        catch (NoSuchElementException e) {
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        catch (IllegalArgumentException e) {
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
    @DeleteMapping("/admin/voucher/{id}")
    public ResponseEntity<?> deleteVoucher(@PathVariable int id) {
        try {
            voucherService.deleteVoucher(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        catch (NoSuchElementException e) {
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        catch (IllegalArgumentException e) {
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
}

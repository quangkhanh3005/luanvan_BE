package com.example.luanvan.controller;

import com.example.luanvan.dto.request.CreateSizeRequestDTO;
import com.example.luanvan.dto.response.ApiResponse;
import com.example.luanvan.dto.response.SizeResponseDTO;
import com.example.luanvan.service.SizeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
public class SizeController {
    private final SizeService sizeService;

    public SizeController(SizeService sizeService) {
        this.sizeService = sizeService;
    }
    @GetMapping("/sizes")
    public ResponseEntity<?> getAllSizes() {
        List<SizeResponseDTO> data=sizeService.getAll();
        ApiResponse<List<SizeResponseDTO>> response=ApiResponse.success(data,"Thành Công");
        return ResponseEntity.ok(response);
    }
    @PostMapping("/admin/sizes")
    public ResponseEntity<?> create(@RequestBody CreateSizeRequestDTO request) {
        try {
            SizeResponseDTO data= sizeService.createSize(request);
            ApiResponse<SizeResponseDTO> response=ApiResponse.success(data,"Thêm kích thước thành công");
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        }catch (IllegalArgumentException iae){
            ApiResponse<?> response=ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
        }
    }
    @PutMapping("/admin/sizes/{id}")
    public ResponseEntity<?> update(@PathVariable int id, @RequestBody CreateSizeRequestDTO request) {
        try {
            SizeResponseDTO data= sizeService.update(id,request);
            ApiResponse<SizeResponseDTO> response=ApiResponse.success(data,"Sửa kích thước thành công");
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch (IllegalArgumentException iae){
            ApiResponse<?> response=ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
        }
        catch (NoSuchElementException nsee){
            ApiResponse<?> response=ApiResponse.error(nsee.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
    @DeleteMapping("/admin/sizes/{id}")
    public ResponseEntity<?> delete(@PathVariable int id) {
        try {
            sizeService.delete(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }catch (IllegalArgumentException iae){
            ApiResponse<?> response=ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
        }
        catch (NoSuchElementException nsee){
            ApiResponse<?> response=ApiResponse.error(nsee.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
}

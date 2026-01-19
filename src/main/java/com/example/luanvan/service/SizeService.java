package com.example.luanvan.service;

import com.example.luanvan.dto.request.CreateSizeRequestDTO;
import com.example.luanvan.dto.response.SizeResponseDTO;
import com.example.luanvan.entity.Size;
import com.example.luanvan.mapper.SizeMapper;
import com.example.luanvan.repository.ProductVariantRepository;
import com.example.luanvan.repository.SizeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class SizeService {
    private final SizeRepository sizeRepository;
    private final SizeMapper sizeMapper;
    private final ProductVariantRepository productVariantRepository;

    public SizeService(SizeRepository sizeRepository, SizeMapper sizeMapper, ProductVariantRepository productVariantRepository) {
        this.sizeRepository = sizeRepository;
        this.sizeMapper = sizeMapper;
        this.productVariantRepository = productVariantRepository;
    }
    public List<SizeResponseDTO> getAll() {
        List<Size> sizeList = sizeRepository.findAllByOrderByIdAsc();
        return sizeMapper.toSizeResponseDTO(sizeList);
    }
    @Transactional
    public SizeResponseDTO createSize(CreateSizeRequestDTO request){
        if(request.getName()==null){
            throw new IllegalArgumentException("Tên kích cỡ không được để trống");
        }
        if(sizeRepository.existsByNameIgnoreCase(request.getName())){
            throw new IllegalArgumentException("Kích cỡ này đã tồn tại");
        }
        Size size = new Size();
        size.setName(request.getName());
        size=sizeRepository.save(size);
        return sizeMapper.toSizeResponseDTO(size);
    }
    public Size getSizeById(int id){
        return sizeRepository.findById(id).orElseThrow(()->new NoSuchElementException("Không tìm thấy kích cỡ"));
    }
    @Transactional
    public SizeResponseDTO update(int id,CreateSizeRequestDTO request){
        Size size=getSizeById(id);
        if(request.getName()==null){
            throw new IllegalArgumentException("Tên kích cỡ không được để trống");
        }
        if(!size.getName().equalsIgnoreCase(request.getName())){
            if(sizeRepository.existsByNameIgnoreCase(request.getName())){
                throw new IllegalArgumentException("Kích cỡ này đã tồn tại");
            }
        }
        if(productVariantRepository.existsBySizeId(id)){
            throw new IllegalArgumentException("Kích cỡ này đã được sử dụng trong sản phẩm nên không thể sửa được");
        }
        size.setName(request.getName());
        size=sizeRepository.save(size);
        return sizeMapper.toSizeResponseDTO(size);
    }

    public void delete(int id){
        Size size=getSizeById(id);
        if(productVariantRepository.existsBySizeId(size.getId())){
            throw new IllegalArgumentException("Kích cỡ này đã được sản phẩm sử dụng không thể xóa được");
        }
        sizeRepository.deleteById(id);
    }
}

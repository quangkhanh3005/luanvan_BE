package com.example.luanvan.repository;

import com.example.luanvan.dto.response.ProductSeller;
import com.example.luanvan.entity.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {
    boolean existsByNameIgnoreCase(String name);
    @Query("select p from Product p join p.subCategory sc join sc.category c where c.id=:categoryId and p.isActive=true ")
    List<Product> findBySubCategory_Category_Id(int categoryId, Pageable pageable);
    boolean existsBySubCategoryId(int subCategoryId);
    @Query("select p from Product p where p.name like %:keyword% and p.isActive=true")
    List<Product> searchProduct(String keyword);
    @Query("select p from Product p where p.name like %:keyword% and p.isActive=true")
    List<Product> searchProductModal(String keyword, Pageable pageable);
    @Query("select p from Product p  join p.subCategory sub join sub.category c " +
            "where c.id=:categoryId " +
            "and (:subCategoryId is null or :subCategoryId=sub.id) " +
            "and (:minPrice is null or p.price>=:minPrice) and (:maxPrice is null or p.price<=:maxPrice) and p.isActive=true ")
    List<Product> findByFilterCategoryId(int categoryId, Integer subCategoryId, Integer minPrice, Integer maxPrice);
    @Query("select p from Product p join p.variants pv join pv.orderDetails od join od.order o where o.orderStatus='COMPLETED' and p.isActive=true group by p order by sum(od.quantity) asc " )
    List<Product> findProductsTopSeller();
    @Query("select p from Product p where (:keyWord is null or p.name like %:keyWord%) ")
    List<Product> findAllByKeyword(String keyWord);
    @Query("select new com.example.luanvan.dto.response.ProductSeller(p,sum(od.quantity)) from OrderDetail od join od.variant v join v.product p join od.order o where o.orderStatus='COMPLETED' group by p order by sum(od.quantity) desc")
    List<ProductSeller> getTopSellers(Pageable pageable);
}

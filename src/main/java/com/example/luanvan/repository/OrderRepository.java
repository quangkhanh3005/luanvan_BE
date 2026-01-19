package com.example.luanvan.repository;

import com.example.luanvan.dto.response.DashBoardOrderStatus;
import com.example.luanvan.dto.response.RevenueMonth;
import com.example.luanvan.dto.response.TopUserDTO;
import com.example.luanvan.entity.Order;
import com.example.luanvan.enums.OrderStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findAllByUserId(int userId);
    List<Order> findAllByUserIdOrderByCreatedAtDesc(int userId);
    @Query("select o from Order o where (:status is null or o.orderStatus=:status) order by o.createdAt desc ")
    List<Order> findAllByStatus(OrderStatus status);

    @Query("select count(o)>0 from Order o join o.orderDetails od join od.variant v join v.product p " +
            "where o.user.id=:userId and o.orderStatus='COMPLETED' and p.id=:productId")
    boolean existsCompletedOrderAndProduct(int userId, int productId);

    @Query("select sum(o.totalPrice-o.shippingPrice) " +
            "from Order o " +
            "where o.orderStatus='COMPLETED' and o.updatedAt>=:dayStart and o.updatedAt<:dayEnd ")
    Integer getRevenue(LocalDateTime dayStart, LocalDateTime dayEnd);

    @Query("select sum(o.totalPrice-o.shippingPrice) from Order o where o.orderStatus='COMPLETED'")
    Integer getTotalRevenue();

    long countByOrderStatus(OrderStatus orderStatus);

    @Query("select new com.example.luanvan.dto.response.RevenueMonth(month(o.updatedAt), sum(o.totalPrice-o.shippingPrice) ) " +
            "from Order o " +
            "where o.orderStatus='COMPLETED' and year(o.updatedAt)=:year group by month(o.updatedAt) order by month(o.updatedAt) asc ")
    List<RevenueMonth> getRevenueMonthByYear(int year);

    @Query("select new com.example.luanvan.dto.response.DashBoardOrderStatus(o.orderStatus,count (o)) " +
            "from Order o group by o.orderStatus ")
    List<DashBoardOrderStatus> getTotalOrderForOrderStatus();

    boolean existsByVoucherId(int voucherId);
    @Query("select new com.example.luanvan.dto.response.TopUserDTO(u.id, u.fullName, u.email, count(o) ) from Order o join o.user u " +
            "where o.orderStatus='COMPLETED' " +
            "group by u.id, u.fullName, u.email order by count (o) desc ")
    List<TopUserDTO> getTopUser(Pageable pageable);
}

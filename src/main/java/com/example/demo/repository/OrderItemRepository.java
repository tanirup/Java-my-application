package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.OrderItem;

/**
 * 注文明細を操作するRepository。
 *
 * <p>
 * {@link JpaRepository}を継承することで、注文明細の登録、
 * 更新、削除、ID検索などの基本的なデータベース操作を利用できる。
 * </p>
 *
 * <p>
 * 注文確定時には{@code saveAll()}を使用して、
 * 一つの注文に含まれる複数の商品明細をまとめて保存する。
 * </p>
 */
public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {

    /**
     * 指定された注文に含まれる商品明細を取得する。
     *
     * <p>
     * 注文明細IDの昇順で取得するため、
     * 保存された順番に近い形で画面へ表示できる。
     * </p>
     *
     * @param orderId 注文の内部ID
     * @return 指定された注文の商品明細一覧
     */
    List<OrderItem> findAllByOrder_IdOrderByIdAsc(
            Long orderId
    );

    /**
     * 指定された注文と商品の組み合わせから注文明細を取得する。
     *
     * <p>
     * 注文内に特定の商品が含まれているか確認する際に使用する。
     * </p>
     *
     * @param orderId   注文の内部ID
     * @param productId 商品ID
     * @return 条件に一致する注文明細
     */
    Optional<OrderItem> findByOrder_IdAndProduct_Id(
            Long orderId,
            Long productId
    );

    /**
     * 指定された注文に商品が含まれているか確認する。
     *
     * @param orderId   注文の内部ID
     * @param productId 商品ID
     * @return 対象商品が注文に含まれている場合はtrue
     */
    boolean existsByOrder_IdAndProduct_Id(
            Long orderId,
            Long productId
    );

    /**
     * 指定された注文に含まれる商品種類数を取得する。
     *
     * @param orderId 注文の内部ID
     * @return 注文に含まれる商品明細の件数
     */
    long countByOrder_Id(Long orderId);
}
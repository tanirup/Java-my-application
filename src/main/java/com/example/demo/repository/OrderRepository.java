package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Order;

/**
 * 注文情報を操作するRepository。
 *
 * <p>
 * {@link JpaRepository}を継承することで、注文の登録、更新、削除、
 * ID検索などの基本的なデータベース操作を利用できる。
 * </p>
 */
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * 注文番号から注文を取得する。
     *
     * @param orderNumber 注文番号
     * @return 該当する注文。存在しない場合は空のOptional
     */
    Optional<Order> findByOrderNumber(String orderNumber);

    /**
     * 注文番号がすでに使用されているか確認する。
     *
     * <p>
     * 注文番号を新しく生成するときの重複確認に使用する。
     * </p>
     *
     * @param orderNumber 注文番号
     * @return 注文番号が存在する場合はtrue
     */
    boolean existsByOrderNumber(String orderNumber);

    /**
     * 指定されたユーザーの注文を、新しい順に取得する。
     *
     * <p>
     * {@code User}のIDを条件にして注文履歴を検索する。
     * プロパティの区切りを明確にするため、
     * メソッド名では{@code User_Id}と記述している。
     * </p>
     *
     * @param userId ユーザーID
     * @return ユーザーの注文一覧
     */
    List<Order> findAllByUser_IdOrderByCreatedAtDesc(Long userId);

    /**
     * 注文番号とユーザーIDの両方を条件に注文を取得する。
     *
     * <p>
     * 他のユーザーの注文詳細を閲覧できないようにする際に使用する。
     * </p>
     *
     * @param orderNumber 注文番号
     * @param userId      ユーザーID
     * @return 条件に一致する注文
     */
    Optional<Order> findByOrderNumberAndUser_Id(
            String orderNumber,
            Long userId
    );
}
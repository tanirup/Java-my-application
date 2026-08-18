package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Product;
import com.example.demo.entity.Product.Category;

/**
 * 商品データへのアクセスを担当するRepository。
 *
 * <p>
 * Spring Data JPAにより、基本的な登録・検索・更新・削除処理が
 * 自動的に提供される。
 * </p>
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 商品コードから商品を取得する。
     *
     * @param productCode 商品コード
     * @return 該当商品。存在しない場合は空
     */
    Optional<Product> findByProductCode(String productCode);

    /**
     * 商品コードがすでに登録されているか確認する。
     *
     * @param productCode 商品コード
     * @return 登録済みならtrue
     */
    boolean existsByProductCode(String productCode);

    /**
     * 販売中の商品を登録日時の新しい順で取得する。
     *
     * @return 販売中の商品一覧
     */
    List<Product> findAllByActiveTrueOrderByCreatedAtDesc();

    /**
     * 指定カテゴリーに属する販売中の商品を、
     * 登録日時の新しい順で取得する。
     *
     * @param category 商品カテゴリー
     * @return 条件に一致する商品一覧
     */
    List<Product> findAllByActiveTrueAndCategoryOrderByCreatedAtDesc(
            Category category
    );

    /**
     * 商品IDから販売中の商品を取得する。
     *
     * <p>
     * 非公開の商品や存在しない商品は空として扱う。
     * </p>
     *
     * @param id 商品ID
     * @return 販売中の商品。存在しない場合は空
     */
    Optional<Product> findByIdAndActiveTrue(Long id);
}
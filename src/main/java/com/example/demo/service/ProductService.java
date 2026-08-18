package com.example.demo.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Product;
import com.example.demo.entity.Product.Category;
import com.example.demo.repository.ProductRepository;

/**
 * 商品に関する業務処理を担当するサービス。
 *
 * <p>
 * ControllerからRepositoryを直接操作せず、
 * 商品の取得ルールをこのクラスに集約する。
 * </p>
 */
@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * コンストラクタインジェクションでRepositoryを受け取る。
     *
     * @param productRepository 商品Repository
     */
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * 販売中の商品を登録日時の新しい順で取得する。
     *
     * @return 販売中の商品一覧
     */
    public List<Product> findAllActiveProducts() {
        return productRepository
                .findAllByActiveTrueOrderByCreatedAtDesc();
    }

    /**
     * 指定されたカテゴリーの販売中商品を取得する。
     *
     * @param category 商品カテゴリー
     * @return カテゴリーに該当する販売中の商品一覧
     * @throws NullPointerException categoryがnullの場合
     */
    public List<Product> findActiveProductsByCategory(
            Category category
    ) {
        Objects.requireNonNull(
                category,
                "category must not be null"
        );

        return productRepository
                .findAllByActiveTrueAndCategoryOrderByCreatedAtDesc(
                        category
                );
    }

    /**
     * 商品IDから販売中の商品を取得する。
     *
     * <p>
     * IDが不正な場合や、商品が存在しない場合、
     * 非公開の場合は空のOptionalを返す。
     * </p>
     *
     * @param productId 商品ID
     * @return 販売中の商品
     */
    public Optional<Product> findActiveProductById(
            Long productId
    ) {
        if (productId == null || productId <= 0) {
            return Optional.empty();
        }

        return productRepository.findByIdAndActiveTrue(productId);
    }

    /**
     * 商品コードから商品を取得する。
     *
     * @param productCode 商品コード
     * @return 該当する商品
     */
    public Optional<Product> findByProductCode(
            String productCode
    ) {
        if (productCode == null || productCode.isBlank()) {
            return Optional.empty();
        }

        return productRepository.findByProductCode(
                productCode.trim()
        );
    }

    /**
     * 商品コードが登録済みか確認する。
     *
     * @param productCode 商品コード
     * @return 登録済みの場合はtrue
     */
    public boolean existsByProductCode(
            String productCode
    ) {
        if (productCode == null || productCode.isBlank()) {
            return false;
        }

        return productRepository.existsByProductCode(
                productCode.trim()
        );
    }
}
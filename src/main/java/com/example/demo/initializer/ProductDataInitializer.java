package com.example.demo.initializer;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Product;
import com.example.demo.entity.Product.Category;
import com.example.demo.repository.ProductRepository;

/**
 * 開発用の初期商品データを登録するクラス。
 *
 * <p>
 * Spring Boot起動時にproductsテーブルを確認し、
 * 商品が一件も登録されていない場合だけサンプル商品を登録する。
 * </p>
 */
@Component
public class ProductDataInitializer implements ApplicationRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(ProductDataInitializer.class);

    private final ProductRepository productRepository;

    public ProductDataInitializer(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Spring Boot起動後に実行される初期化処理。
     *
     * @param arguments 起動時の引数
     */
    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {

        if (productRepository.count() > 0) {
            logger.info(
                    "商品データが既に存在するため、初期登録をスキップしました。"
            );
            return;
        }

        List<Product> sampleProducts = createSampleProducts();

        productRepository.saveAll(sampleProducts);

        logger.info(
                "{}件のサンプル商品を登録しました。",
                sampleProducts.size()
        );
    }

    /**
     * WebShopで使用する開発用の架空商品を作成する。
     *
     * @return 初期登録する商品一覧
     */
    private List<Product> createSampleProducts() {

        return List.of(
                new Product(
                        "DIGITAL-001",
                        "スマートデバイス",
                        "日常をより便利にする高性能デジタルデバイスです。",
                        new BigDecimal("29800"),
                        Category.DIGITAL,
                        20,
                        null
                ),

                new Product(
                        "DIGITAL-002",
                        "ワイヤレスヘッドフォン",
                        "長時間でも快適に使用できる軽量ヘッドフォンです。",
                        new BigDecimal("18500"),
                        Category.DIGITAL,
                        35,
                        null
                ),

                new Product(
                        "DIGITAL-003",
                        "コンパクトモニター",
                        "作業環境を広げられる持ち運び可能なモニターです。",
                        new BigDecimal("24800"),
                        Category.DIGITAL,
                        15,
                        null
                ),

                new Product(
                        "FASHION-001",
                        "ミニマルバッグ",
                        "機能性とシンプルなデザインを両立したバッグです。",
                        new BigDecimal("12800"),
                        Category.FASHION,
                        25,
                        null
                ),

                new Product(
                        "LIFESTYLE-001",
                        "デスクライト",
                        "明るさを細かく調整できる省スペース設計のライトです。",
                        new BigDecimal("8900"),
                        Category.LIFESTYLE,
                        30,
                        null
                ),

                new Product(
                        "LIFESTYLE-002",
                        "スマートボトル",
                        "持ち運びやすく日常使いに適したスタイリッシュなボトルです。",
                        new BigDecimal("4500"),
                        Category.LIFESTYLE,
                        50,
                        null
                )
        );
    }
}
package com.example.demo.controller;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.entity.Product;
import com.example.demo.entity.Product.Category;
import com.example.demo.service.CartService;
import com.example.demo.service.ProductService;

/**
 * 商品一覧画面および商品詳細画面へのリクエストを処理するController。
 *
 * <p>
 * 商品データの取得処理は{@link ProductService}へ委譲し、
 * カート情報の取得処理は{@link CartService}へ委譲する。
 * このクラスではリクエストの受付と画面へのデータ受け渡しを担当する。
 * </p>
 */
@Controller
@RequestMapping("/webshop/products")
public class ProductController {

    private static final String PRODUCT_LIST_VIEW =
            "products";

    private static final String PRODUCT_DETAIL_VIEW =
            "product-detail";

    private final ProductService productService;
    private final CartService cartService;

    /**
     * 必要なServiceをコンストラクタインジェクションする。
     *
     * @param productService 商品に関する業務処理
     * @param cartService    セッションごとのカート管理
     */
    public ProductController(
            ProductService productService,
            CartService cartService
    ) {
        this.productService = productService;
        this.cartService = cartService;
    }

    /**
     * 販売中の商品一覧を表示する。
     *
     * <p>
     * URLのcategoryパラメータが指定されている場合は、
     * 該当カテゴリーの商品だけを表示する。
     * </p>
     *
     * <p>アクセス例：</p>
     *
     * <pre>
     * /webshop/products
     * /webshop/products?category=DIGITAL
     * </pre>
     *
     * @param categoryValue URLから受け取るカテゴリー名
     * @param model         画面へ渡すデータ
     * @return 商品一覧テンプレート名
     */
    @GetMapping
    public String showProductList(
            @RequestParam(
                name = "category",
                required = false
            )
            String categoryValue,
            Model model
    ) {
        Optional<Category> selectedCategory =
                parseCategory(categoryValue);

        List<Product> products = selectedCategory
                .map(productService::findActiveProductsByCategory)
                .orElseGet(productService::findAllActiveProducts);

        addProductListAttributes(
                model,
                products,
                selectedCategory
        );

        /*
         * ヘッダーへ現在のカート商品数を表示するため、
         * セッションカートの数量をModelへ渡す。
         */
        addCartAttributes(model);

        return PRODUCT_LIST_VIEW;
    }

    /**
     * 指定された商品の詳細画面を表示する。
     *
     * <p>アクセス例：</p>
     *
     * <pre>
     * /webshop/products/1
     * </pre>
     *
     * <p>
     * 商品が存在しない場合、または非公開の場合は
     * HTTP 404を返す。
     * </p>
     *
     * @param productId 商品ID
     * @param model     画面へ渡すデータ
     * @return 商品詳細テンプレート名
     */
    @GetMapping("/{productId}")
    public String showProductDetail(
            @PathVariable("productId")
            Long productId,
            Model model
    ) {
        Product product = productService
                .findActiveProductById(productId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "指定された商品は存在しません。"
                        )
                );

        model.addAttribute(
                "product",
                product
        );

        model.addAttribute(
                "available",
                product.isAvailable()
        );

        /*
         * 商品詳細画面でもカート数量を利用できるようにする。
         */
        addCartAttributes(model);

        return PRODUCT_DETAIL_VIEW;
    }

    /**
     * 商品一覧画面で使用するデータをModelへ追加する。
     *
     * @param model            画面へ渡すModel
     * @param products         表示対象の商品一覧
     * @param selectedCategory 選択中のカテゴリー
     */
    private void addProductListAttributes(
            Model model,
            List<Product> products,
            Optional<Category> selectedCategory
    ) {
        model.addAttribute(
                "products",
                products
        );

        model.addAttribute(
                "categories",
                Category.values()
        );

        model.addAttribute(
                "selectedCategory",
                selectedCategory.orElse(null)
        );

        model.addAttribute(
                "productCount",
                products.size()
        );
    }

    /**
     * カート情報を画面へ渡す。
     *
     * <p>
     * ヘッダーのカートアイコン横に、
     * 現在カートへ入っている商品の合計数量を表示する。
     * </p>
     *
     * @param model 画面へ渡すModel
     */
    private void addCartAttributes(Model model) {
        model.addAttribute(
                "totalQuantity",
                cartService.getTotalQuantity()
        );
    }

    /**
     * URLから受け取った文字列を商品カテゴリーへ変換する。
     *
     * <p>
     * カテゴリーが未指定、空文字、または不正な値の場合は、
     * 空のOptionalを返して全商品表示として扱う。
     * </p>
     *
     * @param categoryValue URLから受け取ったカテゴリー名
     * @return 変換に成功したカテゴリー
     */
    private Optional<Category> parseCategory(
            String categoryValue
    ) {
        if (categoryValue == null
                || categoryValue.isBlank()) {

            return Optional.empty();
        }

        String normalizedCategory =
                categoryValue
                        .trim()
                        .toUpperCase(Locale.ROOT);

        try {
            return Optional.of(
                    Category.valueOf(
                            normalizedCategory
                    )
            );

        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }
}
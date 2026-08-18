package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.CartService;

/**
 * ショッピングカートに関するリクエストを処理するController。
 *
 * <p>
 * カート内容の管理や在庫確認などの処理は
 * {@link CartService}へ委譲し、このクラスでは
 * リクエストの受付と画面遷移を担当する。
 * </p>
 */
@Controller
@RequestMapping("/webshop/cart")
public class CartController {

    private static final String CART_VIEW = "cart";

    private static final String REDIRECT_CART =
            "redirect:/webshop/cart";

    private static final String REDIRECT_PRODUCT_LIST =
            "redirect:/webshop/products";

    private final CartService cartService;

    /**
     * カートサービスをコンストラクタインジェクションする。
     *
     * @param cartService セッションごとのカートを管理するサービス
     */
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * カート画面を表示する。
     *
     * @param model 画面へ渡すデータ
     * @return カート画面のテンプレート名
     */
    @GetMapping
    public String showCart(Model model) {
        addCartAttributes(model);

        return CART_VIEW;
    }

    /**
     * 商品をカートへ追加する。
     *
     * <p>
     * 同じ商品がすでにカートに存在する場合は、
     * 既存の数量へ追加数量が加算される。
     * </p>
     *
     * @param productId         商品ID
     * @param quantity          追加する数量
     * @param redirectAttributes リダイレクト後に渡すメッセージ
     * @return カート画面または商品詳細画面へのリダイレクト
     */
    @PostMapping("/items")
    public String addItem(
            @RequestParam("productId") Long productId,
            @RequestParam("quantity") int quantity,
            RedirectAttributes redirectAttributes
    ) {
        try {
            cartService.addProduct(productId, quantity);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "商品をカートに追加しました。"
            );

            return REDIRECT_CART;

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            return buildProductDetailRedirect(productId);
        }
    }

    /**
     * カート内商品の数量を変更する。
     *
     * @param productId         商品ID
     * @param quantity          変更後の数量
     * @param redirectAttributes リダイレクト後に渡すメッセージ
     * @return カート画面へのリダイレクト
     */
    @PostMapping("/items/{productId}/quantity")
    public String updateItemQuantity(
            @PathVariable("productId") Long productId,
            @RequestParam("quantity") int quantity,
            RedirectAttributes redirectAttributes
    ) {
        try {
            cartService.updateQuantity(productId, quantity);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "商品の数量を変更しました。"
            );

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return REDIRECT_CART;
    }

    /**
     * 指定された商品をカートから削除する。
     *
     * @param productId         商品ID
     * @param redirectAttributes リダイレクト後に渡すメッセージ
     * @return カート画面へのリダイレクト
     */
    @PostMapping("/items/{productId}/remove")
    public String removeItem(
            @PathVariable("productId") Long productId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            boolean removed = cartService.removeProduct(productId);

            if (removed) {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "商品をカートから削除しました。"
                );
            } else {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "指定された商品はカートに存在しません。"
                );
            }

        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return REDIRECT_CART;
    }

    /**
     * カート内の商品をすべて削除する。
     *
     * @param redirectAttributes リダイレクト後に渡すメッセージ
     * @return カート画面へのリダイレクト
     */
    @PostMapping("/clear")
    public String clearCart(
            RedirectAttributes redirectAttributes
    ) {
        if (cartService.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "カートには商品が入っていません。"
            );

            return REDIRECT_CART;
        }

        cartService.clear();

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "カート内の商品をすべて削除しました。"
        );

        return REDIRECT_CART;
    }

    /**
     * カート画面で使用するデータをModelへ追加する。
     *
     * @param model 画面へ渡すModel
     */
    private void addCartAttributes(Model model) {
        model.addAttribute(
                "cartItems",
                cartService.getItems()
        );

        model.addAttribute(
                "distinctItemCount",
                cartService.getDistinctItemCount()
        );

        model.addAttribute(
                "totalQuantity",
                cartService.getTotalQuantity()
        );

        model.addAttribute(
                "totalAmount",
                cartService.getTotalAmount()
        );

        model.addAttribute(
                "cartEmpty",
                cartService.isEmpty()
        );
    }

    /**
     * 商品詳細画面へのリダイレクトURLを生成する。
     *
     * <p>
     * 商品IDが不正な場合は、安全のため商品一覧画面へ戻す。
     * </p>
     *
     * @param productId 商品ID
     * @return リダイレクト先
     */
    private String buildProductDetailRedirect(Long productId) {
        if (productId == null || productId <= 0) {
            return REDIRECT_PRODUCT_LIST;
        }

        return "redirect:/webshop/products/" + productId;
    }
}
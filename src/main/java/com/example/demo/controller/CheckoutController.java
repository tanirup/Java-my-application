package com.example.demo.controller;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.format.DateTimeFormatter;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.CheckoutForm;
import com.example.demo.entity.Order;
import com.example.demo.entity.PaymentMethod;
import com.example.demo.service.CartService;
import com.example.demo.service.OrderService;

/**
 * 注文手続き画面および注文完了画面へのリクエストを処理するController。
 *
 * <p>
 * 入力値の検証、画面遷移、画面へ渡すデータの準備を担当する。
 * 注文保存、在庫更新などの業務処理は
 * {@link OrderService}へ委譲する。
 * </p>
 */
@Controller
@RequestMapping("/webshop/checkout")
public class CheckoutController {

    private static final String CHECKOUT_VIEW =
            "checkout";

    private static final String ORDER_COMPLETE_VIEW =
            "order-complete";

    private static final String REDIRECT_CART =
            "redirect:/webshop/cart";

    private static final String REDIRECT_PRODUCT_LIST =
            "redirect:/webshop/products";

    private static final String REDIRECT_ORDER_COMPLETE =
            "redirect:/webshop/checkout/complete";

    /**
     * 現段階では送料を無料とする。
     *
     * <p>
     * OrderServiceの現在の送料設定と同じ値を、
     * 注文画面の表示用として使用する。
     * </p>
     */
    private static final BigDecimal SHIPPING_FEE =
            BigDecimal.ZERO;

    /**
     * 注文完了画面で使用する日時形式。
     */
    private static final DateTimeFormatter
            ORDERED_AT_FORMATTER =
                    DateTimeFormatter.ofPattern(
                            "yyyy年M月d日 HH:mm"
                    );

    private final CartService cartService;
    private final OrderService orderService;

    /**
     * 必要なServiceをコンストラクタインジェクションする。
     *
     * @param cartService  セッションごとのカートを管理するService
     * @param orderService 注文確定処理を担当するService
     */
    public CheckoutController(
            CartService cartService,
            OrderService orderService
    ) {
        this.cartService = cartService;
        this.orderService = orderService;
    }

    /**
     * 注文情報入力画面を表示する。
     *
     * <p>
     * カートが空の場合は注文手続きを開始できないため、
     * カート画面へ戻す。
     * </p>
     *
     * @param model              画面へ渡すデータ
     * @param redirectAttributes リダイレクト後に渡すメッセージ
     * @return 注文入力画面またはカート画面へのリダイレクト
     */
    @GetMapping
    public String showCheckoutForm(
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (cartService.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "カートに商品を追加してから注文手続きへ進んでください。"
            );

            return REDIRECT_CART;
        }

        /*
         * 入力エラー後の再表示などでフォームがすでに存在する場合は、
         * 新しいフォームで上書きしない。
         */
        if (!model.containsAttribute("checkoutForm")) {
            model.addAttribute(
                    "checkoutForm",
                    new CheckoutForm()
            );
        }

        addCheckoutAttributes(model);

        return CHECKOUT_VIEW;
    }

    /**
     * 注文フォームを検証し、注文を確定する。
     *
     * <p>
     * Bean Validationによる入力検証に成功した後、
     * OrderServiceへ注文確定処理を依頼する。
     * </p>
     *
     * @param checkoutForm       注文画面から送信された入力内容
     * @param bindingResult      入力検証結果
     * @param principal          ログイン中のユーザー情報
     * @param model              画面へ渡すデータ
     * @param redirectAttributes リダイレクト後に渡すデータ
     * @return 注文完了画面または入力画面
     */
    @PostMapping
    public String placeOrder(
            @Valid
            @ModelAttribute("checkoutForm")
            CheckoutForm checkoutForm,
            BindingResult bindingResult,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        /*
         * 別画面でカートが空にされた場合も考慮し、
         * 注文確定直前にもう一度確認する。
         */
        if (cartService.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "カートに商品が入っていないため、注文できません。"
            );

            return REDIRECT_CART;
        }

        if (bindingResult.hasErrors()) {
            addCheckoutAttributes(model);

            return CHECKOUT_VIEW;
        }

        String authenticatedUserId =
                getAuthenticatedUserId(principal);

        try {
            Order order = orderService.placeOrder(
                    authenticatedUserId,
                    checkoutForm
            );

            addOrderCompleteAttributes(
                    redirectAttributes,
                    order
            );

            return REDIRECT_ORDER_COMPLETE;

        } catch (IllegalArgumentException exception) {
            /*
             * 在庫不足や販売停止など、
             * 利用者が修正または確認できるエラーを画面へ表示する。
             */
            model.addAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            addCheckoutAttributes(model);

            return CHECKOUT_VIEW;
        }
    }

    /**
     * 注文完了画面を表示する。
     *
     * <p>
     * 注文完了画面へ直接アクセスした場合や、
     * 完了画面を再読み込みしてFlash属性が失われた場合は、
     * 商品一覧画面へ移動する。
     * </p>
     *
     * @param model 画面へ渡されたFlash属性
     * @return 注文完了画面または商品一覧画面へのリダイレクト
     */
    @GetMapping("/complete")
    public String showOrderComplete(Model model) {
        if (!model.containsAttribute("orderNumber")) {
            return REDIRECT_PRODUCT_LIST;
        }

        return ORDER_COMPLETE_VIEW;
    }

    /**
     * 注文入力画面で使用するデータをModelへ追加する。
     *
     * @param model 画面へ渡すModel
     */
    private void addCheckoutAttributes(Model model) {
        BigDecimal subtotal =
                cartService.getTotalAmount();

        BigDecimal totalAmount =
                subtotal.add(SHIPPING_FEE);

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
                "subtotal",
                subtotal
        );

        model.addAttribute(
                "shippingFee",
                SHIPPING_FEE
        );

        model.addAttribute(
                "totalAmount",
                totalAmount
        );

        model.addAttribute(
                "paymentMethods",
                PaymentMethod.values()
        );
    }

    /**
     * 注文完了画面へ渡す情報をFlash属性へ追加する。
     *
     * <p>
     * Entity全体をセッションへ保存せず、
     * 完了画面に必要な値だけを渡す。
     * </p>
     *
     * @param redirectAttributes リダイレクト後に渡すデータ
     * @param order              確定した注文
     */
    private void addOrderCompleteAttributes(
            RedirectAttributes redirectAttributes,
            Order order
    ) {
        redirectAttributes.addFlashAttribute(
                "orderNumber",
                order.getOrderNumber()
        );

        redirectAttributes.addFlashAttribute(
                "recipientName",
                order.getRecipientName()
        );

        redirectAttributes.addFlashAttribute(
                "paymentMethodName",
                order.getPaymentMethod().getDisplayName()
        );

        redirectAttributes.addFlashAttribute(
                "totalAmount",
                order.getTotalAmount()
        );

        redirectAttributes.addFlashAttribute(
                "orderedAt",
                order.getCreatedAt().format(
                        ORDERED_AT_FORMATTER
                )
        );
    }

    /**
     * Spring Securityが管理するログインユーザーIDを取得する。
     *
     * @param principal ログインユーザー情報
     * @return ログイン中のユーザーID
     */
    private String getAuthenticatedUserId(
            Principal principal
    ) {
        if (principal == null
                || principal.getName() == null
                || principal.getName().isBlank()) {

            throw new IllegalStateException(
                    "ログインユーザーを確認できません。"
            );
        }

        return principal.getName().trim();
    }
}
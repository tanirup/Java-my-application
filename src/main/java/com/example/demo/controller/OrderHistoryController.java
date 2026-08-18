package com.example.demo.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.entity.Order;
import com.example.demo.entity.User;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.CartService;

/**
 * 購入履歴画面へのリクエストを処理するController。
 *
 * <p>
 * 現在ログインしているユーザーを特定し、
 * そのユーザー自身の注文履歴のみを取得して画面へ渡す。
 * </p>
 *
 * <p>
 * 他のユーザーの注文履歴が表示されないよう、
 * ログインユーザーのIDを条件として検索する。
 * </p>
 */
@Controller
@RequestMapping("/webshop/orders")
public class OrderHistoryController {

    /**
     * 購入履歴画面のThymeleafテンプレート名。
     */
    private static final String ORDER_HISTORY_VIEW =
            "orders";

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CartService cartService;

    /**
     * 必要なRepositoryとServiceを
     * コンストラクタインジェクションする。
     *
     * @param orderRepository 注文Repository
     * @param userRepository  ユーザーRepository
     * @param cartService     セッションカートService
     */
    public OrderHistoryController(
            OrderRepository orderRepository,
            UserRepository userRepository,
            CartService cartService
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.cartService = cartService;
    }

    /**
     * ログイン中のユーザーの購入履歴を表示する。
     *
     * <p>
     * 注文履歴は作成日時の新しい順で取得する。
     * </p>
     *
     * <p>アクセスURL：</p>
     *
     * <pre>
     * /webshop/orders
     * </pre>
     *
     * @param principal Spring Securityが管理する
     *                  ログインユーザー情報
     * @param model     画面へ渡すデータ
     * @return 購入履歴テンプレート名
     */
    @GetMapping
    public String showOrderHistory(
            Principal principal,
            Model model
    ) {
        String authenticatedUserId =
                getAuthenticatedUserId(principal);

        User user =
                findAuthenticatedUser(
                        authenticatedUserId
                );

        /*
         * userの内部IDを使用して、
         * このユーザー自身の注文だけを取得する。
         */
        List<Order> orders =
                orderRepository
                        .findAllByUser_IdOrderByCreatedAtDesc(
                                user.getId()
                        );

        addOrderHistoryAttributes(
                model,
                orders
        );

        return ORDER_HISTORY_VIEW;
    }

    /**
     * 購入履歴画面で使用するデータをModelへ追加する。
     *
     * @param model  画面へ渡すModel
     * @param orders ログインユーザーの注文一覧
     */
    private void addOrderHistoryAttributes(
            Model model,
            List<Order> orders
    ) {
        model.addAttribute(
                "orders",
                orders
        );

        model.addAttribute(
                "orderCount",
                orders.size()
        );

        /*
         * 商品一覧画面と同じように、
         * ヘッダーへ現在のカート数量を表示する。
         */
        model.addAttribute(
                "totalQuantity",
                cartService.getTotalQuantity()
        );
    }

    /**
     * Spring SecurityからログインユーザーIDを取得する。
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

    /**
     * ログインユーザーのUser Entityを取得する。
     *
     * @param userId ログイン中のユーザーID
     * @return User Entity
     */
    private User findAuthenticatedUser(
            String userId
    ) {
        return userRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "ログインユーザーの情報が"
                                + "データベースに存在しません。"
                        )
                );
    }
}
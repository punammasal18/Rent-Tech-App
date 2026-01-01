package com.eccomerce.controller;

import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import com.eccomerce.Model.Productdetail;
import com.eccomerce.view.*;

public class Navigator {
    private static final Map<String, Node> screens = new HashMap<>();
    private static BorderPane rootLayout;
    private static final Stack<String> screenHistory = new Stack<>();
    private static final Map<String, Node> screenCache = new HashMap<>();

    public static void setRootLayout(BorderPane layout) {
        Navigator.rootLayout = layout;
    }

    public static void navigateTo(String screen) {
        Node screenView = getScreenByName(screen);

        if (screenView != null) {
            if (rootLayout.getCenter() != null && !screenHistory.isEmpty()) {
                String current = screenHistory.peek();
                if (!current.equalsIgnoreCase(screen)) {
                    screenHistory.push(screen);
                }
            } else {
                screenHistory.push(screen);
            }
            rootLayout.setCenter(screenView);
        }
    }

    public static void navigateBack() {
        if (screenHistory.size() <= 1) {
            System.out.println("🔙 No previous screen to go back to.");
            return;
        }

        screenHistory.pop();
        String previousScreen = screenHistory.peek();
        Node screenView = getScreenByName(previousScreen);
        rootLayout.setCenter(screenView);
    }

    private static Node getScreenByName(String screen) {
        screen = screen.toLowerCase();

        // ✅ Return cached screen if already created
        if (screenCache.containsKey(screen)) {
            return screenCache.get(screen);
        }

        Node view = null;

        switch (screen) {
            case "splash": view = new splashpage().getView(); break;
            case "login": view = new Loginpage().getView(); break;
            case "signup": view = new SignupPage().getView(); break;
            case "home": view = new Homepage().getView(); break;
            case "adminhome": view = new AdminHomePage().getView(); break;
            case "forgot":view=new ForgotPasswordPage().getView();break;
            case "buynow": view = new Buynowpage().getView(); break;
            case "changepassword": view = new ChangePasswordPage().getView(); break;
            case "myorder": view = new Myorderpage().getView(); break;
            case "profile": view = new Profilepage().getView(); break;
            case "shopprofile": view = new ShopProfilePage().getView(); break;
            case "userprivacy": view = new UserPrivacyScreen().getView(); break;
            case "addtocart": view = new Addtocartpage().getView(); break;
            case "afterconfirm": view = new ConfirmRentPage().getView(); break;
            case "userterms": view = new UserTermscondition().getView(); break;
            case "adminterms": view = new AdminTerms().getView(); break;
            case "pay": view = new Paymentpage().getView(); break;
            case "aboutadmin": view = new Aboutpageadmin().getView(); break;
            case "adminprivacy": view = new VendorPrivacyScreen().getView(); break;
            case "orderaccept": view = new AdminOrder().getView(); break;
            case "addproduct": view = new VandorAddProduct().getView(); break;
            case"rentconfirm":view=new RentScreen(screen, screen, screen).getView();break;
            case "stockgraph":view = new StockGraphView().getView(); break;
            case"chat":view =new chatui().getview();break;
            case "vendororder":view =new VendorMyOrders().getView(screen);break;


            default:
                System.out.println("❌ Screen not found: " + screen);
                return null;
        }

        screenCache.put(screen, view);
        return view;
    }

    public static void register(String name, Node view) {
        screens.put(name, view);
    }

    public static StackPane getCurrentRoot() {
        Node centerNode = rootLayout.getCenter();
        if (centerNode instanceof StackPane) {
            return (StackPane) centerNode;
        } else {
            System.out.println("❌ Current center is not a StackPane.");
            return null;
        }
    }

    // ✅ Optional: Preload screens at startup
    public static void preloadScreens(String... screens) {
        for (String screen : screens) {
            getScreenByName(screen);
        }
    }

    // ✅ Optional: Clear a cached screen
    public static void clearCache(String screen) {
        screenCache.remove(screen.toLowerCase());
    }

    // ✅ Correct custom navigations with parameters
    public static void navigateToDetailWithCategory(String category, String brand) {
        Detailpage detailPage = new Detailpage(category, brand);
        rootLayout.setCenter(detailPage.getView());
    }

    public static void navigateToDetail2WithBrandAndCategory(String category, String brand) {
        clearCache("detail2"); // 🧼 Optional: to refetch fresh data
        Detailpage2 detailPage2 = new Detailpage2(category, brand);
        rootLayout.setCenter(detailPage2.getView());
    }

    public static void navigateToDetail3(String category, String brand, String model) {
        Detailpage3 detailPage3 = new Detailpage3(category, brand, model);
        rootLayout.setCenter(detailPage3.getView());
    }

    public static void navigateToRentConfirm(String category, String model) {
        RentScreen rentScreen = new RentScreen(category, model, model);
        rootLayout.setCenter(rentScreen.getView());
    }
    public static void navigateToDetailWithCategoryAndBrand1(String category, String brand) {
    Detailpage detailPage = new Detailpage(category, brand);
    rootLayout.setCenter(detailPage.getView());
}
public static void navigateToDetailWithCategoryAndBrand(String category, String brand) {
    Detailpage2 detailPage2 = new Detailpage2(category, brand);
    rootLayout.setCenter(detailPage2.getView());
}
public static void navigateToDetail(String category, String brand) {
    Detailpage detailPage = new Detailpage(category, brand);
    rootLayout.setCenter(detailPage.getView());
}



public static void navigateToRentScreen(Productdetail product) {
    setScreen(new RentScreen(product).getView());
}
public static void setScreen(Node node) {
    if (rootLayout != null) {
        rootLayout.setCenter(node);
    } else {
        System.err.println("Root layout is not set!");
    }
}



}






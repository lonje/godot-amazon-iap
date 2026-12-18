package org.godotplugins.amazoniap;

import android.app.Activity;

import androidx.annotation.NonNull;

import com.amazon.device.iap.PurchasingListener;
import com.amazon.device.iap.PurchasingService;
import com.amazon.device.iap.model.FulfillmentResult;
import com.amazon.device.iap.model.ProductDataResponse;
import com.amazon.device.iap.model.PurchaseResponse;
import com.amazon.device.iap.model.PurchaseUpdatesResponse;
import com.amazon.device.iap.model.UserDataResponse;

import org.godotengine.godot.Dictionary;
import org.godotengine.godot.Godot;
import org.godotengine.godot.plugin.GodotPlugin;
import org.godotengine.godot.plugin.SignalInfo;
import org.godotengine.godot.plugin.UsedByGodot;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Amazon Appstore in-app purchases for Godot 4: the singleton AmazonIap. It only carries requests and answers;
 * what a purchase opens is the game's. Every answer is one Dictionary whose "status" is the SDK's own name
 * ("SUCCESSFUL", "FAILED", "NOT_SUPPORTED", ...), described in {@link Answers}.
 */
public class AmazonIapPlugin extends GodotPlugin {

    private static final SignalInfo PRODUCTS = new SignalInfo("products_response", Dictionary.class);
    private static final SignalInfo PURCHASE = new SignalInfo("purchase_response", Dictionary.class);
    private static final SignalInfo PURCHASES = new SignalInfo("purchases_response", Dictionary.class);

    private boolean started;

    public AmazonIapPlugin(Godot godot) {
        super(godot);
    }

    @NonNull
    @Override
    public String getPluginName() {
        return "AmazonIap";
    }

    @NonNull
    @Override
    public Set<SignalInfo> getPluginSignals() {
        return new HashSet<>(Arrays.asList(PRODUCTS, PURCHASE, PURCHASES));
    }

    /** Registers with the Appstore. Call once, after connecting the signals and before any other method. */
    @UsedByGodot
    public void start() {
        run(() -> {
            if (started) {
                return;
            }
            started = true;
            Activity activity = getActivity();
            PurchasingService.registerListener(activity.getApplicationContext(), new Listener());
            // A child's request in Amazon Kids answers PENDING until a parent approves it.
            PurchasingService.enablePendingPurchases();
        });
    }

    /** Asks for the price and title of the products; answers products_response. */
    @UsedByGodot
    public void query_products(String[] skus) {
        run(() -> PurchasingService.getProductData(new HashSet<>(Arrays.asList(skus))));
    }

    /** Opens Amazon's purchase dialog; answers purchase_response. */
    @UsedByGodot
    public void purchase(String sku) {
        run(() -> PurchasingService.purchase(sku));
    }

    /**
     * Asks for the customer's purchases; answers purchases_response, once per page. With all, every purchase
     * (a restore); without, only what changed since the last question.
     */
    @UsedByGodot
    public void query_purchases(boolean all) {
        run(() -> PurchasingService.getPurchaseUpdates(all));
    }

    /** Tells Amazon the purchase was delivered. Without it Amazon may cancel and refund the purchase. */
    @UsedByGodot
    public void fulfill(String receiptId) {
        run(() -> PurchasingService.notifyFulfillment(receiptId, FulfillmentResult.FULFILLED));
    }

    /** The SDK wants its calls on the UI thread; Godot calls from its own. */
    private void run(Runnable call) {
        Activity activity = getActivity();
        if (activity != null) {
            activity.runOnUiThread(call);
        }
    }

    private final class Listener implements PurchasingListener {
        @Override
        public void onUserDataResponse(UserDataResponse response) {
            // Never asked for: the game needs no Amazon user id.
        }

        @Override
        public void onProductDataResponse(ProductDataResponse response) {
            emitSignal(PRODUCTS.getName(), Answers.products(response));
        }

        @Override
        public void onPurchaseResponse(PurchaseResponse response) {
            emitSignal(PURCHASE.getName(), Answers.purchase(response));
        }

        @Override
        public void onPurchaseUpdatesResponse(PurchaseUpdatesResponse response) {
            emitSignal(PURCHASES.getName(), Answers.purchases(response));
            if (response.getRequestStatus() == PurchaseUpdatesResponse.RequestStatus.SUCCESSFUL && response.hasMore()) {
                PurchasingService.getPurchaseUpdates(false);
            }
        }
    }
}

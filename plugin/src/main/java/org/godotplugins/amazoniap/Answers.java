package org.godotplugins.amazoniap;

import com.amazon.device.iap.model.Product;
import com.amazon.device.iap.model.ProductDataResponse;
import com.amazon.device.iap.model.PurchaseResponse;
import com.amazon.device.iap.model.PurchaseUpdatesResponse;
import com.amazon.device.iap.model.Receipt;

import org.godotengine.godot.Dictionary;

import java.util.List;

/**
 * The SDK's answers as Godot dictionaries.
 *
 * <ul>
 *   <li>products: status, products (array of {sku, price, title, description, type}), unavailable (skus)</li>
 *   <li>purchase: status, receipt ({} without one)</li>
 *   <li>purchases: status, has_more, receipts (array)</li>
 *   <li>a receipt: receipt_id, sku, type, canceled</li>
 * </ul>
 *
 * The customer's Amazon user id and marketplace are never passed on.
 */
final class Answers {

    private Answers() {
    }

    static Dictionary products(ProductDataResponse response) {
        Dictionary answer = new Dictionary();
        answer.put("status", response.getRequestStatus().name());
        Object[] products = new Object[0];
        String[] unavailable = new String[0];
        if (response.getProductData() != null) {
            products = response.getProductData().values().stream().map(Answers::product).toArray();
        }
        if (response.getUnavailableSkus() != null) {
            unavailable = response.getUnavailableSkus().toArray(new String[0]);
        }
        answer.put("products", products);
        answer.put("unavailable", unavailable);
        return answer;
    }

    static Dictionary purchase(PurchaseResponse response) {
        return purchase(response.getRequestStatus().name(), response.getReceipt());
    }

    static Dictionary purchase(String status, Receipt receipt) {
        Dictionary answer = new Dictionary();
        answer.put("status", status);
        answer.put("receipt", receipt == null ? new Dictionary() : receipt(receipt));
        return answer;
    }

    static Dictionary purchases(PurchaseUpdatesResponse response) {
        Dictionary answer = new Dictionary();
        answer.put("status", response.getRequestStatus().name());
        answer.put("has_more", response.hasMore());
        List<Receipt> receipts = response.getReceipts();
        answer.put("receipts", receipts == null ? new Object[0] : receipts.stream().map(Answers::receipt).toArray());
        return answer;
    }

    static Dictionary receipt(Receipt receipt) {
        Dictionary answer = new Dictionary();
        answer.put("receipt_id", text(receipt.getReceiptId()));
        answer.put("sku", text(receipt.getSku()));
        answer.put("type", receipt.getProductType() == null ? "" : receipt.getProductType().name());
        answer.put("canceled", receipt.isCanceled());
        return answer;
    }

    private static Dictionary product(Product product) {
        Dictionary answer = new Dictionary();
        answer.put("sku", text(product.getSku()));
        answer.put("price", text(product.getPrice()));
        answer.put("title", text(product.getTitle()));
        answer.put("description", text(product.getDescription()));
        answer.put("type", product.getProductType() == null ? "" : product.getProductType().name());
        return answer;
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }
}

package org.godotplugins.amazoniap;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.amazon.device.iap.internal.model.ProductBuilder;
import com.amazon.device.iap.internal.model.ProductDataResponseBuilder;
import com.amazon.device.iap.internal.model.PurchaseUpdatesResponseBuilder;
import com.amazon.device.iap.internal.model.ReceiptBuilder;
import com.amazon.device.iap.internal.model.UserDataBuilder;
import com.amazon.device.iap.model.ProductDataResponse;
import com.amazon.device.iap.model.ProductType;
import com.amazon.device.iap.model.PurchaseUpdatesResponse;
import com.amazon.device.iap.model.Receipt;
import com.amazon.device.iap.model.RequestId;

import org.godotengine.godot.Dictionary;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

public class AnswersTest {

    private static final String SKU = "com.example.test.full_version";

    private static Receipt receipt(Date canceled) {
        return new ReceiptBuilder().setReceiptId("r1").setSku(SKU).setProductType(ProductType.ENTITLED)
                .setPurchaseDate(new Date(1000)).setCancelDate(canceled).build();
    }

    @Test
    public void products() {
        ProductDataResponse response = new ProductDataResponseBuilder().setRequestId(new RequestId())
                .setRequestStatus(ProductDataResponse.RequestStatus.SUCCESSFUL)
                .setUnavailableSkus(Collections.singleton("gone"))
                .setProductData(Collections.singletonMap(SKU, new ProductBuilder().setSku(SKU)
                        .setProductType(ProductType.ENTITLED).setPrice("$7.99").setTitle("Full").setDescription("All")
                        .setSmallIconUrl("http://x/y.png").build())).build();
        Dictionary answer = Answers.products(response);
        assertEquals("SUCCESSFUL", answer.get("status"));
        Dictionary product = (Dictionary) ((Object[]) answer.get("products"))[0];
        assertEquals(SKU, product.get("sku"));
        assertEquals("$7.99", product.get("price"));
        assertEquals("ENTITLED", product.get("type"));
        assertArrayEquals(new String[] {"gone"}, (String[]) answer.get("unavailable"));
    }

    @Test
    public void failedProductsAreEmpty() {
        Dictionary answer = Answers.products(new ProductDataResponseBuilder().setRequestId(new RequestId())
                .setRequestStatus(ProductDataResponse.RequestStatus.FAILED).build());
        assertEquals("FAILED", answer.get("status"));
        assertEquals(0, ((Object[]) answer.get("products")).length);
        assertEquals(0, ((String[]) answer.get("unavailable")).length);
    }

    @Test
    public void purchaseWithAndWithoutReceipt() {
        Dictionary bought = Answers.purchase("SUCCESSFUL", receipt(null));
        Dictionary kept = (Dictionary) bought.get("receipt");
        assertEquals("r1", kept.get("receipt_id"));
        assertEquals(SKU, kept.get("sku"));
        assertEquals(false, kept.get("canceled"));
        assertTrue(((Dictionary) Answers.purchase("PENDING", null).get("receipt")).isEmpty());
    }

    @Test
    public void purchasesKeepCanceledAndNeverTheCustomer() {
        Dictionary answer = Answers.purchases(new PurchaseUpdatesResponseBuilder().setRequestId(new RequestId())
                .setRequestStatus(PurchaseUpdatesResponse.RequestStatus.SUCCESSFUL).setHasMore(true)
                .setUserData(new UserDataBuilder().setUserId("customer-1").setMarketplace("US").build())
                .setReceipts(Arrays.asList(receipt(null), receipt(new Date(2000)))).build());
        Object[] receipts = (Object[]) answer.get("receipts");
        assertEquals(2, receipts.length);
        assertEquals(false, ((Dictionary) receipts[0]).get("canceled"));
        assertEquals(true, ((Dictionary) receipts[1]).get("canceled"));
        assertEquals(true, answer.get("has_more"));
        assertTrue(!answer.toString().contains("customer-1"));
    }
}

package com.dorara.application.service;

import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;

@Service
public class RazorpayService {
	
	@Value("${razorpay.secret}")
    private String razorpaySecret;

	private final RazorpayClient razorpayClient;

	public RazorpayService(RazorpayClient razorpayClient) {
		this.razorpayClient = razorpayClient;
	}

	public Order createRazorpayOrder(Double amount) throws RazorpayException {

		JSONObject options = new JSONObject();
		options.put("amount", (int) (amount * 100));
		options.put("currency", "INR");
		options.put("receipt", "txn_" + System.currentTimeMillis());

		return razorpayClient.orders.create(options);
	}

	public boolean verifySignature(String orderId, String paymentId, String signature) {

		try {
			String data = orderId + "|" + paymentId;
			String generated = hmacSHA256(data, razorpaySecret);

			return generated.equals(signature);

		} catch (Exception e) {
			return false;
		}
	}
	
	private String hmacSHA256(String data, String secret) throws Exception {

        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(), "HmacSHA256");

        mac.init(keySpec);

        byte[] rawHmac = mac.doFinal(data.getBytes());

        return Base64.getEncoder().encodeToString(rawHmac);
    }
	
	public Refund createRefund(String paymentId, Double amount) throws RazorpayException {

	    JSONObject request = new JSONObject();
	    request.put("amount", (int)(amount * 100)); // in paise

	    return razorpayClient.payments.refund(paymentId, request);
	}
}
package org.example.Fashion_Store.Sevice;

import jakarta.servlet.http.HttpServletRequest;
import org.example.Fashion_Store.Jpas.CartDetailJpa;
import org.example.Fashion_Store.Jpas.OderJpa;
import org.example.Fashion_Store.Jpas.OrderDetailJpa;
import org.example.Fashion_Store.Jpas.PayJpa;
import org.example.Fashion_Store.Model.*;
import org.example.Fashion_Store.config.ConfigPay;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;


import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class PayService {

    @Autowired
    OderJpa oderJpa;

    @Autowired
    PayJpa payJpa;

    @Autowired
    UserSevice userSevice;


    @Autowired
    CartDetailJpa cartDetailJpa;

    @Autowired
    HttpServletRequest request;

    @Autowired
    OrderDetailJpa orderDetailJpa;

    public String getPay(int total, int orderId) throws UnsupportedEncodingException {

        String vnp_Version = "2.1.0";
        String vnp_Command = "pay";
        String orderType = "other";

//        long amount = 100000*100;

        String bankCode = "NCB";

        String vnp_IpAddr = "127.0.0.1";

        String vnp_TmnCode = ConfigPay.vnp_TmnCode;

        Map<String, String> vnp_Params = new HashMap<>();

        vnp_Params.put("vnp_Version", vnp_Version);

        vnp_Params.put("vnp_Command", vnp_Command);

        vnp_Params.put("vnp_TmnCode", vnp_TmnCode);

        vnp_Params.put("vnp_Amount", String.valueOf(total * 100));

        vnp_Params.put("vnp_CurrCode", "VND");

        vnp_Params.put("vnp_BankCode", bankCode);

//        vnp_Params.put("vnp_TxnRef", vnp_TxnRef);

        vnp_Params.put("vnp_TxnRef", String.valueOf(orderId));

//        vnp_Params.put("vnp_OrderInfo", "Thanh toan don hang:" + vnp_TxnRef);
//        vnp_Params.put("vnp_OrderInfo", "Thanh toan don hang:" + orderId);

        vnp_Params.put("vnp_OrderInfo", "Thanh toan don hang:" + orderId);

        vnp_Params.put("vnp_OrderType", orderType);

        vnp_Params.put("vnp_Locale", "vn");

        vnp_Params.put("vnp_ReturnUrl", ConfigPay.vnp_ReturnUrl);

        vnp_Params.put("vnp_IpAddr", vnp_IpAddr);

        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        String vnp_CreateDate = formatter.format(cld.getTime());
        vnp_Params.put("vnp_CreateDate", vnp_CreateDate);

        cld.add(Calendar.MINUTE, 15);
        String vnp_ExpireDate = formatter.format(cld.getTime());
        vnp_Params.put("vnp_ExpireDate", vnp_ExpireDate);

        List fieldNames = new ArrayList(vnp_Params.keySet());
        Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        Iterator itr = fieldNames.iterator();

        while (itr.hasNext()) {
            String fieldName = (String) itr.next();
            String fieldValue = (String) vnp_Params.get(fieldName);
            if ((fieldValue != null) && (fieldValue.length() > 0)) {
                //Build hash data
                hashData.append(fieldName);
                hashData.append('=');
                hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                //Build query
                query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII.toString()));
                query.append('=');
                query.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                if (itr.hasNext()) {
                    query.append('&');
                    hashData.append('&');
                }
            }
        }
        String queryUrl = query.toString();
        String vnp_SecureHash = ConfigPay.hmacSHA512(ConfigPay.secretKey, hashData.toString());
        queryUrl += "&vnp_SecureHash=" + vnp_SecureHash;
        String paymentUrl = ConfigPay.vnp_PayUrl + "?" + queryUrl;

        return paymentUrl;
    }


    public void deleteCartDetail(String idCart) {

        List<String> idCartList = Arrays.asList(idCart.replace("[", "").replace("]", "").split(", "));

        for (String item : idCartList) {

            Optional<User> userId = userSevice.getUserFromCookie(request);

            Cart_Details cartDetails = cartDetailJpa.findById(Integer.parseInt(item)).orElse(null);

            if (userId.get().getId() == cartDetails.getUser().getId()) {
                cartDetailJpa.delete(cartDetails);
            }

        }
    }


    public boolean savePayments(String transactionCode, String responseCode, String bankCode, float price, int orderId) {
        try {
            payments payments = new payments();
            Order order;

            if (orderId == 0) {
                order = oderJpa.findById(Integer.parseInt(transactionCode)).orElse(null);
            } else {
                order = oderJpa.findById(orderId).orElse(null);
            }

            order.setPayments_status(responseCode.equalsIgnoreCase("00") ? "Wait" : "Fail");

            payments.setOrder(order);

            payments.setTransaction_code(transactionCode);

            payments.setPay_date(new Date());

            payments.setBank_code(bankCode);

            payments.setPrice(price);

            payments.setReponse_code(responseCode);

            payJpa.save(payments);

            oderJpa.save(order);

        } catch (Exception e) {
            return false;
        }

        return true;
    }


    public int saveOrderAndOrderDetail(String address, String idCart) {

        Optional<User> userId = userSevice.getUserFromCookie(request);

        Order order = new Order(0, address, new Date(), true, "Pending", userId.get(), null, null);

        oderJpa.save(order);

        List<String> idCartArray = Arrays.asList(idCart.replace("[", "").replace("]", "").split(", "));

        for (String itemId : idCartArray) {
            Cart_Details cartDetails = cartDetailJpa.findById(Integer.parseInt(itemId)).orElse(null);
            if (cartDetails != null) {
                Order_detail orderDetail = new Order_detail();
                orderDetail.setColor(cartDetails.getProductVariant().getColor().getColor());
                orderDetail.setPrice(cartDetails.getProductVariant().getPrice());
                orderDetail.setQuantity(cartDetails.getQuantity());
                orderDetail.setSize(cartDetails.getProductVariant().getSize().getSize());
                orderDetail.setOrder(order);
                orderDetail.setProductVariant(cartDetails.getProductVariant());

                orderDetailJpa.save(orderDetail);
            }

        }

        return order.getId();
    }


}

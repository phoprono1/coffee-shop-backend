    package com.cafemanagement.cafemanagementbackend.security;

    import org.springframework.beans.factory.annotation.Value;
    import org.springframework.stereotype.Component;

    import javax.crypto.Mac;
    import javax.crypto.spec.SecretKeySpec;
    import java.io.UnsupportedEncodingException;
    import java.net.URLEncoder;
    import java.nio.charset.StandardCharsets;
    import java.security.InvalidKeyException;
    import java.security.NoSuchAlgorithmException;
    import java.util.Enumeration;
    import java.util.Formatter;
    import java.util.HashMap;
    import java.util.Iterator;
    import java.util.Map;
    import java.util.TreeMap;

    import jakarta.servlet.http.HttpServletRequest;

    @Component
    public class VnpayUtil {

        @Value("${application.vnpay.tmn-code}")
        private String tmnCode;
        @Value("${application.vnpay.hash-secret}")
        private String hashSecret;
        @Value("${application.vnpay.api-url}")
        private String vnpayApiUrl;
        @Value("${application.vnpay.return-url}")
        private String vnpayReturnUrl;
        @Value("${application.vnpay.ipn-url}")
        private String vnpayIpnUrl;
        @Value("${application.vnpay.bank-code}") // <-- THÊM LẠI DÒNG NÀY
        private String vnpayBankCode; // <-- THÊM LẠI DÒNG NÀY

        // Method để tạo URL thanh toán VNPAY
        public String createPaymentUrl(long amount, String orderInfo, String txnRef, String ipAddress) throws UnsupportedEncodingException {
            String vnp_Version = "2.1.0";
            String vnp_Command = "pay";
            String vnp_TmnCode = tmnCode;
            String vnp_Amount = String.valueOf(amount * 100);
            String vnp_CurrCode = "VND";
            String vnp_TxnRef = txnRef;
            String vnp_OrderInfo = orderInfo;
            String vnp_OrderType = "other";
            String vnp_Locale = "vn";
            String vnp_ReturnUrl = vnpayReturnUrl;
            String vnp_IpAddr = ipAddress;
            String vnp_CreateDate = getVnPayDateFormat(System.currentTimeMillis());
            String vnp_ExpireDate = getVnPayDateFormat(System.currentTimeMillis() + (15 * 60 * 1000));

            Map<String, String> vnp_Params = new TreeMap<>();
            vnp_Params.put("vnp_Version", vnp_Version);
            vnp_Params.put("vnp_Command", vnp_Command);
            vnp_Params.put("vnp_TmnCode", vnp_TmnCode);
            vnp_Params.put("vnp_Amount", vnp_Amount);
            vnp_Params.put("vnp_CurrCode", vnp_CurrCode);
            vnp_Params.put("vnp_TxnRef", vnp_TxnRef);
            vnp_Params.put("vnp_OrderInfo", vnp_OrderInfo);
            vnp_Params.put("vnp_OrderType", vnp_OrderType);
            vnp_Params.put("vnp_Locale", vnp_Locale);
            vnp_Params.put("vnp_ReturnUrl", vnp_ReturnUrl);
            vnp_Params.put("vnp_IpAddr", vnp_IpAddr);
            vnp_Params.put("vnp_CreateDate", vnp_CreateDate);
            vnp_Params.put("vnp_ExpireDate", vnp_ExpireDate);
            vnp_Params.put("vnp_BankCode", vnpayBankCode); // Sử dụng VNBANK từ cấu hình

            // Sắp xếp các tham số và tạo hashData và query string
            StringBuilder hashData = new StringBuilder();
            StringBuilder query = new StringBuilder();

            // Sử dụng TreeMap để đảm bảo các tham số được sắp xếp theo key
            // Lặp qua các entry của TreeMap
            Iterator<Map.Entry<String, String>> itr = new TreeMap<>(vnp_Params).entrySet().iterator();
            while (itr.hasNext()) {
                Map.Entry<String, String> entry = itr.next();
                String key = entry.getKey();
                String value = entry.getValue();

                // Nối key và value ĐÃ ĐƯỢC URL ENCODE cho chuỗi hash
                hashData.append(key);
                hashData.append("=");
                hashData.append(value); // <-- Đây là lỗi, giá trị cần được URL encode trước khi thêm vào hashData nếu nó chứa ký tự đặc biệt

                // Nối key và value ĐÃ ĐƯỢC URL ENCODE cho chuỗi query cuối cùng
                query.append(URLEncoder.encode(key, StandardCharsets.US_ASCII));
                query.append("=");
                query.append(URLEncoder.encode(value, StandardCharsets.US_ASCII));

                if (itr.hasNext()) {
                    hashData.append("&");
                    query.append("&");
                }
            }

            // Sửa lại cách tạo hashData (cần URL encode giá trị tham số trước khi nối chuỗi hash)
            // Cách đúng là:
            StringBuilder correctHashDataBuilder = new StringBuilder();
            Iterator<Map.Entry<String, String>> hashItr = new TreeMap<>(vnp_Params).entrySet().iterator();
            while (hashItr.hasNext()) {
                Map.Entry<String, String> entry = hashItr.next();
                correctHashDataBuilder.append(entry.getKey());
                correctHashDataBuilder.append("=");
                correctHashDataBuilder.append(URLEncoder.encode(entry.getValue(), StandardCharsets.US_ASCII.toString())); // <-- PHẢI URL ENCODE Ở ĐÂY
                if (hashItr.hasNext()) {
                    correctHashDataBuilder.append("&");
                }
            }
            String vnp_SecureHash = hmacSHA512(hashSecret, correctHashDataBuilder.toString()); // <-- SỬ DỤNG CHUỖI ĐÃ SỬA

            return vnpayApiUrl + "?" + query.toString() + "&vnp_SecureHash=" + vnp_SecureHash;
        }

        // Method để xác minh chữ ký từ VNPAY IPN hoặc ReturnUrl
        public boolean validateHash(Map<String, String> vnp_Params) throws UnsupportedEncodingException {
            String secureHash = vnp_Params.get("vnp_SecureHash");
            if (secureHash == null) {
                return false;
            }

            Map<String, String> checkParams = new HashMap<>(vnp_Params);
            checkParams.remove("vnp_SecureHashType");
            checkParams.remove("vnp_SecureHash");

            // Tạo chuỗi hashData để xác minh (cũng cần URL encode các giá trị tham số)
            StringBuilder hashData = new StringBuilder();
            Iterator<Map.Entry<String, String>> itr = new TreeMap<>(checkParams).entrySet().iterator(); // TreeMap để đảm bảo sắp xếp
            while (itr.hasNext()) {
                Map.Entry<String, String> entry = itr.next();
                hashData.append(entry.getKey());
                hashData.append("=");
                hashData.append(URLEncoder.encode(entry.getValue(), StandardCharsets.US_ASCII.toString())); // <-- PHẢI URL ENCODE Ở ĐÂY
                if (itr.hasNext()) {
                    hashData.append("&");
                }
            }
            String mySecureHash = hmacSHA512(hashSecret, hashData.toString());
            return mySecureHash.equals(secureHash);
        }

        // Hàm tạo HmacSHA512 (không thay đổi)
        private String hmacSHA512(String key, String data) {
            try {
                Mac sha512Hmac = Mac.getInstance("HmacSHA512");
                SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
                sha512Hmac.init(secretKey);
                byte[] hash = sha512Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
                Formatter formatter = new Formatter();
                for (byte b : hash) {
                    formatter.format("%02x", b);
                }
                return formatter.toString();
            } catch (NoSuchAlgorithmException | InvalidKeyException e) {
                throw new RuntimeException("Error during HmacSHA512 hashing", e);
            }
        }

        // Lấy thời gian theo định dạng VNPAY yêu cầu (yyyyMMddHHmmss) (không thay đổi)
        private String getVnPayDateFormat(long timestamp) {
            return new Formatter().format("%tY%<tm%<td%<tH%<tM%<tS", timestamp).toString();
        }

        // Helper để lấy các tham số từ HttpServletRequest (cho IPN/ReturnUrl) (không thay đổi)
        public Map<String, String> getVnpayParamsFromRequest(HttpServletRequest request) {
            Map<String, String> vnp_Params = new HashMap<>();
            Enumeration<String> params = request.getParameterNames();
            while (params.hasMoreElements()) {
                String fieldName = params.nextElement(); // <-- KHÔNG URL ENCODE fieldName ở đây
                String fieldValue = request.getParameter(fieldName); // <-- request.getParameter() đã tự động DECODE rồi

                if (fieldValue != null && !fieldValue.isEmpty()) {
                    vnp_Params.put(fieldName, fieldValue);
                }
            }
            return vnp_Params;
        }
    }
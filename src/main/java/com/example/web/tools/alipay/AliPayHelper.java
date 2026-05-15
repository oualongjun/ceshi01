
package com.example.web.tools.alipay;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.domain.AlipayTradeRefundModel;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;


public class AliPayHelper {

    private static final String GATEWAY_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private static final String FORMAT = "JSON";
    private static final String CHARSET = "UTF-8";
    //签名方式
    private static final String SIGN_TYPE = "RSA2";

    private static final String APP_ID = "9021000158680157";


    private static final String App_Private_Key = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQC6SZAlYvRdsE5hPeZpFMHLAcyg08VnH39mlxYZm3D4hq3nAGjkVFnLqSs0UO+SlS75EudpgBNeAqilfdPmj0qrQyYeQ0bMTfwN44YlqpPRnowjtegBfwAT5EiQYi3JjQWhax9HYH8g+DiFVBhsObBYBQUo54Gr9bCgEYKQl122yN/i6weK4bgVCWhu+ojXrDfQUX+kB1P5d6DeQ/5FjIEsDpnKs+taF6V465he7lFKLvqIQlwSBQMXvobRpwEnq0YzFSHeVo75VAF7q9lRk54HFY34tdUTunEmJxeTBcYPRFsuBtTSavMEaEZYrx461JvUQNLpClD0eFkJHslUp9f3AgMBAAECggEBAKpd3JZUiWeldgk4syAm+5TNcHclNcO56qnIQ03n+slPYnuAxG0NN5IqhHi0DGXiSbNAtqKlnxC7HcE78i9JnOBD6PiETptKNtn82xJXjhiHB2MhWa0EmO2YOUTShU1uy1d0wIZmmd1tJUPKRQu1NrFI5g8iqlS5vW6mlOHnjK08ORThoQPhfmI6XfOZuEc23dksxm1wJaoKqVDfR0Uut6TK53GeDYvzMDpKIBRnHyf60xQcfmQIcvy0KzlviFytbhIap7G/XEo9MaCUpSJ2JIIIdofiMu3y4HTC90/NftKYWCJ3P3YiZlcl7WnlzJ5aOm9ccnWzR/lhFqVw1QeA7gECgYEA2r8CVEhBtxXhh584Rt4Kja+XgxtOTlGRyh0TR0XurFh34ztmbWBtSKAxwn80AZEkFVHNzUh4wAnjpRSkTzuHkhCsOAat4RDTMCK/kOfY1eJhpQgSJTBC+WKpPpmv6gihuXyLFKXERLOPCP9/NRP2P+JFs0F0gu2zK6PpGs4LJr8CgYEA2gNm5fHWQX5MXugfjw7jhbPicfdWHxpdfLPCT8llznS496JHEl22IidXLVrYTBrLOVfgC5K12coIFrYy72A5QMd7HkYzwjt+yQT5pytsklNBRJT1cX5vnZdUYdimBxRXRozso7Ag4xn85LZ0+WYfLQX5nMZzPCLAMDzbf0SAlMkCgYB3zUcES/KZyEUVlxEmVvNmt/V+G5VedXQoQpZNYbKe93DppZ2qZ7ZSoVG/WRVtikU92+if9oITgxcHUW/P6SWNzM3VfWr7qdBQO6e5QBFUysB5txrg/TahCPTyUQ+0WHfic6BkdYkxqzm6TtwngMBMKqvLyhx6nJ6VVxcS1CftVwKBgQCeXHxBKZMdzdVB11EdRI5mz4z8hdJsE2W3MIhEFqI5/rVhQ+JmZ+XmFzeO/X9CgO///mIDZhVsVwHbJYwIL5hHAt/e1NXCEB9/e3qxQKzD+W/elmlXgKUpDwS/cnTfjZn76F/4YvbwoC8AH70GcHTS6pUvmUOZehCquXojjynraQKBgDJuidrLIDdCz8pJvZwI1vgu88kzvEkuPZnmplD3RfbtoUa4PlgNkyHZj7/U2rUyLlQdtwQ6e2XUvtd5qlFfs3zJxV59iezd84QHCYwrGcA306Gn1EhgP24Z4nehGQ3UUpoXxEefTv7lVQlWlhv5whDErWsr1jC9eP+IbVb7pywh";

    private static final String App_Public_Key = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAkzovrB1rIHidqUk1VnIlYyd6L7E8XnPDDHr57jukmYeaBA5EyhLZzTBP8R0IYYyzrEKBKE2JpbLR55wqMd8sU6EpBuDHY7JbqkrOWQv80YPFzM6bqKGMyylaBXu+sUS5qSktM5bFtzOig3hoR2RhUtQ7imxn65sHlq5LwuWein9TVdS800AFGGvyK7N1QBivZdQp5JfEyo8/0//nWPsi8OoIiobvK/TEoRkO/Kev+fvN90dvycpQrQi6KSN3Qk8yDuhPPj2GPK0ghqytjONsXR1LiLabIqulGOhNe3AEvW4W4TykzUGVVgZozixdDv7UB5ewQCszMIUTK5/ZkWFh2QIDAQAB";


    public static AlipayClient GetClient() {
        // 1. 创建Client，通用SDK提供的Client，负责调用支付宝的API
        AlipayClient alipayClient = new DefaultAlipayClient(GATEWAY_URL, APP_ID,
                App_Private_Key, "json", "UTF-8", App_Public_Key, SIGN_TYPE);
        return alipayClient;
    }

    /**
     * 支付宝进行支付流程
     *
     * @param subject     名称
     * @param outTradeNo  订单号
     * @param totalAmount 金额
     * @param callBackUrl 回调地址
     * @return
     * @throws Exception
     */
    public static String CreatePay(String body, String subject, String outTradeNo, String totalAmount, String callBackUrl) throws Exception {

        // 1. 创建Client，通用SDK提供的Client，负责调用支付宝的API
        AlipayClient alipayClient = GetClient();

        // 2. 创建 Request并设置Request参数
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();  // 发送请求的 Request类
        request.setNotifyUrl("");
        request.setReturnUrl(callBackUrl);
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", outTradeNo);  // 我们自己生成的订单编号
        bizContent.put("total_amount", totalAmount); // 订单的总金额
        bizContent.put("subject", subject);   // 支付的名称
        bizContent.put("body", body);   // 支付的名称
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");  // 固定配置
        request.setBizContent(bizContent.toString());
        // 执行请求，拿到响应的结果，返回给浏览器
        String form = "";
        try {
            form = alipayClient.pageExecute(request).getBody(); // 调用SDK生成表单
        } catch (AlipayApiException e) {
            e.printStackTrace();
        }
        return form;
    }

    public static String QueryPayStatus(String outTradeNo) {
        // 1. 创建Client，通用SDK提供的Client，负责调用支付宝的API
        AlipayClient alipayClient = GetClient();
        //请求
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        //数据
        AlipayTradeQueryModel bizModel = new AlipayTradeQueryModel();
        bizModel.setOutTradeNo(outTradeNo);
        request.setBizModel(bizModel);
        try {
            //完成签名并执行请求
            AlipayTradeQueryResponse response = alipayClient.execute(request);
            if (response.isSuccess()) {
                return response.getBody();

            } else {

                return null;
            }
        } catch (AlipayApiException e) {

            return null;
        }


    }

    public static String CreateReturn(String OrderNo, String PayOrderNo, String returnMoney) throws AlipayApiException {
        // 1. 创建Client，通用SDK提供的Client，负责调用支付宝的API
        AlipayClient alipayClient = GetClient();
        // 构造请求参数以调用接口
        AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
        AlipayTradeRefundModel model = new AlipayTradeRefundModel();

        // 设置商户订单号
        model.setOutTradeNo(PayOrderNo);


        // 设置退款金额
        model.setRefundAmount(returnMoney);


        // 设置退款原因说明
        model.setRefundReason("正常退款");

        // 设置退款请求号
        model.setOutRequestNo(OrderNo);

        request.setBizModel(model);
        AlipayTradeRefundResponse response = alipayClient.execute(request);

        if (response.isSuccess()) {
            return response.getBody();
        } else {
            return null;
        }
    }

}

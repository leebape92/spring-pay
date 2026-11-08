package com.example.demo.kakaopay.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KakaopayApproveResponse {
	private String aid;
    private String tid;
    private String cid;
    private String partner_order_id;
    private String partner_user_id;
    private String payment_method_type;
    private KakaopayAmount amount;
    private String item_name;
    private Integer quantity;
    private String created_at;
    private String approved_at;
}

package com.example.demo.payment.service;

import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.demo.payment.code.ExternalPagePath;
import com.example.demo.payment.code.PayChannel;
import com.example.demo.payment.code.PaymentStatus;
import com.example.demo.payment.domain.PaymentOrder;

/**
 * [책임] 우리 서버에서 결제 처리를 마친 뒤 고객 브라우저를 어디로 보낼지 결정
 *
 * - INTERNAL : 우리 결과 페이지 (/payment/result?orderId=...)
 * - EXTERNAL : 제휴사 페이지 (externalUrl + /approve|cancel|fail/test.html?orderId=...)
 *
 * 참고: 카카오/토스 EXTERNAL 결제는 PG 결제창이 제휴사 페이지로 바로 돌려보내므로 여기를 거치지 않습니다.
 *       (KakaopayService/TosspayService 의 ready 에서 PG 에 제휴사 주소를 직접 넘김)
 *       EXTERNAL 에서 이 클래스를 쓰는 건 결제창이 없는 카드결제뿐입니다.
 */
@Component
public class PaymentReturnUrlResolver {

	public String resolve(PaymentOrder order) {
		String url = "/payment/result?orderId=" + order.getOrderId();

		if (order.getChannel() == PayChannel.EXTERNAL) {
			String pagePath = ExternalPagePath.APPROVE;
			if (order.getStatus() == PaymentStatus.CANCELED) {
				pagePath = ExternalPagePath.CANCEL;
			} else if (order.getStatus() == PaymentStatus.FAILED) {
				pagePath = ExternalPagePath.FAIL;
			}
			url = UriComponentsBuilder.fromUriString(order.getExternalUrl() + pagePath)
					.queryParam("orderId", order.getOrderId())
					.queryParam("partnerOrderNo", order.getPartnerOrderNo())
					.encode()
					.toUriString();
		}
		return url;
	}
}

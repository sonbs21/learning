# Spring Security

> Nguồn: <https://docs.spring.io/spring-boot/reference/web/spring-security.html>

Nếu [Spring Security](https://spring.io/projects/spring-security) có trên classpath, thì web application được bảo mật theo mặc định. Điều này bao gồm cả việc bảo mật endpoint `/error` của Spring Boot. Spring Boot dựa vào chiến lược content negotiation của Spring Security để quyết định dùng `httpBasic` hay `formLogin`. Để thêm bảo mật ở cấp method cho web application, bạn cũng có thể thêm [`@EnableMethodSecurity`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/config/annotation/method/configuration/EnableMethodSecurity.html) với các thiết lập mong muốn. Thông tin bổ sung có trong [Spring Security Reference Guide](https://docs.spring.io/spring-security/reference/7.2/servlet/authorization/method-security.html).

[`UserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/UserDetailsService.html) mặc định có một user duy nhất. Tên user là `user`, còn mật khẩu là ngẫu nhiên và được in ra ở level WARN khi ứng dụng khởi động, như ví dụ sau:

```
Using generated security password: 78fa095d-3f4c-48b1-ad50-e24c31d5cf35

This generated password is for development use only. Your security configuration must be updated before running your application in production.
```

*(Ghi chú người dịch: log trên nghĩa là "Đang dùng mật khẩu bảo mật được sinh ra: ... Mật khẩu được sinh ra này chỉ dùng cho môi trường phát triển. Cấu hình bảo mật của bạn phải được cập nhật trước khi chạy ứng dụng trên production.")*

> **NOTE:** Nếu bạn tinh chỉnh cấu hình logging, hãy đảm bảo category `org.springframework.boot.security.autoconfigure` được đặt để ghi các message ở level `WARN`. Nếu không, mật khẩu mặc định sẽ không được in ra.

Bạn có thể thay đổi username và password bằng cách cung cấp `spring.security.user.name` và `spring.security.user.password`.

Các tính năng cơ bản bạn có mặc định trong một web application là:

- Một bean [`UserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/UserDetailsService.html) (hoặc [`ReactiveUserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/ReactiveUserDetailsService.html) với ứng dụng WebFlux) có kho lưu trữ in-memory và một user duy nhất với mật khẩu được sinh ra (xem [`SecurityProperties.User`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/security/autoconfigure/SecurityProperties.User.html) để biết các property của user).
- Bảo mật bằng form login hoặc HTTP Basic (tùy theo header `Accept` trong request) cho toàn bộ ứng dụng (bao gồm cả các actuator endpoint nếu actuator có trên classpath).
- Một [`DefaultAuthenticationEventPublisher`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/authentication/DefaultAuthenticationEventPublisher.html) để publish các authentication event.

Bạn có thể cung cấp một [`AuthenticationEventPublisher`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/authentication/AuthenticationEventPublisher.html) khác bằng cách thêm một bean cho nó.

## Bảo mật MVC (MVC Security)

Cấu hình bảo mật mặc định được implement trong [`ServletWebSecurityAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/security/autoconfigure/web/servlet/ServletWebSecurityAutoConfiguration.html) và [`UserDetailsServiceAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/security/autoconfigure/UserDetailsServiceAutoConfiguration.html).

Để tắt hoàn toàn cấu hình bảo mật web application mặc định, bao gồm cả bảo mật Actuator, hoặc để kết hợp nhiều component Spring Security như OAuth2 Client và Resource Server, hãy thêm một bean kiểu [`SecurityFilterChain`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/web/SecurityFilterChain.html) (làm vậy không tắt cấu hình [`UserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/UserDetailsService.html)). Để tắt luôn cấu hình [`UserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/UserDetailsService.html), hãy thêm một bean kiểu [`UserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/UserDetailsService.html), [`AuthenticationProvider`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/authentication/AuthenticationProvider.html) hoặc [`AuthenticationManager`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/authentication/AuthenticationManager.html).

Auto-configuration của [`UserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/UserDetailsService.html) cũng sẽ lùi lại (back off) khi bất kỳ module Spring Security nào sau đây có trên classpath:

- `spring-security-oauth2-client`
- `spring-security-oauth2-resource-server`
- `spring-security-saml2-service-provider`

Để dùng [`UserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/UserDetailsService.html) cùng với một hoặc nhiều dependency này, hãy định nghĩa bean [`InMemoryUserDetailsManager`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/provisioning/InMemoryUserDetailsManager.html) của riêng bạn.

Các quy tắc truy cập (access rule) có thể được ghi đè bằng cách thêm một bean [`SecurityFilterChain`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/web/SecurityFilterChain.html) tùy chỉnh. Spring Boot cung cấp các method tiện lợi có thể dùng để ghi đè quy tắc truy cập cho các actuator endpoint và static resource. [`EndpointRequest`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/security/autoconfigure/actuate/web/servlet/EndpointRequest.html) có thể được dùng để tạo một [`RequestMatcher`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/web/util/matcher/RequestMatcher.html) dựa trên property `management.endpoints.web.base-path`. [`PathRequest`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/security/autoconfigure/web/servlet/PathRequest.html) có thể được dùng để tạo một [`RequestMatcher`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/web/util/matcher/RequestMatcher.html) cho resource ở các vị trí thường dùng.

## Bảo mật WebFlux (WebFlux Security)

Tương tự ứng dụng Spring MVC, bạn có thể bảo mật ứng dụng WebFlux bằng cách thêm dependency `spring-boot-starter-security`. Cấu hình bảo mật mặc định được implement trong [`ReactiveWebSecurityAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/security/autoconfigure/web/reactive/ReactiveWebSecurityAutoConfiguration.html) và [`ReactiveUserDetailsServiceAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/security/autoconfigure/ReactiveUserDetailsServiceAutoConfiguration.html). Ngoài reactive web application, cái sau cũng được auto-configure khi dùng RSocket. [`ReactiveWebSecurityAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/security/autoconfigure/web/reactive/ReactiveWebSecurityAutoConfiguration.html) import `WebFluxSecurityConfiguration` cho bảo mật web. [`ReactiveUserDetailsServiceAutoConfiguration`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/security/autoconfigure/ReactiveUserDetailsServiceAutoConfiguration.html) auto-configure việc xác thực (authentication).

Để tắt hoàn toàn cấu hình bảo mật web application mặc định, bao gồm cả bảo mật Actuator, hãy thêm một bean kiểu [`WebFilterChainProxy`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/web/server/WebFilterChainProxy.html) (làm vậy không tắt cấu hình [`ReactiveUserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/ReactiveUserDetailsService.html)). Để tắt luôn cấu hình [`ReactiveUserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/ReactiveUserDetailsService.html), hãy thêm một bean kiểu [`ReactiveUserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/ReactiveUserDetailsService.html) hoặc [`ReactiveAuthenticationManager`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/authentication/ReactiveAuthenticationManager.html).

Auto-configuration của [`ReactiveUserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/ReactiveUserDetailsService.html) cũng sẽ lùi lại khi bất kỳ module Spring Security nào sau đây có trên classpath:

- `spring-security-oauth2-client`
- `spring-security-oauth2-resource-server`
- `spring-security-saml2-service-provider`

Để dùng [`ReactiveUserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/ReactiveUserDetailsService.html) cùng với một hoặc nhiều dependency này, hãy định nghĩa bean [`MapReactiveUserDetailsService`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/core/userdetails/MapReactiveUserDetailsService.html) của riêng bạn.

Quy tắc truy cập và việc dùng nhiều component Spring Security như OAuth 2 Client và Resource Server có thể được cấu hình bằng cách thêm một bean [`SecurityWebFilterChain`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/web/server/SecurityWebFilterChain.html) tùy chỉnh. Spring Boot cung cấp các method tiện lợi có thể dùng để ghi đè quy tắc truy cập cho các actuator endpoint và static resource. [`EndpointRequest`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/security/autoconfigure/actuate/web/reactive/EndpointRequest.html) có thể được dùng để tạo một [`ServerWebExchangeMatcher`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/web/server/util/matcher/ServerWebExchangeMatcher.html) dựa trên property `management.endpoints.web.base-path`.

[`PathRequest`](https://docs.spring.io/spring-boot/4.2.0/api/java/org/springframework/boot/security/autoconfigure/web/reactive/PathRequest.html) có thể được dùng để tạo một [`ServerWebExchangeMatcher`](https://docs.spring.io/spring-security/reference/7.2/api/java/org/springframework/security/web/server/util/matcher/ServerWebExchangeMatcher.html) cho resource ở các vị trí thường dùng.

Ví dụ, bạn có thể tùy chỉnh cấu hình bảo mật bằng cách thêm đoạn như sau:

```java
import org.springframework.boot.security.autoconfigure.web.reactive.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration(proxyBeanMethods = false)
public class MyWebFluxSecurityConfiguration {

	@Bean
	public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
		http.authorizeExchange((exchange) -> {
			exchange.matchers(PathRequest.toStaticResources().atCommonLocations()).permitAll();
			exchange.pathMatchers("/foo", "/bar").authenticated();
		});
		http.formLogin(withDefaults());
		return http.build();
	}

}
```

## OAuth2

[OAuth2](https://oauth.net/2/) là một authorization framework được dùng rộng rãi. Để biết chi tiết cách cấu hình và dùng OAuth2 với web application, xem [mục "OAuth2"](https://docs.spring.io/spring-boot/reference/security/oauth2.html#security.oauth2) trong phần "Security".

## SAML 2.0

[SAML v2.0](https://docs.oasis-open.org/security/saml/Post2.0/sstc-saml-tech-overview-2.0.html) là một framework được áp dụng rộng rãi để trao đổi thông tin bảo mật giữa các đối tác kinh doanh trực tuyến. Để biết chi tiết cách cấu hình và dùng SAML 2.0 với web application, xem [mục "SAML 2.0"](https://docs.spring.io/spring-boot/reference/security/saml2.html#security.saml2) trong phần "Security".

# gateway-service

바깥 요청이 들어오는 문이다. 포트 8000. Eureka 에서 받은 목록으로 서비스 이름(`lb://order-service`, `lb://product-service`, `lb://member-service`)을 실제 주소로 바꿔 넘긴다.

## 경로를 적는 방식: yml 을 남긴다
경로(`routes`)는 설정 저장소의 `gateway-service.yml` 에 둔다(Day 7 에 옮겼다). 경로를 바꿀 때 게이트웨이를 다시 빌드하지 않는다. 시간 제한, CORS, `default-filters` 는 프로젝트 안의 `application.yml` 에 남겼다.
Java 설정(`RouteLocator`)은 조건을 코드로 계산해야 하거나 경로를 DB 같은 곳에서 읽어 만들 때 고른다. 지금은 그런 경로가 없다.
같은 id 의 경로를 yml 과 Java 에 함께 두지 않는다.

## RewritePath 와 StripPrefix
| 필터 | 하는 일 | 쓰는 곳 |
|---|---|---|
| `RewritePath=/v1/?(?<segment>.*), /$\{segment}` | 정규식으로 찾아 바꾼다. 경로의 어느 부분이든 고칠 수 있다 | `order-v1-route` |
| `StripPrefix=1` | 앞에서부터 경로 조각을 개수만큼 뗀다. 접두사를 떼는 일만 한다 | `member-v1-route` |

## 경로의 순서
조건이 맞는 첫 경로 하나만 고른다. 좁은 조건을 위에 둔다. 모든 경로를 받던 `monolith-route`(`Path=/**`)는 Day 10 에 모놀리식과 함께 없앴다. 이제 경로에 없는 주소는 404 다.

## 필터와 순서 값
값이 작을수록 바깥쪽이다. 요청은 먼저 만나고 응답은 나중에 만난다.

| 순서 값 | 필터 | 종류 | 이유 |
|---|---|---|---|
| -2 | `ResponseTimeFilter` | 전역 | 가장 바깥에서 재야 다른 필터가 쓴 시간까지 들어간다. 응답이 나가기 직전(`beforeCommit`)에 `X-Response-Time` 헤더를 붙인다 |
| -1 | `GlobalLogFilter` | 전역 | 경로 필터(1부터)보다 바깥에서 모든 요청의 시작과 끝을 찍는다 |
| -1 | `JwtAuthenticationFilter` | 전역 | 경로 필터(1부터)보다 먼저 토큰을 확인해야 `RequireRole` 이 `X-User-Role` 헤더를 읽을 수 있다. 열린 경로(로그인, 가입, 상품 조회)는 그대로 통과시킨다 |
| 0 | `RequestIdFilter` | 전역 | 경로 필터와 서비스 호출보다 먼저 `X-Request-Id` 를 정해야 뒤의 필터와 서비스가 같은 값을 본다 |
| 1, 2 … | `AddRequestHeader`, `Logging`, `RequireRole` 등 | 경로에 적은 필터 | 설정 파일에 적은 순서대로 매겨진다 |

실제 값은 `GET /actuator/gateway/globalfilters` 로 확인한다.

## 인증과 인가를 두는 자리
| 하는 일 | 자리 | 실패하면 |
|---|---|---|
| 토큰 검증(인증) | `JwtAuthenticationFilter`. 통과하면 `X-User-Id`, `X-User-Role` 헤더를 붙여 넘긴다 | 401, 본문 없음 |
| 경로 단위 인가 | 경로의 `RequireRole=역할` (`product-admin-route`: `POST /products/**` 는 `ADMIN` 만. `product-route` 보다 위에 둔다) | 403, 본문 없음 |
| 업무 규칙 인가 | 데이터를 가진 서비스 (주문 서비스의 "본인 주문만 조회", 상품 서비스의 "자기 상점에만 상품 등록") | 403, 서비스의 오류 본문 |

서명 키 `jwt.secret` 은 설정 저장소의 `application.yml` 한 곳에만 있다. 토큰을 발급하는 쪽(`member-service`)과 같은 값을 받는다.

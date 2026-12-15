# msa-shop-config (설정 저장소의 완성본)

이 폴더는 Git 저장소가 아니다. 설정 저장소는 실습 저장소 밖(`~/msa-shop-config`)에 따로 만든다.
이 폴더의 파일로 설정 저장소를 한 번에 만들려면 작업 공간 최상위에서 `.\scripts\init-config-repo.ps1` (macOS·Linux 는 `./scripts/init-config-repo.sh`) 을 실행한다. 이미 있는 저장소는 덮어쓰지 않는다.

| 파일 | 받는 서비스 | 내용 | 비밀 값 |
|---|---|---|---|
| `application.yml` | 모든 서비스 | 서명 키, 토큰 만료 시간, Eureka 주소(`${EUREKA_URL:http://localhost:8761/eureka/}`. Day 16 부터 자리표시자다), RabbitMQ 접속 정보, 추적(표본 비율 `management.tracing.sampling.probability: 1.0`, Zipkin 주소), Kafka 로 추적 잇기(`spring.kafka.template`·`listener` 의 `observation-enabled`), 지표의 이름표(`application`)와 응답 시간 히스토그램, 콘솔 로그 형식(`logging.structured.format.console: ecs`) | `jwt.secret`, `spring.rabbitmq.password` |
| `order-service.yml` | 주문 서비스 | 주문 수량 한도(`order.max-quantity`), DB 접속 정보, 요청 처리 스레드 수(`server.tomcat.threads.max: 20`, 실습용), OpenFeign 시간 제한과 로그 수준, Kafka 설정, Resilience4j(`resilience4j.circuitbreaker`·`timelimiter`·`retry`·`bulkhead`. 이름 `payment`, `product`) | `spring.datasource.password` |
| `order-service-dev.yml` | 주문 서비스, `dev` 프로필 | 한도 100 | |
| `order-service-prod.yml` | 주문 서비스, `prod` 프로필 | 한도 10 | |
| `gateway-service.yml` | 게이트웨이 | 경로(`routes`). 회원은 `lb://member-service`, 상품과 상점은 `lb://product-service`, 주문은 `lb://order-service`, 결제는 `lb://payment-service` 로 간다. 주문 경로의 회로 차단기(`orderRoute`)와 그 숫자 | |
| `product-service.yml` | 상품 서비스 | DB 접속 정보, 포트, 재고 차감 지연(`shop.product.stock-delay-ms`), Kafka 주소와 소비자 그룹, 받는 쪽 역직렬화 | `spring.datasource.password` |
| `member-service.yml` | 회원 서비스 | DB 접속 정보, 포트, OpenFeign 시간 제한 | `spring.datasource.password` |
| `payment-service.yml` | 결제 서비스 | DB 접속 정보, Kafka(보내고 받는 설정), 포트, 실습용 장애 스위치(`shop.chaos.delay-ms`, `shop.chaos.error-rate`) | `spring.datasource.password` |
| `notification-service.yml` | 알림 서비스 | Kafka(받는 설정, 한 번에 읽는 건수 `max-poll-records: 50`), 포트, 실습용 지연 스위치(`shop.chaos.delay-ms`). DB 가 없다 | |

## 이 폴더의 비밀 값이 평문인 이유
암호문은 키마다 다르다. 내 키로 만든 암호문은 다른 사람의 설정 서버에서 풀리지 않는다. 그래서 이 폴더에는 평문을 두고, 설정 저장소를 만든 뒤 자기 키로 암호문을 만든다.
```
.\scripts\make-keystore.ps1 -Password <정한 비밀번호>      # 키 저장소가 없을 때
$env:KEYSTORE_PASSWORD="<정한 비밀번호>"                   # config-service 를 띄우는 터미널에서
cd config-service; .\gradlew.bat bootRun
.\scripts\encrypt-config-repo.ps1                         # 다른 터미널, 작업 공간 최상위에서
```
`encrypt-config-repo` 는 설정 저장소의 yml 에서 `password:`, `secret:` 줄의 평문을 `'{cipher}…'` 로 바꾸고 커밋한다.

값을 바꾼 뒤에는 커밋한다. 확인은 `localhost:8888/{서비스 이름}/{프로필}` 에서 한다.

## Actuator 를 여는 목록은 공통 파일에 없다
`management.endpoints.web.exposure.include` 는 서비스마다 따로 있다. 주문 서비스와 게이트웨이는 자기 `application.yml` 에, 나머지 넷은 이 저장소의 `<서비스>.yml` 에 있다. 공통 `application.yml` 에 적으면 주문 서비스와 게이트웨이의 목록을 덮어써서 이미 연 엔드포인트가 닫히고, 나머지 넷에서는 서비스 파일의 값이 이겨서 적용되지 않는다. Day 15 에 `prometheus` 를 여섯 곳에 하나씩 더했다.

## 포트
서비스 파일의 `server.port: 0` 은 그대로 둔다. Day 15 처럼 포트를 고정할 때는 띄울 때 인자로 준다(`--server.port=8081`, `scripts/run-fixed-port`). 명령줄 인자가 설정 서버의 값보다 먼저다.

## 컨테이너에서 쓰는 주소 (Day 16)
이 저장소의 주소는 전부 `localhost` 다. PC 에서 `bootRun` 으로 띄울 때의 값이다. 컨테이너에서는 파일을 고치지 않고 환경 변수로 바꾼다.

| 주소 | 이 저장소의 값 | 컨테이너에서 주는 환경 변수 | 방식 |
|---|---|---|---|
| DB | `spring.datasource.url: jdbc:mariadb://localhost:3306/<db>` | `SPRING_DATASOURCE_URL` | 설정 키와 같은 이름의 환경 변수가 설정 서버의 값을 이긴다 |
| Kafka | `spring.kafka.bootstrap-servers: localhost:9092` | `SPRING_KAFKA_BOOTSTRAPSERVERS` (`kafka:29092`) | 위와 같다 |
| RabbitMQ | `spring.rabbitmq.host: localhost` | `SPRING_RABBITMQ_HOST` | 위와 같다 |
| Zipkin | `management.tracing.export.zipkin.endpoint` | `MANAGEMENT_TRACING_EXPORT_ZIPKIN_ENDPOINT` | 위와 같다 |
| 포트 | `server.port: 0` | `SERVER_PORT` (`8080`) | 위와 같다 |
| Eureka | `defaultZone: ${EUREKA_URL:http://localhost:8761/eureka/}` | `EUREKA_URL` | 자리표시자. `defaultZone` 은 대소문자를 가리는 키라서 환경 변수 이름으로 만들 수 없다 |

- 자리표시자 `${이름:기본값}` 은 설정 서버가 아니라 **받는 서비스**가 푼다. 환경 변수 `EUREKA_URL` 이 없으면 기본값(`localhost`)이 쓰인다. 그래서 PC 에서 띄울 때는 아무것도 바꾸지 않아도 된다.
- 컨테이너의 설정 서버는 Git 저장소(`~/msa-shop-config`)가 아니라 **이 폴더**를 읽는다(`native` 프로필). Compose 는 이 폴더를 `/config-repo` 에 붙이고, 쿠버네티스는 이 폴더로 만든 ConfigMap(`k8s/base/config-repo.yaml`)을 붙인다. 이 폴더의 값은 평문이라 키 저장소가 필요 없다.
- 이 폴더의 yml 을 고쳤으면: Compose 는 서비스만 다시 띄우면 된다(설정 서버는 요청마다 파일을 읽는다). 쿠버네티스는 `scripts/k8s-config-repo` 로 ConfigMap 을 다시 만들고 서비스를 다시 띄운다.

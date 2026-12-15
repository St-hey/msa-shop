# 종합 과제 2 (Day 17): 배송 서비스를 붙인다

점수를 매기지 않는 과제입니다. Day 11~15 에서 배운 이벤트, 보상 처리, 회로 차단기, 지표를 새 서비스 하나에 직접 써 보고, 정한 것과 그 근거를 글로 남깁니다.
실습과 과제는 먼저 직접 합니다. 막히면 지난 날짜의 자기 코드를 먼저 보고, 옆 사람과 강사에게 묻습니다. 그래도 안 풀릴 때 AI의 도움을 받습니다.

## 진행
- 시간: 3~4교시 2시간. 권하는 배분은 ① 40분, ② 25분, ③ 25분, ④ 15분, ⑤ 15분입니다.
- 시작점: 오늘의 시작 폴더 `day17-start`. `delivery-service` 의 뼈대와 Compose 설정이 들어 있습니다. 2교시 실습을 한 그 폴더에서 그대로 합니다. 브랜치를 새로 만들지 않습니다. 실습 A 를 마치며 Application 을 지웠으므로(`docs/day17-argocd.md` 의 6번) 무엇을 고쳐도 클러스터는 바뀌지 않습니다.
- 내는 방법: 폴더를 그대로 냅니다(`build/`, `.gradle/` 폴더는 빼고 압축합니다). 강사가 다른 방법을 정하면 그것을 따릅니다. 과제를 하는 동안 커밋하거나 GitHub 에 올리지 않아도 됩니다.
- 5교시에 몇 명의 선택과 근거를 함께 봅니다. 수업 시간에 못 끝낸 부분은 미니 PJT-2 첫날 전까지 해 옵니다. 여기서 정한 것과 근거는 미니 PJT-2 설계서에 그대로 씁니다.
- 시간이 모자라 동작을 다 못 채웠다면 "어떻게 하려 했고 무엇이 걸렸는지"를 ⑤에 적습니다.

## 요구 사항
쇼핑몰에 배송이 붙는다. 배송 서비스(`delivery-service`)를 새로 추가한다.

| | 할 일 | 배운 날 |
|---|---|---|
| ① 이벤트 | 결제 완료 이벤트(`payment-completed`)를 받아 배송을 만든다. 같은 이벤트가 두 번 와도 한 번만 만든다 | Day 11, 13 |
| ② 보상 처리 | 배송할 수 없는 주소면 실패 이벤트를 낸다. 결제 취소와 주문 취소가 이어진다 | Day 13 |
| ③ 회로 차단기 | 주문 상세(`GET /orders/{orderId}`)가 배송 상태를 함께 보여 준다. 주문 서비스가 배송 서비스를 호출한다(동기). 배송 서비스가 느리거나 죽어도 주문 상세는 응답한다 | Day 14 |
| ④ 대시보드 | 배송 생성 수와 실패 수를 지표로 내고 Grafana 패널로 보인다 | Day 15 |
| ⑤ 근거 | 왜 이렇게 했는가, 무엇을 포기했는가를 이 파일 아래 "선택의 근거"에 적는다 | 17일 전부 |

## 미리 정해 둔 것
서로의 결과를 같은 요청으로 확인하려고 아래는 정해 두었습니다.

| 무엇 | 값 |
|---|---|
| 서비스 이름 | `delivery-service` (Eureka 에 등록되는 이름, 설정 저장소의 파일 이름 `delivery-service.yml`) |
| 포트 | 다른 서비스처럼 `server.port: 0`. 컨테이너에서는 8080. PC 에서 고정해 띄울 때는 8088 (`.\scripts\run-fixed-port.ps1 delivery`) |
| DB | `deliverydb`, 계정 `deliveries` / `deliveries1234`. 표는 직접 정한다 |
| 주문의 배송지 | 주문 요청 본문의 `address`(문자열, 없어도 된다). 주문 서비스가 저장하고 `order-created` 이벤트에 `address` 로 실어 보낸다. 시작 코드에 들어 있다 |
| 배송할 수 없는 주소 | 주소에 `배송불가` 라는 글자가 들어 있으면 배송할 수 없다. 주소가 없는 주문은 배송할 수 있는 것으로 본다 |
| 토픽 | 배송을 만들었으면 `delivery-started`, 만들지 못했으면 `delivery-failed`. 키는 주문 번호(`orderId`) |
| 이벤트 본문 | 직접 정한다. `eventId` 와 `orderId` 는 넣는다 |

## 직접 정할 것
구현 방법은 정해 주지 않습니다. 답은 하나가 아닙니다. 고른 것마다 얻는 것과 잃는 것이 있습니다.

| 정할 것 | 고를 수 있는 예 |
|---|---|
| ㉮ 배송 서비스가 배송지를 어떻게 아는가. `payment-completed` 에는 주소가 없다 | `order-created` 도 받아서 자기 DB 에 적어 둔다, 필요할 때 주문 서비스에 묻는다, 이벤트에 주소를 더 싣는다 |
| ㉯ 같은 이벤트가 두 번 왔는지 무엇으로 아는가 | 주문 번호로 이미 만든 배송을 찾는다, 처리한 이벤트 번호를 적어 둔다, DB 의 유일 조건에 맡긴다 |
| ㉰ `delivery-failed` 를 누가 받아 무엇부터 되돌리는가 | 주문 서비스가 받아 주문을 취소하고 그 소식으로 결제를 되돌린다, 결제 서비스와 주문 서비스가 각자 받는다 |
| ㉱ 이미 한 일 가운데 되돌릴 수 없는 것은 무엇이고 어떻게 다루는가 | 결제 완료 알림은 이미 나갔다 |
| ㉲ 배송 서비스에 묻지 못했을 때 배송 상태 자리에 무엇을 넣는가 | 빈 값, 확인 중, 마지막으로 알던 값 |
| ㉳ 지표의 이름과 이름표(tag) | 이름표로 무엇을 붙이고 무엇을 붙이지 않는가 |

## 시작 코드에 들어 있는 것
- `delivery-service/`: Gradle wrapper, `settings.gradle`, `build.gradle`(필요한 의존성이 모두 들어 있다), `Dockerfile`, `.dockerignore`, 시작 클래스, 빈 `application.yml`, 클래스 뼈대와 TODO. `common/` 의 장애 스위치(`shop.chaos.delay-ms`, `shop.chaos.error-rate`)와 `ObservationNoiseConfig` 는 완성본이다.
- 주문 서비스: `OrderRequest.address`, `Order.address`, `OrderCreatedEvent.address`. 주문 응답에도 `address` 가 나온다.
- `infra/compose.task2.yaml`: `delivery-service` 컨테이너와, 배송 서비스까지 긁어 가는 Prometheus 설정(`infra/prometheus/prometheus.task2.yml`).
- `infra/sql/day17-delivery.sql`: `deliverydb` 와 계정을 만든다.
- `scripts/task2`: Compose 파일 셋을 함께 주는 명령을 줄여 쓴다. `scripts/build-images` 와 `scripts/run-fixed-port` 는 `delivery` 를 안다.
- `requests.http` 의 "Day 17 종합 과제 2" 절.

## 환경: Compose 에서 한다
쿠버네티스의 파드는 내려 둡니다(`docs/day17-argocd.md` 의 6번). 함께 띄우면 메모리가 모자랍니다.
```
.\scripts\build-images.ps1                              # jar 와 이미지 아홉 개. delivery-service 폴더가 있으면 함께 만든다
.\scripts\task2.ps1 up -d --build --scale kafka-connect=0 --scale redis=0
.\scripts\run-sql.ps1 -File infra\sql\day17-delivery.sql   # 한 번만. deliverydb 를 만든다
.\scripts\task2.ps1 ps
```
- 컨테이너의 설정 서버는 Git 저장소가 아니라 **작업 공간의 `docs/msa-shop-config` 폴더**를 읽습니다(Day 16). 설정은 이 폴더에 적습니다. 파일을 고치면 설정 서버는 다음 요청부터 새 값을 줍니다. 서비스는 뜰 때 설정을 읽으므로 그 서비스를 다시 띄웁니다: `.\scripts\task2.ps1 restart order-service`
- 뼈대 상태의 `delivery-service` 는 뜨지 못하고 계속 다시 시작합니다. `application.yml` 과 설정 파일을 채우면 뜹니다.
- 코드를 고친 뒤: `.\scripts\build-images.ps1 delivery` (주문 서비스도 고쳤으면 `delivery order`), 이어서 `.\scripts\task2.ps1 up -d`. 이미지가 바뀐 컨테이너만 다시 만들어집니다.
- 로그: `.\scripts\task2.ps1 logs -f delivery-service`
- 이벤트를 받고 내는 부분까지는 PC 에서 바로 띄워 봐도 됩니다(`.\scripts\run-fixed-port.ps1 delivery`). Kafka(9092), MariaDB(3306), 설정 서버(8888), Eureka(8761)가 PC 로 열려 있습니다. 그때는 컨테이너의 배송 서비스를 멈춥니다(`.\scripts\task2.ps1 stop delivery-service`). 주문 서비스가 배송 서비스를 부르는 ③은 둘 다 컨테이너일 때 확인합니다.
- macOS·Linux 는 `.ps1` 대신 `.sh` 를 씁니다.

## 권하는 순서
작게 만들고 바로 확인합니다. 한꺼번에 만들고 마지막에 띄우면 어디서 틀렸는지 찾기 어렵습니다.
1. 배송 서비스를 띄운다. `application.yml`, `docs/msa-shop-config/delivery-service.yml`. Eureka 화면(`localhost:8761`)에 보이면 된다. 결제 서비스의 두 파일이 본보기다.
2. `payment-completed` 를 받아 로그만 찍는다. 주문을 넣고 로그를 본다.
3. 배송을 저장하고 `delivery-started` 를 남긴다. 같은 이벤트를 다시 넣어 본다(`requests.http` 의 안내).
4. 배송할 수 없는 주소로 주문한다. `delivery-failed` 를 남기고, 받는 쪽을 만든다.
5. 주문 상세에 배송 상태를 붙인다. 배송 서비스를 멈추고 조회한다.
6. 지표를 내고 패널을 그린다.
7. 근거를 적는다. 1~6 을 하면서 정한 것을 그때그때 한 줄씩 적어 두면 빠르다.

## 다 했는지 스스로 확인하는 목록
채점 기준이 아닙니다. `requests.http` 의 요청을 직접 실행해서 확인합니다.

- [ ] 이벤트: 주문하면 배송이 만들어진다. 같은 `payment-completed` 를 두 번 받아도 배송은 하나다
- [ ] 보상 처리: 주소에 `배송불가` 가 든 주문은 잠시 뒤 주문이 `CANCELLED`, 결제가 `REFUNDED` 가 된다. 줄었던 재고가 돌아온다
- [ ] 회로 차단기: 배송 서비스를 내려도(`.\scripts\task2.ps1 stop delivery-service`) 주문 상세가 대체 응답으로 돌아온다. 여러 번 조회하면 차단기가 열린다
- [ ] 대시보드: 배송 생성 수와 실패 수가 Grafana 패널에 보인다(`localhost:3000`)
- [ ] 선택의 근거: 고른 방식, 이유가 된 조건, 포기한 것을 아래에 적었다
- [ ] 다른 사람이 이 폴더를 받아 위 명령대로 띄우면 같은 결과를 본다

## 선택의 근거
아래 틀을 채웁니다. 항목마다 두세 문장이면 됩니다. "편해서", "배운 대로"가 아니라 조건과 대가로 씁니다. "포기한 것"에 "없음"이라고 쓰지 않습니다. 선택에는 항상 대가가 있습니다.

### ㉮ 배송지를 어떻게 아는가
- 고른 방식:
- 이유가 된 조건:
- 포기한 것:

### ㉯ 두 번 온 이벤트
- 고른 방식:
- 이유가 된 조건:
- 포기한 것:

### ㉰ 되돌리는 순서
- 누가 `delivery-failed` 를 받는가, 무엇이 먼저 취소되는가:
- 이유가 된 조건:
- 포기한 것:

### ㉱ 되돌릴 수 없는 것
- 무엇이 이미 일어났는가, 어떻게 다루는가:

### ㉲ 대체 응답
- 배송 상태 자리에 넣은 값:
- 이유가 된 조건:
- 포기한 것:

### ㉳ 지표
- 이름과 이름표:
- 붙이지 않은 이름표와 이유:

### 조건이 바뀌면
(어떤 조건이 달라지면 다른 방식을 고르겠는가. 하나만 골라 적는다)

### 실행과 확인
(띄우는 순서, 확인용 요청이 있는 곳, 패널의 질의)

### 못 끝낸 것
(시간 안에 못 한 부분, 어떻게 하려 했는지, 무엇이 걸렸는지)

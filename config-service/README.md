# config-service

설정 서버다. 포트 8888. 설정 저장소(`~/msa-shop-config`)의 값을 서비스에 내주고, `{cipher}` 로 시작하는 값은 풀어서 준다.
Bus 의 출발점이기도 하다. `POST /actuator/busrefresh` 한 번이 RabbitMQ 를 거쳐 모든 인스턴스에 닿는다.

## 띄우기 전에
| 필요한 것 | 어떻게 |
|---|---|
| RabbitMQ | `docker compose -f infra/compose.yaml up -d rabbitmq` |
| 키 저장소 파일 | `~/msa-shop-keys/config-service.p12`. 없으면 `.\scripts\make-keystore.ps1 -Password <비밀번호>` |
| 키 저장소 비밀번호 | 환경 변수 `KEYSTORE_PASSWORD`. PowerShell: `$env:KEYSTORE_PASSWORD="<비밀번호>"` |

## 암호화 키를 둔 곳과 이유
| 무엇을 | 어디에 | 이유 |
|---|---|---|
| 키 쌍(개인 키 포함) | 실습 저장소 밖의 키 저장소 파일 `~/msa-shop-keys/config-service.p12` | 저장소 폴더 안에 두면 실수로 커밋한다. 암호문과 키가 같은 저장소에 있으면 잠그지 않은 것과 같다 |
| 키 저장소 비밀번호 | 환경 변수 `KEYSTORE_PASSWORD` | 파일과 비밀번호를 서로 다른 곳에 둔다. 파일만 새어 나가서는 열 수 없다 |
| 암호문 | 설정 저장소의 yml (`'{cipher}…'`) | 저장소를 볼 수 있는 사람이 비밀 값을 알 수 없다. 누가 언제 바꿨는지는 그대로 남는다 |

## 포기한 것
- 키 저장소 파일을 서버까지 옮기는 절차와 접근 기록이 없다. 이 PC 에 들어올 수 있는 사람은 파일과 환경 변수를 모두 볼 수 있다.
- 키를 바꾸면 암호문을 전부 다시 만들어야 한다.
- 암호문으로 바꾸기 전의 평문은 설정 저장소의 이전 커밋에 남아 있다. 그 비밀번호들은 새것으로 바꿔야 한다.
- 설정 서버의 응답(`/order-service/default`)과 `/encrypt`, `/decrypt`, `busrefresh` 는 인증 없이 열려 있다. 운영에서는 내부 망에만 두고 인증을 건다.
- 이 프로젝트의 `application.yml` 에 있는 RabbitMQ 비밀번호는 평문이다. 설정 서버는 자기 설정을 설정 저장소에서 받지 않는다.
- DB 비밀번호는 `busrefresh` 로 바뀌지 않는다. 연결 풀은 시작할 때 한 번 만들어진다. 비밀번호를 바꾸는 날에는 서비스를 다시 띄운다.

## 컨테이너에서 띄울 때 (Day 16)
`application.yml` 이 문서 세 개로 나뉘어 있다.

| 문서 | 켜지는 때 | 내용 |
|---|---|---|
| 공통 | 항상 | 포트, 이름, RabbitMQ, Actuator |
| `on-profile: "!native"` | 프로필을 주지 않았을 때(PC 에서 `bootRun`) | Git 저장소 `~/msa-shop-config`, 키 저장소 `~/msa-shop-keys/config-service.p12`, `KEYSTORE_PASSWORD`. 어제까지와 같다 |
| `on-profile: native` | `SPRING_PROFILES_ACTIVE=native` (Compose, 쿠버네티스) | 폴더 `/config-repo` 의 yml 을 그대로 읽는다. Git 도 키 저장소도 쓰지 않는다 |

- 컨테이너에는 작업 공간의 `docs/msa-shop-config`(평문 완성본)를 `/config-repo` 로 붙인다. Compose 는 폴더를 붙이고(`infra/compose.apps.yaml`), 쿠버네티스는 ConfigMap `msa-shop-config` 를 붙인다(`k8s/base/config-repo.yaml`, `k8s/base/config-service.yaml`).
- 다른 폴더를 읽게 하려면 `CONFIG_REPO_LOCATION` 환경 변수를 준다(기본값 `file:/config-repo/`). PC 에서 `native` 로 띄워 보려면 `--spring.profiles.active=native --CONFIG_REPO_LOCATION=file:../docs/msa-shop-config/` 를 인자로 준다.
- 컨테이너의 설정 서버에는 키가 없다. `/encrypt`, `/decrypt` 가 동작하지 않고 `{cipher}` 값을 풀지 못한다. 암호문을 쓰려면 Git 저장소와 키 저장소 파일을 컨테이너에 붙이고 `KEYSTORE_PASSWORD` 를 줘야 한다. 실습에서는 하지 않는다. 쿠버네티스에서는 DB 계정을 Secret 으로 따로 넣는다(`k8s/base/shop-config.yaml`).
- RabbitMQ 주소는 `SPRING_RABBITMQ_HOST` 환경 변수로 바꾼다.

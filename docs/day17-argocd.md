# Day 17 실습: Argo CD 로 Git 을 따라가는 배포

어제 만든 `k8s/apps` 의 매니페스트를 그대로 씁니다. 새로 쓰는 파일은 `k8s/argocd/shop-app.yaml` 하나입니다.
Docker Desktop 의 Kubernetes 를 기준으로 썼습니다. 명령은 작업 공간 최상위(`day17-start` 폴더)에서 칩니다.

## 준비. 내 GitHub 저장소를 만든다 (실습 A-1 앞, 10분쯤)
Argo CD 는 Git 저장소를 따라갑니다. 지금까지 받은 `dayNN-start` 폴더는 Git 저장소가 아닙니다. 그래서 오늘만 `day17-start` 폴더를 자기 GitHub 저장소로 올립니다. 오늘 쓰는 Git 명령은 여기 적힌 것이 전부입니다. 그대로 따라 칩니다.

### 올리기 전에: 이 폴더에 든 비밀 값
공개 저장소는 누구나 봅니다. 이 폴더에는 비밀번호가 평문으로 적힌 파일이 있습니다.

| 파일 | 들어 있는 것 |
|---|---|
| `k8s/base/shop-config.yaml`, `k8s/base/config-repo.yaml`, `k8s/infra/mariadb.yaml`, `k8s/infra/rabbitmq.yaml` | DB 와 RabbitMQ 의 계정과 비밀번호, JWT 서명 키 |
| `docs/msa-shop-config/*.yml`, `infra/compose.yaml`, `infra/sql/`, `infra/mariadb/init/` | 같은 값 |
| `requests.http` | 실습용 회원 계정의 비밀번호 |

- 전부 **실습용으로 지어낸 값**입니다(`orders1234`, `shop1234` 같은 것). 내 PC 안(`localhost`)에서만 통합니다. 그래서 오늘은 그대로 올립니다. 실제 서비스라면 올리면 안 되는 파일입니다. 이 이야기는 실습 뒤 "주의점"에서 다시 합니다.
- **실제로 쓰는 비밀번호, GitHub 토큰, 회사 정보는 이 폴더의 어떤 파일에도 적지 않습니다.** 실습하면서 값을 자기가 실제로 쓰는 비밀번호로 바꿔 적었다면 올리기 전에 되돌립니다.
- 키 저장소(`~/msa-shop-keys`)와 PC 의 설정 저장소(`~/msa-shop-config`)는 이 폴더 밖에 있어서 올라가지 않습니다. `.gitignore` 는 키 저장소 파일(`*.p12`, `*.jks`)과 `.env` 가 이 폴더에 들어와도 올라가지 않게 막습니다.
- 한 번 올린 것은 나중에 지워도 기록에 남습니다. 실제 값을 올렸다면 파일을 지우는 것으로 끝내지 말고 그 비밀번호나 토큰을 바꿉니다.

### 순서
1. Git 을 확인합니다. 이름과 메일이 비어 있으면 넣습니다(커밋에 적히는 값입니다).
```
git --version
git config --global user.name
git config --global user.email
git config --global user.name "<이름>"          # 비어 있을 때만
git config --global user.email "<메일>"         # 비어 있을 때만
```
2. GitHub 에 로그인해 **빈 저장소**를 만듭니다. 오른쪽 위 `+` → New repository.
   - Repository name: `msa-shop`
   - **Public** 을 고릅니다. 비공개(Private)로 만들면 Argo CD 에 저장소를 읽을 인증 정보(토큰)를 따로 넣어야 합니다(3번의 "비공개 저장소일 때").
   - "Add a README file" 은 켜지 않습니다. `.gitignore` 와 license 도 고르지 않습니다. 무엇이든 넣으면 4번의 올리기가 거절됩니다.
   - 만든 뒤 화면에 보이는 주소(`https://github.com/<내 계정>/msa-shop.git`)를 복사해 둡니다.
3. `day17-start` 폴더를 Git 저장소로 만들고 첫 커밋을 합니다.
```
git init
git add .
git status                           # 올라갈 파일을 본다
git commit -m "Day 17 시작 코드"
git branch -M main                   # 브랜치 이름을 main 으로 맞춘다
```
   - `git status` 의 목록에 `build/`, `.gradle/`, `.idea/` 가 보이면 안 됩니다. `.gitignore` 가 막고 있습니다. 보이면 `.gitignore` 파일이 폴더 최상위에 있는지 봅니다.
   - `LF will be replaced by CRLF` 는 경고입니다. 그대로 진행합니다.
4. GitHub 저장소를 `origin` 이라는 이름으로 붙이고 올립니다.
```
git remote add origin https://github.com/<내 계정>/msa-shop.git
git push -u origin main
```
   - 처음 올릴 때 브라우저 로그인 창이 뜹니다(Git 과 함께 설치된 Git Credential Manager). GitHub 계정으로 로그인하면 올라갑니다. 다음부터는 묻지 않습니다.
5. Argo CD 가 따라갈 브랜치 `deploy` 를 만들어 올립니다. 오늘 실습의 커밋은 모두 이 브랜치에 합니다.
```
git switch -c deploy
git push -u origin deploy
```
6. GitHub 화면에서 브랜치를 `deploy` 로 바꾸고 `k8s/apps/order-service.yaml` 이 보이는지 확인합니다.

### 올리기에서 막히면
| 증상 | 할 일 |
|---|---|
| `git init` 이 `Reinitialized existing Git repository` 라고 답한다 | 이 폴더는 이미 저장소다. `git remote -v` 로 붙어 있는 주소를 보고 4번부터 이어서 한다 |
| `Author identity unknown` | 1번의 이름과 메일을 넣고 `git commit` 을 다시 한다 |
| 로그인 창이 뜨지 않고 터미널이 `Username for 'https://github.com'` 을 묻는다 | Username 에 GitHub 계정 이름, Password 에 **개인 액세스 토큰**을 넣는다. GitHub 로그인 비밀번호는 통하지 않는다. 토큰은 GitHub 의 Settings → Developer settings → Personal access tokens → Fine-grained tokens 에서 만든다. 저장소는 `msa-shop` 하나, 권한은 Contents 의 Read and write, 만료일은 짧게 잡는다 |
| `Authentication failed`, `403`, `Permission denied` | PC 에 다른 GitHub 계정이 저장돼 있다. Windows 는 제어판 → 자격 증명 관리자 → Windows 자격 증명에서 `git:https://github.com` 을 지우고 다시 올린다. 저장소 주소의 계정 이름도 본다(`git remote -v`) |
| `remote origin already exists` | `git remote set-url origin <저장소 주소>` |
| `rejected`, `fetch first` | 저장소를 만들 때 README 를 넣었다. GitHub 에서 그 저장소를 지우고(Settings 맨 아래 Delete this repository) 빈 저장소로 다시 만든다 |
| `src refspec main does not match any` | 커밋이 없거나 브랜치 이름이 `main` 이 아니다. `git status` 를 보고 3번의 `git commit`, `git branch -M main` 을 다시 한다 |
| GitHub 에 접속되지 않는다 | 강의장 네트워크 문제일 수 있다. 강사에게 알린다 |

토큰은 파일에 적지 않습니다. 저장소에 올리지 않습니다. 수업이 끝나면 GitHub 에서 토큰을 지웁니다.

## 0. 시작하기 전에
| 확인 | 명령 | 기대하는 결과 |
|---|---|---|
| 클러스터 | `kubectl config use-context docker-desktop` 뒤 `kubectl get nodes` | `docker-desktop` 이 `Ready` |
| Compose 는 내려 둔다 | `docker compose -f infra/compose.yaml -f infra/compose.apps.yaml ps` | 아무것도 없다. 있으면 `… down` |
| 이미지 | `docker images "msa-shop/*"` | 여덟 개가 `1.0.0` 으로 보인다. 없으면 `.\scripts\build-images.ps1` |
| 어제의 파드 | `kubectl get pods -n shop` | 열한 개가 `1/1` |

- 어제 수업 끝에 파드를 내려 두었다면 다시 올립니다: `kubectl scale deployment --all --replicas=1 -n shop`. 전부 `1/1` 이 될 때까지 2~3분 기다립니다.
- 어제 쿠버네티스 실습을 끝내지 못했다면 처음부터 올립니다.
```
kubectl create namespace shop
kubectl apply -n shop -f k8s/infra -f k8s/base
kubectl apply -n shop -f k8s/apps
```
- "파일과 실제가 어긋난 상태"를 만들어 둡니다. 어제 실습 B 처럼 주문 서비스를 명령으로 늘립니다. 파일(`k8s/apps/order-service.yaml`)에는 `replicas: 1` 이라고 적혀 있습니다.
```
kubectl scale deployment order-service --replicas=3 -n shop
```

## 1. Argo CD 를 설치한다
버전을 적어서 설치합니다. 주소의 `v3.6.6` 자리가 버전입니다. `stable` 이라고 적으면 설치하는 날마다 다른 버전이 깔립니다.
```
kubectl create namespace argocd
kubectl apply -n argocd --server-side --force-conflicts -f https://raw.githubusercontent.com/argoproj/argo-cd/v3.6.6/manifests/install.yaml
kubectl get pods -n argocd -w
```
- `--server-side` 가 없으면 오류가 납니다. 설치 매니페스트 안의 자원 정의 하나가 너무 커서 보통의 `apply` 가 남기는 기록(애너테이션)의 크기 한도를 넘습니다.
- 파드 일곱 개가 `Running`, `1/1` 이 되면 `Ctrl+C` 로 빠져나옵니다. 이미지를 내려받느라 2~3분 걸립니다.

| 파드 | 하는 일 |
|---|---|
| `argocd-server` | 화면과 API |
| `argocd-repo-server` | Git 저장소를 내려받아 매니페스트를 읽는다 |
| `argocd-application-controller` | Git 과 클러스터를 견주고 맞춘다 |
| `argocd-redis` | 위 셋이 쓰는 캐시 |
| `argocd-dex-server`, `argocd-applicationset-controller`, `argocd-notifications-controller` | 회사 계정 로그인, 애플리케이션 여러 개 만들기, 알림. 오늘은 쓰지 않는다 |

## 2. 화면에 들어간다
터미널을 하나 더 열어 포트 전달을 켜 둡니다. 이 터미널을 닫으면 화면도 닫힙니다.
```
kubectl port-forward svc/argocd-server -n argocd 8443:443
```
초기 비밀번호는 클러스터의 Secret `argocd-initial-admin-secret` 에 들어 있습니다. base64 로 적혀 있어서 풀어서 읽습니다.

PowerShell
```
$b64 = kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}"
[Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($b64))
```
macOS·Linux·Git Bash
```
kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}" | base64 -d; echo
```
브라우저로 `https://localhost:8443` 을 엽니다. 인증서 경고가 나오면 "고급" → "계속 진행"을 누릅니다(Argo CD 가 스스로 만든 인증서라서 그렇습니다). 계정은 `admin`, 비밀번호는 위에서 읽은 값입니다.

## 3. 저장소를 확인한다
Argo CD 는 클러스터 안에서 Git 저장소를 내려받습니다. **내 PC 에만 있는 커밋과 아직 커밋하지 않은 파일은 보지 못합니다.** GitHub 에 올라간 것만 봅니다. 저장소는 맨 위 "준비"에서 만들었습니다. 아직이면 지금 합니다.

```
git status                       # 커밋하지 않은 것이 있으면 먼저 커밋한다
git branch --show-current        # deploy 여야 한다. 아니면 git switch deploy
git push origin deploy           # 이미 올렸다면 Everything up-to-date
```
GitHub 화면에서 `deploy` 브랜치를 고르고 `k8s/apps/order-service.yaml` 이 그 경로에 보이는지 확인합니다.

### 저장소가 공개인가, 비공개인가
| 저장소 | 할 일 |
|---|---|
| 공개(Public). "준비"대로 만들었다면 이쪽이다 | 없다. 주소만 적으면 Argo CD 가 읽는다 |
| 비공개(Private) | Argo CD 에 읽을 권한을 먼저 준다 (아래) |

비공개 저장소일 때.
1. GitHub 에서 개인 액세스 토큰을 만듭니다. Settings → Developer settings → Personal access tokens → Fine-grained tokens. 저장소는 `msa-shop` 하나만 고르고, 권한은 Contents 의 Read-only 만 줍니다. 만료일은 짧게 잡습니다.
2. Argo CD 화면의 Settings → Repositories → CONNECT REPO 를 누릅니다. 연결 방법은 HTTPS, Type 은 `git`, Project 는 `default`, Repository URL 은 저장소 주소, Username 은 GitHub 계정, Password 는 방금 만든 토큰입니다.
3. CONNECT 를 누르고 목록의 CONNECTION STATUS 가 `Successful` 인지 봅니다.

토큰은 파일에 적지 않습니다. 저장소에 올리지 않습니다. 수업이 끝나면 GitHub 에서 토큰을 지웁니다. 올릴 때 쓴 토큰(Read and write)을 여기에 다시 쓰지 않고, 읽기 전용 토큰을 따로 만듭니다.

### 이미지는 어디서 오는가
Argo CD 는 이미지를 다루지 않습니다. 매니페스트를 클러스터에 적용할 뿐이고, 이미지는 어제처럼 쿠버네티스가 가져옵니다. 우리 이미지(`msa-shop/order-service:1.0.0`)는 내 PC 의 Docker 에만 있고, Docker Desktop 의 쿠버네티스는 그것을 바로 씁니다. 그래서 오늘 Git 에서 바꿀 수 있는 것은 복제 수, 환경 변수, 자원 같은 매니페스트의 값과 **PC 에 이미 만들어 둔** 이미지 꼬리표입니다. PC 에 없는 꼬리표를 적으면 파드가 `ImagePullBackOff` 에 머뭅니다.

## 4. Application 을 쓴다
`k8s/argocd/shop-app.yaml` 을 엽니다. Argo CD 에게 "어느 저장소의 어느 폴더를 어느 클러스터의 어느 네임스페이스에 맞출 것인가"를 알려 주는 파일입니다.

| 칸 | 값 | 뜻 |
|---|---|---|
| `metadata.namespace` | `argocd` | Application 자체는 Argo CD 가 설치된 네임스페이스에 만든다. `shop` 이 아니다 |
| `spec.project` | `default` | Argo CD 안의 묶음. 설치하면 `default` 가 하나 있다 |
| `spec.source.repoURL` | 내 저장소 주소 | 각자 다르다. "준비" 4번에서 `git remote add` 에 적은 주소다(`git remote -v` 로 본다) |
| `spec.source.targetRevision` | `deploy` | 브랜치 이름 |
| `spec.source.path` | `k8s/apps` | 저장소 안의 폴더. 하위 폴더는 보지 않는다 |
| `spec.destination.server` | `https://kubernetes.default.svc` | Argo CD 가 설치된 바로 이 클러스터 |
| `spec.destination.namespace` | `shop` | 매니페스트에 네임스페이스가 없으면 여기에 만든다 |
| `spec.syncPolicy.automated` | | 적으면 Git 이 바뀔 때 사람이 누르지 않아도 맞춘다 |
| `…automated.prune` | `true` | Git 에서 지운 것을 클러스터에서도 지운다. 기본값은 꺼짐 |
| `…automated.selfHeal` | `true` | 클러스터를 직접 바꾸면 Git 에 적힌 대로 되돌린다. 기본값은 꺼짐 |

다 썼으면 적용합니다. 이 파일은 사람이 한 번 적용합니다.
```
kubectl apply -f k8s/argocd/shop-app.yaml
kubectl get applications -n argocd
```
- `SYNC STATUS` 가 `Synced`, `HEALTH STATUS` 가 `Healthy` 가 되면 됩니다. 화면의 Applications 에도 `shop` 카드가 보입니다.
- 카드를 누르면 디플로이먼트 아래에 파드가 달린 그림이 나옵니다. 어제 손으로 올린 것들입니다. 같은 이름의 자원을 Argo CD 가 맡았습니다.
- `kubectl get pods -n shop` 을 봅니다. 3개로 늘려 둔 주문 파드가 1개가 됩니다. 파일에 1개라고 적혀 있기 때문입니다.

### Argo CD 에 맡긴 것과 맡기지 않은 것
| 폴더 | 누가 적용하는가 | 이유 |
|---|---|---|
| `k8s/apps` (서비스 다섯 개) | Argo CD | 자주 바뀌는 것, 잘못돼도 다시 뜨면 되는 것 |
| `k8s/base` (설정 서버, 서비스 탐색, 게이트웨이, 공통 ConfigMap, Secret) | 사람 (`kubectl apply`) | Secret 이 평문으로 들어 있다. 설정 저장소를 담은 ConfigMap 은 스크립트가 만든다 |
| `k8s/infra` (MariaDB, Kafka, RabbitMQ) | 사람 | 데이터를 파드 안에 둔다. 다시 뜨면 데이터가 사라진다. `prune` 이 잘못 지우면 안 되는 것 |
| `k8s/argocd` (이 Application) | 사람 | Argo CD 에게 일을 시키는 파일이다 |

## 5. Git 에서 복제 수를 바꾼다
이제부터 `kubectl apply` 를 치지 않습니다.
1. `k8s/apps/order-service.yaml` 의 `replicas` 를 `1` 에서 `3` 으로 고칩니다.
2. 커밋하고 올립니다.
```
git add k8s/apps/order-service.yaml
git commit -m "주문 서비스를 3개로 늘린다"
git push origin deploy
```
3. Argo CD 화면을 봅니다. Argo CD 는 2~3분마다 저장소를 확인합니다. 기다리기 싫으면 `shop` 화면의 REFRESH 를 누릅니다. 잠깐 `OutOfSync` 가 됐다가 파드 두 개가 더 생기고 `Synced` 로 돌아옵니다.
4. 명령으로 직접 줄여 봅니다. 몇 초 뒤 다시 3개가 됩니다.
```
kubectl scale deployment order-service --replicas=1 -n shop
kubectl get pods -n shop -l app=order-service -w
```
5. 되돌립니다. 클러스터가 아니라 Git 을 되돌립니다.
```
git revert HEAD --no-edit
git push origin deploy
```
6. 화면의 HISTORY AND ROLLBACK 을 엽니다. 언제 어느 커밋으로 맞췄는지가 줄마다 남아 있습니다.

완료 기준: 올리기만 했는데 주문 파드가 3개가 된다. 명령으로 1개로 줄여도 곧 3개로 돌아온다. `revert` 를 올리면 다시 1개가 된다.

## 6. 실습을 마치면 (종합 과제를 시작하기 전에)
종합 과제는 Compose 에서 합니다. 쿠버네티스의 파드를 내려 메모리를 비웁니다. **순서가 중요합니다.** Application 을 먼저 지우지 않으면 `selfHeal` 이 내린 파드를 다시 올립니다.
```
kubectl delete application shop -n argocd
kubectl scale deployment --all --replicas=0 -n shop
kubectl scale deployment,statefulset --all --replicas=0 -n argocd
```
- Application 을 지워도 `shop` 의 디플로이먼트와 파드는 남습니다. Argo CD 가 손을 뗄 뿐입니다.
- 포트 전달을 켜 둔 터미널도 닫습니다.
- 다시 해 보려면: `kubectl scale deployment,statefulset --all --replicas=1 -n argocd`, `kubectl scale deployment --all --replicas=1 -n shop`, `kubectl apply -f k8s/argocd/shop-app.yaml`.
- 전부 지우려면: `kubectl delete namespace argocd`.
- 종합 과제는 같은 `day17-start` 폴더에서 이어서 합니다. 브랜치를 바꾸거나 새로 만들지 않습니다. Application 을 지웠으므로 이제 무엇을 고쳐도 클러스터는 바뀌지 않습니다.
- GitHub 저장소는 수업이 끝나면 지우거나(Settings 맨 아래 Delete this repository) 비공개로 바꿔도 됩니다. 미니 PJT-2 에서 이어 쓰려면 남겨 둡니다.

## 메모리가 모자랄 때
Argo CD 는 파드 일곱 개로 1GB 가까이 씁니다. 어제의 파드 열한 개에 더해집니다. Docker Desktop 에 준 메모리 8GB(PC 16GB)를 기준으로, 어림으로 어제의 파드가 5.4GB, Argo CD 를 더하면 6.1~6.4GB, 주문을 3개로 늘리면 7GB 를 조금 넘습니다. 재어 본 값이 아니라 더해 본 값입니다.
- 오늘 쓰지 않는 셋을 내립니다. 화면과 동기화는 그대로 됩니다. PC 메모리가 16GB 이하이면 1번 설치가 끝나자마자 내려 두고 시작합니다.
```
kubectl scale deployment argocd-dex-server argocd-applicationset-controller argocd-notifications-controller --replicas=0 -n argocd
```
- 5단계에서 주문 서비스를 3개가 아니라 2개로 늘립니다.
- 결제와 알림을 빼려면 **명령이 아니라 Git 에서** 뺍니다. `kubectl scale … --replicas=0` 은 `selfHeal` 이 되돌립니다. `k8s/apps/payment-service.yaml` 과 `notification-service.yaml` 의 `replicas` 를 `0` 으로 고쳐 `deploy` 브랜치에 올립니다.

## 막혔을 때
Git 에 올리는 데서 막혔으면 맨 위 "준비"의 "올리기에서 막히면"을 봅니다.

| 증상 | 볼 곳 |
|---|---|
| `kubectl apply` 가 `metadata.annotations: Too long` 으로 실패한다 | `--server-side --force-conflicts` 를 빠뜨렸다 |
| 화면에 `shop` 카드가 없다 | Application 을 `argocd` 가 아닌 네임스페이스에 만들었다. `kubectl get applications -A` |
| 카드에 `ComparisonError`, `repository not found`, `authentication required` | 저장소 주소가 틀렸거나 비공개 저장소다. 3단계의 표 |
| `app path does not exist` | `deploy` 브랜치를 올리지 않았거나 `path` 가 저장소 안의 경로와 다르다. GitHub 화면에서 `deploy` 브랜치의 맨 위에 `k8s` 폴더가 보여야 한다 |
| `OutOfSync` 인 채로 바뀌지 않는다 | `syncPolicy.automated` 가 빠졌다. 들여쓰기를 본다 |
| `Synced` 인데 `Progressing` 이 오래 간다 | 파드가 준비되지 않았다. `kubectl get pods -n shop`. 설정 서버와 DB 가 떠 있는지 본다 |
| `Degraded` | 파드가 뜨지 못한다. `ImagePullBackOff` 면 이미지 꼬리표가 PC 에 없는 것이다 |
| 올렸는데 바뀌지 않는다 | `deploy` 가 아닌 브랜치에 올렸다. 또는 아직 확인 주기가 오지 않았다. REFRESH 를 누른다 |
| HISTORY AND ROLLBACK 의 Rollback 이 눌리지 않는다 | 자동 동기화를 켠 애플리케이션은 화면에서 되돌릴 수 없다. `git revert` 로 되돌린다 |
| `localhost:8443` 이 열리지 않는다 | 포트 전달 터미널이 닫혔다. 주소가 `http` 가 아니라 `https` 인지 본다 |

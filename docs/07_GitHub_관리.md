# GitHub 으로 관리하기 — 새 판 저장소 `pyxisumo-app`

새 판(Java + TypeScript, `C:\dev\pyxisumo`)을 GitHub 의 **비공개** 저장소 `pyxisumo-app` 에 올려 관리하는 순서입니다.
新しい版を GitHub の**非公開**リポジトリ `pyxisumo-app` で管理する手順です。

| 저장소 / リポジトリ | 내용 | 공개 |
|---|---|---|
| `PyxiSUMO-code` | 지금 운영 중인 파이썬판 코드 (그대로 둠) | 비공개 |
| `PyxiSUMO` | 지금 공개 사이트 (GitHub Pages, 그대로 둠) | 공개 |
| **`pyxisumo-app`** | **새 판 — 이 문서** | **비공개** |

> GitHub 는 저장소 이름의 대소문자를 구별하지 않아서, 이미 있는 `PyxiSUMO` 와 같은 `pyxisumo` 라는 이름은 쓸 수 없습니다. 그래서 `pyxisumo-app` 입니다. 내 PC 의 폴더 이름은 그대로 `C:\dev\pyxisumo` 입니다.

---

## 0. 처음 한 번만 — 준비

### 0-1. GitHub 계정 보안
1. <https://github.com/settings/security> → **Two-factor authentication** 이 켜져 있는지 확인 (꺼져 있으면 켭니다).
2. <https://github.com/settings/emails> → **Keep my email addresses private** 를 켜고, 아래에 나오는 `숫자+아이디@users.noreply.github.com` 주소를 복사해 둡니다. 커밋 기록에 진짜 메일 주소 대신 이것이 남습니다.

### 0-2. 내 PC 의 Git 이름 설정
`cmd` 에서 (이미 해 두셨으면 건너뜀):
```
git config --global user.name "JO"
git config --global user.email "복사해둔-noreply-주소"
git config --global init.defaultBranch main
```
**확인**: `git config --global --list` 에 위 세 줄이 보임.

### 0-3. 올리기 전 정리
1. `C:\dev\pyxisumo` 에서 이름이 깨진 두 파일 **`L1_DB耳쒓린.bat`, `L6_誘몃━蹂닿린.bat`** 을 지웁니다 (올바른 이름의 파일과 내용이 같은 복사본).
2. 올라가면 **안 되는** 것들은 `.gitignore` 가 알아서 뺍니다. 그래도 첫 커밋 때 목록에서 눈으로 한 번 확인합니다.

| 올리지 않는 것 | 이유 |
|---|---|
| `.env` | 내 PC DB 접속 정보 |
| `web\node_modules` | 내려받은 부품 (L4 로 다시 만듦) |
| `web\data`, `web\out`, `web\check-out` | Java·빌드가 만드는 것 |
| `build`, `app\build`, `core\build`, `.gradle` | Gradle 이 만드는 것 |
| `.idea` | IntelliJ 개인 설정 |

---

## 1. 처음 올리기 (IntelliJ)

1. IntelliJ 에서 `C:\dev\pyxisumo` 를 엽니다.
2. **GitHub 계정 연결**: File → Settings → Version Control → **GitHub** → `+` → **Log In via GitHub…** → 브라우저에서 **Authorize** → IntelliJ 로 돌아오면 계정이 보임.
3. 메뉴 **VCS → Share Project on GitHub** (없으면 **Git → GitHub → Share Project on GitHub**)
   - Repository name: **`pyxisumo-app`**
   - **Private 체크** ← 꼭
   - Remote: `origin`, Description: `PyxiSUMO 새 판 (Java + TypeScript)` → **Share**
4. **Add Files For Initial Commit** 창이 뜹니다.
   - 0-3 표의 것이 목록에 **없는지** 확인합니다 (있으면 체크를 풉니다).
   - Commit Message: `첫 커밋: Java + TypeScript 새 판` → **Add**
5. 오른쪽 아래에 "Successfully shared project on GitHub" 가 뜨면 끝.

**확인** (브라우저 `https://github.com/<아이디>/pyxisumo-app`)
- 이름 옆에 **Private**
- `app`, `core`, `web`, `server`, `docs`, `docker`, `.github` 폴더가 보임
- `.env`, `web/node_modules`, `web/data`, `web/out` 이 **없음**

<details>
<summary>IntelliJ 대신 명령으로 하고 싶을 때 / コマンドで行う場合</summary>

1. <https://github.com/new> → Repository name `pyxisumo-app`, **Private**, README·.gitignore·license 는 **추가하지 않음** → Create repository
2. `cmd`:
```
cd /d C:\dev\pyxisumo
git init -b main
git add .
git status
```
3. `git status` 목록에 0-3 표의 것이 없는지 확인한 뒤:
```
git commit -m "첫 커밋: Java + TypeScript 새 판"
git remote add origin https://github.com/<아이디>/pyxisumo-app.git
git push -u origin main
```
(처음 push 때 브라우저 로그인 창이 뜹니다)
</details>

---

## 2. 평소 흐름 — 고치고, 기록하고, 올리기

### 백엔드 (IntelliJ)
1. 코드를 고칩니다.
2. **`Ctrl + K`** (Commit) → 왼쪽에 바뀐 파일 목록 → 메시지 입력 (한국어 괜찮음)
3. **Commit and Push** → Push
   - 먼저 기록만 하고 나중에 올릴 때: Commit → 나중에 **`Ctrl + Shift + K`** (Push)
4. 다른 곳(VS Code·GitHub 화면)에서도 고쳤다면 시작 전에 **`Ctrl + T`** (Update Project = 받아오기).

### 프론트엔드 (VS Code, `web` 폴더를 연 상태)
1. 왼쪽 **소스 제어** (`Ctrl + Shift + G`)
   - 처음 한 번 "상위 폴더에서 Git 저장소를 찾았습니다. 열까요?" 가 뜨면 **예(Always)**. 저장소의 뿌리는 `C:\dev\pyxisumo` 이기 때문입니다.
2. 바뀐 파일 옆 `+` (Stage) → 위 칸에 메시지 → **커밋** → **변경 내용 동기화(Sync Changes)**

### 지킬 것
- **같은 파일을 IntelliJ 와 VS Code 에서 동시에 고치지 않기.**
- 커밋 전에 `.env`·비밀번호·토큰이 목록에 없는지 보기.
- 만약 비밀값을 올려 버렸다면: 기록을 지우는 것만으로는 부족합니다. **그 비밀번호·토큰을 바로 새로 바꿉니다** (Supabase·Cloudflare 화면에서).

### 되돌리고 싶을 때 (IntelliJ)
- 파일 하나: 파일 오른쪽 클릭 → **Git → Rollback** (아직 커밋 전) / **Git → Show History** → 옛 판 선택 → **Get**
- 커밋 하나를 취소: 아래 **Git** 창 → **Log** → 그 커밋 오른쪽 클릭 → **Revert Commit**

---

## 3. 빌드·테스트를 GitHub 에서 돌리기 (원할 때만)

`.github/workflows/build.yml` 이 들어 있습니다. **자동으로는 돌지 않고, 누를 때만** 돕니다 (파이썬판과 무료 실행 시간을 나눠 쓰기 때문).

1. 브라우저 `https://github.com/<아이디>/pyxisumo-app` → 위쪽 **Actions** 탭
2. 왼쪽 **빌드·테스트 (Build & Test)** → 오른쪽 **Run workflow** → Branch `main` → **Run workflow**
3. 몇 분 뒤
   - 초록 체크: Java 빌드·테스트와 화면 형식 검사 모두 통과
   - 빨간 X: 눌러서 빨간 단계를 열면 오류가 보입니다. Java 테스트 결과는 아래 **Artifacts → test-reports** 에서 받을 수 있습니다.

- 이 검사는 DB·비밀값을 쓰지 않습니다 (Settings → Secrets 설정 필요 없음).
- 무료 시간 사용량: GitHub 오른쪽 위 사진 → **Settings → Billing and licensing** 에서 볼 수 있습니다.

---

## 4. 미니 PC 와 이어지는 방식

```
[내 PC]  고치기 → Commit → Push ──▶ [GitHub pyxisumo-app (비공개)]
                                            │ 읽기 전용 열쇠(Deploy key)로 받아 감
                                            ▼
                                   [미니 PC] update.sh → 빌드 → 사이트 공개
```

- 미니 PC 는 **읽기 전용 배포 열쇠**로만 받아 갑니다. 미니 PC 에서 GitHub 로 올릴 수는 없습니다 (docs\05 7장).
- 새 코드를 사이트에 반영할 때: 미니 PC 에서 `sudo -u pyxisumo bash /opt/pyxisumo/app/server/update.sh`

---

## 5. (선택) 큰 변경은 가지(branch)로

평소에는 `main` 하나로 충분합니다. 예측 엔진 옮기기처럼 며칠 걸리는 일은:
1. IntelliJ 오른쪽 아래 `main` → **New Branch** → 예 `predict-java`
2. 그 가지에서 고치고 Commit·Push
3. GitHub 화면 → **Compare & pull request** → 바뀐 것 확인 → **Merge pull request**
4. IntelliJ 오른쪽 아래 → `main` → **Checkout** → `Ctrl + T` (받아오기)

이렇게 하면 미니 PC(= `main`)는 다 끝난 코드만 받습니다.

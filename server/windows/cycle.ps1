# PyxiSUMO 자동 갱신 — Windows 작업 스케줄러가 부른다 (노트북 · Windows 미니 PC 공통)
# PyxiSUMO 自動更新 — Windows タスクスケジューラが呼ぶ（ノート PC・Windows ミニ PC 共通）
#
#   cycle.ps1 tick     10분마다: 자동 갱신 한 바퀴(ingest-auto) → 바뀌었으면 화면 자료 → 빌드 → Cloudflare Pages
#                      10分ごと: 自動更新の一巡 → 変わっていれば画面データ → ビルド → Cloudflare Pages
#                      (반즈케 발표 기다림 / 대회 중 / 대회 뒤 3일 — 무엇을 할지는 Java 가 오늘 날짜로 고른다)
#                      （番付発表待ち／場所中／場所後3日 — 何をするかは Java が今日の日付で選ぶ）
#   cycle.ps1 daily    매일 05:40: 결정수·선수·표기(시트)·최신 반즈케 → 바뀌었으면 공개
#                      毎日 05:40: 決まり手・力士・表記（シート）・最新番付 → 変わっていれば公開
#   cycle.ps1 publish  자료가 바뀌었으면 공개만 (-Force 면 바뀌지 않아도) / 変わっていれば公開だけ（-Force なら常に）
#
# 겹치지 않게: 수집(ingest)과 공개(publish)에 따로 잠금을 건다. 공개(빌드 8분 + 올리기 20분 남짓)가
# 도는 동안에도 10분마다 수집은 계속되고, 바뀐 것은 'dirty' 표시로 남아 다음 공개에 실린다.
# 重ならないように: 収集と公開に別々のロックをかける。公開（ビルド8分＋アップロード20分ほど）の間も
# 10分ごとの収集は続き、変更は「dirty」印として残り次の公開に載る。
#
# 기록: build\auto\log\날짜.log (30일 보관) · 상태: build\auto\status.txt  (L13_ 로 볼 수 있다)
# 記録: build\auto\log\日付.log（30日保管）・状態: build\auto\status.txt（L13_ で見られる）
param(
    [ValidateSet('tick', 'daily', 'publish')]
    [string]$Mode = 'tick',
    [switch]$Force
)

$ErrorActionPreference = 'Continue'
$Root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$State = Join-Path $Root 'build\auto'
$LogDir = Join-Path $State 'log'
$Data = Join-Path $Root 'web\data'
$Jar = Join-Path $Root 'app\build\libs\pyxisumo.jar'
$Dirty = Join-Path $State 'dirty'
$FailMark = Join-Path $State 'publish.fail'
$Utf8 = New-Object System.Text.UTF8Encoding($false)
New-Item -ItemType Directory -Force -Path $LogDir | Out-Null
$LogFile = Join-Path $LogDir ((Get-Date).ToString('yyyy-MM-dd') + '.log')

function Log([string]$msg) {
    Write-LogText ('[' + (Get-Date).ToString('yyyy-MM-dd HH:mm:ss') + "] [$Mode] $msg")
}

# 두 실행이 동시에 쓰면 잠깐 막힐 수 있어 몇 번 다시 해 본다 / 同時に書くと一瞬塞がるので数回やり直す
function Write-LogText([string]$text) {
    for ($i = 0; $i -lt 5; $i++) {
        try {
            [System.IO.File]::AppendAllText($LogFile, $text + "`r`n", $Utf8)
            return
        } catch {
            Start-Sleep -Milliseconds 200
        }
    }
}

function Set-Status([string]$key, [string]$value) {
    # status.txt — 키마다 마지막 한 줄 / キーごとに最後の一行
    $file = Join-Path $State 'status.txt'
    $lines = @()
    if (Test-Path $file) { $lines = @(Get-Content $file -Encoding UTF8 | Where-Object { $_ -notlike "$key=*" }) }
    $lines += "$key=" + (Get-Date).ToString('yyyy-MM-dd HH:mm') + "  $value"
    [System.IO.File]::WriteAllLines($file, [string[]]($lines | Sort-Object), $Utf8)
}

# 다른 실행이 잡고 있으면 $null / 他の実行が掴んでいれば $null
function Try-Lock([string]$name) {
    try {
        return [System.IO.File]::Open((Join-Path $State "$name.lock"), 'OpenOrCreate', 'ReadWrite', 'None')
    } catch {
        return $null
    }
}

# 명령 하나를 돌리고 출력은 기록에 / コマンドを一つ実行し、出力は記録へ
function Invoke-Step([string]$title, [string]$cmdline, [string]$dir = $Root, [switch]$NoLog) {
    Log "▶ $title"
    $tmp = Join-Path $State "step-$PID.out"
    Push-Location $dir
    try {
        & cmd.exe /d /s /c "$cmdline > `"$tmp`" 2>&1"
        $rc = $LASTEXITCODE
    } finally {
        Pop-Location
    }
    $text = ''
    if (Test-Path $tmp) {
        $text = [System.IO.File]::ReadAllText($tmp, [System.Text.Encoding]::UTF8)
        Remove-Item $tmp -Force -ErrorAction SilentlyContinue
    }
    # -NoLog: 계정 정보가 찍히는 출력은 기록에 남기지 않는다 / アカウント情報が出る出力は記録しない
    if ($text -and -not $NoLog) { Write-LogText $text.TrimEnd() }
    if ($rc -ne 0) { Log "[!!] 실패 / 失敗 (exit $rc): $title" }
    return [pscustomobject]@{ Code = $rc; Text = $text }
}

function Java([string]$args1) {
    return "java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar `"$Jar`" $args1"
}

# .env 의 공개 설정을 환경 변수로 (L10_ 과 같은 항목) / .env の公開設定を環境変数へ（L10_ と同じ項目）
function Import-PublishEnv {
    $defaults = [ordered]@{
        PYXISUMO_DOMAIN = 'pyxisumo.win'; PYXISUMO_CONTACT = ''; PYXISUMO_ADS = ''; PYXISUMO_ADSENSE_PUB = '';
        PYXISUMO_ADSENSE_SLOT_TOP = ''; PYXISUMO_ADSENSE_SLOT_BOTTOM = ''; PYXISUMO_ANALYTICS = ''; CF_PAGES_PROJECT = 'pyxisumo'
        PYXISUMO_NAVER_VERIFY = ''; PYXISUMO_DAUM_ROBOTS = ''
    }
    $envFile = Join-Path $Root '.env'
    if (Test-Path $envFile) {
        foreach ($line in Get-Content $envFile -Encoding UTF8) {
            $t = $line.Trim().TrimStart([char]0xFEFF)
            if (-not $t -or $t.StartsWith('#') -or -not $t.Contains('=')) { continue }
            $k = $t.Substring(0, $t.IndexOf('=')).Trim()
            if ($defaults.Contains($k)) { $defaults[$k] = $t.Substring($t.IndexOf('=') + 1).Trim() }
        }
    }
    foreach ($k in $defaults.Keys) { Set-Item -Path "Env:$k" -Value $defaults[$k] }
}

# DB(도커)가 켜져 있나 — 꺼져 있으면 Docker Desktop 과 DB 를 켠다 / DB（Docker）が動いているか — 止まっていれば起動する
function Ensure-Db {
    $port = 5433
    $envFile = Join-Path $Root '.env'
    if (Test-Path $envFile) {
        $u = (Get-Content $envFile -Encoding UTF8 | Where-Object { $_ -like 'DATABASE_URL=*' } | Select-Object -First 1)
        if ($u -match '@[^:/]+:(\d+)/') { $port = [int]$Matches[1] }
    }
    if (Test-Port $port) { return $true }
    Log "DB(localhost:$port)가 꺼져 있어 켭니다 / DB が止まっているため起動します"
    & docker info *> $null
    if ($LASTEXITCODE -ne 0) {
        $dd = Join-Path $env:ProgramFiles 'Docker\Docker\Docker Desktop.exe'
        if (Test-Path $dd) { Start-Process $dd | Out-Null }
        for ($i = 0; $i -lt 36; $i++) {
            Start-Sleep -Seconds 5
            & docker info *> $null
            if ($LASTEXITCODE -eq 0) { break }
        }
    }
    Invoke-Step 'DB 켜기 / DB 起動' 'docker compose -f docker\compose.yml up -d --wait' | Out-Null
    if (Test-Port $port) { return $true }
    Log "[!!] DB 에 접속할 수 없습니다 — Docker Desktop 을 확인하세요 / DB に接続できません"
    Set-Status 'error' 'DB 에 접속할 수 없음 / DB に接続できない'
    return $false
}

function Test-Port([int]$port) {
    $c = New-Object System.Net.Sockets.TcpClient
    try {
        $ar = $c.BeginConnect('127.0.0.1', $port, $null, $null)
        if (-not $ar.AsyncWaitHandle.WaitOne(2000)) { return $false }
        $c.EndConnect($ar)
        return $true
    } catch {
        return $false
    } finally {
        $c.Close()
    }
}

# 화면 자료의 지문 (manifest 의 시각은 빼고 api\ 아래 JSON 만) / 画面データの指紋（api\ 以下の JSON だけ）
function Get-DataHash {
    $api = Join-Path $Data 'api'
    if (-not (Test-Path $api)) { return '' }
    $sha = [System.Security.Cryptography.SHA256]::Create()
    $ms = New-Object System.IO.MemoryStream
    foreach ($f in (Get-ChildItem $api -Recurse -File -Filter '*.json' | Sort-Object FullName)) {
        $name = $Utf8.GetBytes($f.FullName.Substring($api.Length))
        $ms.Write($name, 0, $name.Length)
        $h = $sha.ComputeHash([System.IO.File]::ReadAllBytes($f.FullName))
        $ms.Write($h, 0, $h.Length)
    }
    return ([System.BitConverter]::ToString($sha.ComputeHash($ms.ToArray()))).Replace('-', '')
}

# ---------------------------------------------------------------
#  수집 / 収集
# ---------------------------------------------------------------
function Run-Ingest([string]$command, [switch]$Wait) {
    $lock = Try-Lock 'ingest'
    if ($Wait) {
        for ($i = 0; -not $lock -and $i -lt 60; $i++) { Start-Sleep -Seconds 15; $lock = Try-Lock 'ingest' }
    }
    if (-not $lock) {
        Log '앞의 수집이 아직 돌고 있어 건너뜁니다 / 前の収集が実行中のためスキップ'
        return
    }
    try {
        if (-not (Ensure-Db)) { return }
        $r = Invoke-Step $command (Java $command)
        if ($r.Code -ne 0) {
            Set-Status $command "실패 / 失敗 (exit $($r.Code))"
            return
        }
        $changed = ($command -ne 'ingest-auto') -or ($r.Text -match 'PYXISUMO_RESULT=changed')
        $what = (($r.Text -split "`r?`n") | Where-Object { $_ -and $_ -notmatch '^PYXISUMO_RESULT|^\d\d:\d\d:\d\d ' } | Select-Object -Last 1)
        if ($changed) {
            [System.IO.File]::WriteAllText($Dirty, (Get-Date).ToString('o'), $Utf8)
            Set-Status $command "바뀜 → 공개 대기 / 変更あり → 公開待ち  $what"
        } else {
            Set-Status $command "할 일 없음 / やることなし  $what"
        }
    } finally {
        $lock.Dispose()
    }
}

# ---------------------------------------------------------------
#  공개 / 公開
# ---------------------------------------------------------------
function Run-Publish([switch]$Always) {
    if (-not $Always -and -not (Test-Path $Dirty)) { return }
    if (-not $Always -and (Test-Path $FailMark) -and ((Get-Item $FailMark).LastWriteTime -gt (Get-Date).AddMinutes(-60))) {
        return    # 실패한 지 1시간이 안 됐다 — 잠시 쉰다 / 失敗から1時間以内 — 少し休む
    }
    $lock = Try-Lock 'publish'
    if (-not $lock) { return }    # 다른 공개가 도는 중 — 끝나면 다음 차례에 / 別の公開が実行中
    try {
        $mark = if (Test-Path $Dirty) { (Get-Item $Dirty).LastWriteTimeUtc } else { $null }
        if (-not (Ensure-Db)) { return }
        Import-PublishEnv
        $ok = $false
        try {
            $r = Invoke-Step '화면 자료 / 画面データ' (Java "export-site --out `"$Data`"")
            if ($r.Code -ne 0) { return }
            $hash = Get-DataHash
            $hashFile = Join-Path $State 'published.hash'
            $last = if (Test-Path $hashFile) { (Get-Content $hashFile -Raw).Trim() } else { '' }
            if (-not $Force -and $hash -eq $last) {
                Log '자료가 그대로라 공개하지 않습니다 / データが同じため公開しません'
                Set-Status 'publish' '자료 그대로 — 건너뜀 / データ同じ — スキップ'
                $ok = $true
                return
            }
            $web = Join-Path $Root 'web'
            $who = Invoke-Step 'Cloudflare 로그인 확인 / ログイン確認' 'npx --yes wrangler@4 whoami' $web -NoLog
            if ($who.Text -notmatch 'You are logged in') {
                Log '[!!] Cloudflare 에 로그인되어 있지 않습니다 — L10_ 을 한 번 직접 실행해 로그인하세요 / 未ログイン — L10_ を一度手動で実行'
                Set-Status 'publish' '실패: Cloudflare 로그인 필요 (L10_) / 失敗: ログインが必要'
                return
            }
            $r = Invoke-Step '빌드 / ビルド' 'npm run build' $web
            if ($r.Code -ne 0) { Set-Status 'publish' '실패: 빌드 / 失敗: ビルド'; return }
            $proj = $env:CF_PAGES_PROJECT
            $r = Invoke-Step '올리기 / アップロード' "npx --yes wrangler@4 pages deploy out --project-name $proj --branch main --commit-dirty=true" $web
            if ($r.Code -ne 0) { Set-Status 'publish' '실패: 올리기 / 失敗: アップロード'; return }
            [System.IO.File]::WriteAllText($hashFile, $hash, $Utf8)
            Log "[OK] 공개 끝 / 公開完了 → https://$($env:PYXISUMO_DOMAIN)/"
            Set-Status 'publish' "[OK] 공개 / 公開 https://$($env:PYXISUMO_DOMAIN)/"
            $ok = $true
        } finally {
            if ($ok) {
                Remove-Item $FailMark -Force -ErrorAction SilentlyContinue
                # 공개하는 사이에 새로 바뀐 것이 없을 때만 표시를 지운다 / 公開中に新しい変更がなければ印を消す
                if ((Test-Path $Dirty) -and $mark -and (Get-Item $Dirty).LastWriteTimeUtc -eq $mark) {
                    Remove-Item $Dirty -Force -ErrorAction SilentlyContinue
                }
            } else {
                [System.IO.File]::WriteAllText($FailMark, (Get-Date).ToString('o'), $Utf8)
            }
        }
    } finally {
        $lock.Dispose()
    }
}

# ---------------------------------------------------------------
if (-not (Test-Path $Jar)) {
    Log "[!!] $Jar 가 없습니다 — J1_ 로 빌드하세요 / ありません — J1_ でビルド"
    exit 1
}
# 오래된 기록 지우기 (30일) / 古い記録を消す（30日）
Get-ChildItem $LogDir -Filter '*.log' | Where-Object { $_.LastWriteTime -lt (Get-Date).AddDays(-30) } |
    Remove-Item -Force -ErrorAction SilentlyContinue

switch ($Mode) {
    'tick' {
        Run-Ingest 'ingest-auto'
        Run-Publish
    }
    'daily' {
        Run-Ingest 'ingest-daily' -Wait
        Run-Publish
    }
    'publish' {
        Run-Publish -Always      # 손으로 부를 때는 쉬는 시간 없이 / 手動のときは待ち時間なし
    }
}
exit 0

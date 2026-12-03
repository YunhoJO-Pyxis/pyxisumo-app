# PyxiSUMO 자동 갱신을 Windows 작업 스케줄러에 등록 / 해제한다 (관리자 권한 필요 없음)
# PyxiSUMO 自動更新を Windows タスクスケジューラに登録／解除する（管理者権限は不要）
#
#   install-tasks.ps1 on      등록 (이미 있으면 새로 고친다) / 登録（既にあれば作り直す）
#   install-tasks.ps1 off     해제 / 解除
#   install-tasks.ps1 status  상태 보기 / 状態を見る
#
# 등록하는 작업 (작업 스케줄러 라이브러리 바로 아래) / 登録するタスク（タスクスケジューラ ライブラリの直下）
#   PyxiSUMO auto    10분마다  cycle.ps1 tick   / 10分ごと
#   PyxiSUMO daily   매일 05:40 cycle.ps1 daily / 毎日 05:40
#   (폴더를 만들려면 관리자 권한이 필요할 수 있어 바로 아래에 둔다 / フォルダ作成は管理者権限が要ることがあるため直下に置く)
#
# 화면 글은 영어로만 낸다 — 명령 창의 글꼴에 한글이 없을 수 있다 / 画面の文字は英語のみ（コンソールのフォントにハングルがないことがある）
#
# - 이 PC 에 로그인해 있는 동안 창 없이 돈다 (conhost --headless). 잠금 화면이어도 돈다.
#   この PC にログインしている間、ウィンドウなしで動く。ロック画面でも動く。
# - 배터리로도 돈다. 꺼져 있거나 잠들어 놓친 차례는 켜진 뒤 한 번 돈다.
#   バッテリーでも動く。電源オフ・スリープで逃した回は、起動後に一度動く。
param(
    [ValidateSet('on', 'off', 'status')]
    [string]$Mode = 'status'
)

$ErrorActionPreference = 'Stop'
$Prefix = 'PyxiSUMO '
$Root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$Cycle = Join-Path $PSScriptRoot 'cycle.ps1'

function Show-Status {
    $tasks = Get-ScheduledTask -TaskName "$Prefix*" -ErrorAction SilentlyContinue
    if (-not $tasks) {
        Write-Host '  Auto update: OFF (no tasks registered)'
        return
    }
    foreach ($t in $tasks) {
        $i = $t | Get-ScheduledTaskInfo
        Write-Host ('  {0,-15} {1,-8} last run {2}  result {3}  next run {4}' -f `
            $t.TaskName, $t.State, $i.LastRunTime, $i.LastTaskResult, $i.NextRunTime)
    }
}

switch ($Mode) {
    'off' {
        Get-ScheduledTask -TaskName "$Prefix*" -ErrorAction SilentlyContinue | Unregister-ScheduledTask -Confirm:$false
        Write-Host '  [OK] Auto update is OFF.'
    }
    'on' {
        if (-not (Test-Path $Cycle)) { throw "not found: $Cycle" }
        $user = [System.Security.Principal.WindowsIdentity]::GetCurrent().Name
        $principal = New-ScheduledTaskPrincipal -UserId $user -LogonType Interactive -RunLevel Limited
        $settings = New-ScheduledTaskSettingsSet -AllowStartIfOnBatteries -DontStopIfGoingOnBatteries `
            -StartWhenAvailable -MultipleInstances Parallel -ExecutionTimeLimit (New-TimeSpan -Hours 2)

        function New-Action([string]$mode) {
            # conhost --headless: 검은 창을 띄우지 않는다 / 黒いウィンドウを出さない
            New-ScheduledTaskAction -Execute 'conhost.exe' -WorkingDirectory $Root `
                -Argument "--headless powershell.exe -NoProfile -ExecutionPolicy Bypass -File `"$Cycle`" $mode"
        }

        $every10 = New-ScheduledTaskTrigger -Once -At (Get-Date).AddMinutes(1) -RepetitionInterval (New-TimeSpan -Minutes 10)
        Register-ScheduledTask -TaskName ($Prefix + 'auto') -Action (New-Action 'tick') -Trigger $every10 `
            -Principal $principal -Settings $settings -Force `
            -Description 'PyxiSUMO: 10분마다 자동 갱신 / 10分ごとの自動更新 (server\windows\cycle.ps1 tick)' | Out-Null

        $daily = New-ScheduledTaskTrigger -Daily -At '05:40'
        Register-ScheduledTask -TaskName ($Prefix + 'daily') -Action (New-Action 'daily') -Trigger $daily `
            -Principal $principal -Settings $settings -Force `
            -Description 'PyxiSUMO: 매일 갱신 / 毎日の更新 (server\windows\cycle.ps1 daily)' | Out-Null

        Write-Host '  [OK] Auto update is ON.'
        Write-Host '       PyxiSUMO auto  : every 10 minutes (first run in 1 minute)'
        Write-Host '       PyxiSUMO daily : every day at 05:40'
        Write-Host ''
        Show-Status
    }
    'status' { Show-Status }
}

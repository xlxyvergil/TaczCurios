#Requires -Version 5.1
<#
.SYNOPSIS
    把已构建的模组 jar 直传到 Modrinth 和 CurseForge。
.DESCRIPTION
    从 gradle.properties 读取 mod_id / mod_version / minecraft_version / loader，
    从环境变量读取令牌和项目 ID：
        MODRINTH_TOKEN        Modrinth 个人访问令牌（需 VERSION_CREATE 权限）
        MODRINTH_PROJECT_ID   Modrinth 项目 ID 或 slug
        CURSEFORGE_TOKEN      CurseForge 上传令牌
        CURSEFORGE_PROJECT_ID CurseForge 数字项目 ID
    未配置某个平台的环境变量时，该平台自动跳过。
    本脚本只依赖 Windows 自带的 curl.exe，兼容 PowerShell 5.1。

.EXAMPLE
    $env:MODRINTH_TOKEN = 'mrp_...'
    $env:MODRINTH_PROJECT_ID = 'taczcurios'
    .\scripts\upload-release.ps1 -JarPath build\libs\tcc-1.5.6+1.20.1.jar -VersionType beta
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$JarPath,

    [ValidateSet('release', 'beta', 'alpha')]
    [string]$VersionType = 'release',

    # 更新日志文件；默认优先 release-notes.md，其次 git log，最后回退为版本号
    [string]$ChangelogFile,

    # 覆盖默认版本号（默认 <mod_version>+<minecraft_version>）
    [string]$VersionNumber,

    # 覆盖默认显示名（默认 <mod_name> <version>）
    [string]$DisplayName
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$gradleProps = Join-Path $projectRoot 'gradle.properties'
if (-not (Test-Path -LiteralPath $gradleProps)) {
    throw "找不到 $gradleProps；请在模组项目内运行本脚本"
}

function Get-Prop([string]$name) {
    $hit = Select-String -LiteralPath $gradleProps -Pattern "^$name=" | Select-Object -First 1
    if ($null -eq $hit) { return $null }
    return ($hit.Line -replace "^$name=", '').Trim()
}

$modVersion = Get-Prop 'mod_version'
$mcVersion = Get-Prop 'minecraft_version'
$modName = Get-Prop 'mod_name'
if (-not $modVersion -or -not $mcVersion) {
    throw 'gradle.properties 缺少 mod_version 或 minecraft_version'
}
$loader = if (Get-Prop 'neo_version') { 'neoforge' } else { 'forge' }
$loaderName = if ($loader -eq 'neoforge') { 'NeoForge' } else { 'Forge' }

$jar = Get-Item -LiteralPath (Resolve-Path -LiteralPath $JarPath)
$version = if ($VersionNumber) { $VersionNumber } else { "$modVersion+$mcVersion" }
$display = if ($DisplayName) { $DisplayName } else { "$modName $version" }

function Get-ChangelogSection {
    param([string]$Path, [string[]]$Keys)
    if (-not (Test-Path -LiteralPath $Path)) { return $null }
    $lines = Get-Content -LiteralPath $Path
    foreach ($key in $Keys) {
        if (-not $key) { continue }
        $capture = New-Object System.Collections.Generic.List[string]
        $found = $false
        foreach ($line in $lines) {
            $line = $line -replace "`r$", ''
            if ($line -match '^##\s+\S') {
                if ($found) { break }
                $h = ($line -replace '^##\s+', '').Trim()
                if ($h -eq $key) { $found = $true; continue }
            } elseif ($found) {
                $capture.Add($line)
            }
        }
        $text = ($capture -join "`n").Trim()
        if ($text) { return $text }
    }
    return $null
}

# 更新日志：显式文件 > CHANGELOG.md 当前版本小节 > release-notes.md > git log > 版本号
$changelog = $null
if ($ChangelogFile) {
    $changelog = Get-Content -LiteralPath $ChangelogFile -Raw
} else {
    $changelog = Get-ChangelogSection -Path (Join-Path $projectRoot 'CHANGELOG.md') -Keys @($version, $modVersion)
    if (-not $changelog -and (Test-Path -LiteralPath (Join-Path $projectRoot 'release-notes.md'))) {
        $changelog = Get-Content -LiteralPath (Join-Path $projectRoot 'release-notes.md') -Raw
    }
}
if (-not $changelog) {
    $prev = git -C $projectRoot describe --tags --abbrev=0 2>$null
    if ($LASTEXITCODE -eq 0 -and $prev) {
        $changelog = (git -C $projectRoot log --no-merges --pretty=format:'- %s (%h)' "$prev..HEAD") -join "`n"
    } else {
        $changelog = (git -C $projectRoot log --no-merges -n 30 --pretty=format:'- %s (%h)') -join "`n"
    }
}
if (-not $changelog) { $changelog = "Release $version" }

$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
$tmp = New-Item -ItemType Directory -Path (Join-Path ([System.IO.Path]::GetTempPath()) ("tacz-upload-" + [guid]::NewGuid().ToString('N')))
$startDir = (Get-Location).Path
$failed = @()

Write-Host "project : $projectRoot"
Write-Host "jar     : $($jar.FullName)"
Write-Host "version : $version ($loader, MC $mcVersion)"
Write-Host "release : $VersionType"

function Invoke-CurlUpload {
    param(
        [string]$Url,
        [string[]]$Header,
        [string]$FieldName,
        [string]$FieldFile,
        [string]$OutFile
    )
    $headerArgs = @()
    foreach ($h in $Header) { $headerArgs += @('-H', $h) }
    $code = & curl.exe -sS -o $OutFile -w '%{http_code}' -X POST $Url @headerArgs `
        -F "$FieldName=<$FieldFile" `
        -F "file=@$($jar.Name)"
    if ($LASTEXITCODE -ne 0) { return @{ code = 'curl-error'; body = "curl exit $LASTEXITCODE"; } }
    $body = if (Test-Path -LiteralPath $OutFile) { Get-Content -LiteralPath $OutFile -Raw } else { '' }
    return @{ code = "$code".Trim(); body = $body }
}

try {
    Push-Location $jar.DirectoryName

    # ---------------- Modrinth ----------------
    if ($env:MODRINTH_TOKEN -and $env:MODRINTH_PROJECT_ID) {
        $data = [ordered]@{
            name           = $display
            version_number = $version
            changelog      = $changelog
            game_versions  = @($mcVersion)
            loaders        = @($loader)
            version_type   = $VersionType
            dependencies   = @()
            project_id     = $env:MODRINTH_PROJECT_ID
            file_parts     = @('file')
            primary_file   = 'file'
        } | ConvertTo-Json -Compress -Depth 6
        $dataFile = Join-Path $tmp 'modrinth-data.json'
        [System.IO.File]::WriteAllText($dataFile, $data, $utf8NoBom)

        $r = Invoke-CurlUpload -Url 'https://api.modrinth.com/v2/version' `
            -Header @("Authorization: $($env:MODRINTH_TOKEN)") `
            -FieldName 'data' -FieldFile $dataFile `
            -OutFile (Join-Path $tmp 'modrinth-response.json')
        if ($r.code -eq '200') {
            Write-Host "[modrinth] OK  $($r.body.Trim())"
        } else {
            Write-Warning "[modrinth] 上传失败 (HTTP $($r.code)): $($r.body.Trim())"
            $failed += 'modrinth'
        }
    } else {
        Write-Host '[modrinth] 跳过（未设置 MODRINTH_TOKEN / MODRINTH_PROJECT_ID）'
    }

    # ---------------- CurseForge ----------------
    if ($env:CURSEFORGE_TOKEN -and $env:CURSEFORGE_PROJECT_ID) {
        $versionsRaw = & curl.exe -sS -H "X-Api-Token: $($env:CURSEFORGE_TOKEN)" 'https://minecraft.curseforge.com/api/game/versions'
        if ($LASTEXITCODE -ne 0) {
            Write-Warning '[curseforge] 获取 game versions 失败'
            $failed += 'curseforge'
        } else {
            $versions = ($versionsRaw -join "`n") | ConvertFrom-Json
            $mcId = ($versions | Where-Object { $_.name -eq $mcVersion } | Select-Object -First 1).id
            $loaderId = ($versions | Where-Object { $_.name -eq $loaderName } | Select-Object -First 1).id
            if (-not $mcId -or -not $loaderId) {
                Write-Warning "[curseforge] game version id 未找到：$mcVersion / $loaderName"
                $failed += 'curseforge'
            } else {
                $meta = @{
                    changelog              = $changelog
                    changelogType          = 'markdown'
                    displayName            = $display
                    gameVersions           = @([int]$mcId, [int]$loaderId)
                    releaseType            = $VersionType
                    isMarkedForManualRelease = $false
                } | ConvertTo-Json -Compress -Depth 6
                $metaFile = Join-Path $tmp 'curseforge-meta.json'
                [System.IO.File]::WriteAllText($metaFile, $meta, $utf8NoBom)

                $base = "https://minecraft.curseforge.com/api/projects/$($env:CURSEFORGE_PROJECT_ID)"
                $r = Invoke-CurlUpload -Url "$base/upload-file" `
                    -Header @("X-Api-Token: $($env:CURSEFORGE_TOKEN)") `
                    -FieldName 'metadata' -FieldFile $metaFile `
                    -OutFile (Join-Path $tmp 'curseforge-response.json')
                if ($r.code -eq '404') {
                    Write-Host '[curseforge] upload-file 返回 404，改用旧端点 uploadFile'
                    $r = Invoke-CurlUpload -Url "$base/uploadFile" `
                        -Header @("X-Api-Token: $($env:CURSEFORGE_TOKEN)") `
                        -FieldName 'metadata' -FieldFile $metaFile `
                        -OutFile (Join-Path $tmp 'curseforge-response.json')
                }
                if ($r.code -eq '200') {
                    Write-Host "[curseforge] OK  $($r.body.Trim())"
                } else {
                    Write-Warning "[curseforge] 上传失败 (HTTP $($r.code)): $($r.body.Trim())"
                    $failed += 'curseforge'
                }
            }
        }
    } else {
        Write-Host '[curseforge] 跳过（未设置 CURSEFORGE_TOKEN / CURSEFORGE_PROJECT_ID）'
    }
}
finally {
    Set-Location $startDir
    Remove-Item -LiteralPath $tmp.FullName -Recurse -Force -ErrorAction SilentlyContinue
}

if ($failed.Count -gt 0) {
    throw "上传失败: $($failed -join ', ')"
}
Write-Host '完成。'

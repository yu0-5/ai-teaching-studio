<#
.SYNOPSIS
Starts the backend in local H2 mode or MySQL mode.

.EXAMPLE
.\start-backend.ps1

.EXAMPLE
.\start-backend.ps1 -Profile mysql -DbUser root -DbPassword your-password

.EXAMPLE
.\start-backend.ps1 -CheckOnly
#>

param(
    [ValidateSet("local", "mysql")]
    [string]$Profile = "local",
    [string]$JavaHome = "E:\tools\Dev\Java\jdk-25.0.2",
    [string]$MysqlHome = "E:\tools\Dev\Mysql",
    [string]$DbHost = "127.0.0.1",
    [int]$DbPort = 3306,
    [string]$DbName = "fuchuang_ai_studio",
    [string]$DbUser = "root",
    [string]$DbPassword = $env:DB_PASSWORD,
    [switch]$CheckOnly
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path

function Write-Step {
    param([string]$Message)
    Write-Host "[backend] $Message" -ForegroundColor Cyan
}

function Invoke-NativeCommand {
    param(
        [string]$FilePath,
        [string[]]$Arguments = @()
    )

    $startInfo = New-Object System.Diagnostics.ProcessStartInfo
    $startInfo.FileName = $FilePath
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardOutput = $true
    $startInfo.RedirectStandardError = $true

    $startInfo.Arguments = (($Arguments | ForEach-Object {
        if ($_ -match '[\s"]') {
            '"' + ($_ -replace '"', '\"') + '"'
        } else {
            $_
        }
    }) -join ' ')

    $process = [System.Diagnostics.Process]::Start($startInfo)
    $standardOutput = $process.StandardOutput.ReadToEnd()
    $standardError = $process.StandardError.ReadToEnd()
    $process.WaitForExit()

    return @{
        ExitCode = $process.ExitCode
        StandardOutput = $standardOutput.Trim()
        StandardError = $standardError.Trim()
        CombinedOutput = ($standardOutput + $standardError).Trim()
    }
}

function Test-JavaCandidate {
    param([string]$Candidate)

    if (-not $Candidate) {
        return $null
    }

    $javaExe = Join-Path $Candidate "bin\java.exe"
    if (-not (Test-Path $javaExe)) {
        return $null
    }

    $commandResult = Invoke-NativeCommand -FilePath $javaExe -Arguments @("-version")
    if ($commandResult.ExitCode -ne 0) {
        return $null
    }

    if ($commandResult.CombinedOutput -match 'version "(?<major>\d+)' -and [int]$Matches.major -ge 17) {
        return (Resolve-Path $Candidate).Path
    }

    return $null
}

function Resolve-JavaHome {
    param([string]$Preferred)

    $candidates = New-Object System.Collections.Generic.List[string]

    if ($Preferred) {
        $candidates.Add($Preferred)
    }
    if ($env:JAVA_HOME) {
        $candidates.Add($env:JAVA_HOME)
    }

    $javaCommand = Get-Command java -ErrorAction SilentlyContinue
    if ($javaCommand) {
        $candidates.Add((Split-Path -Parent (Split-Path -Parent $javaCommand.Source)))
    }

    foreach ($root in @(
        (Join-Path $env:USERPROFILE ".gradle\jdks"),
        (Join-Path $env:USERPROFILE ".jdks")
    )) {
        if (Test-Path $root) {
            Get-ChildItem $root -Directory -ErrorAction SilentlyContinue | ForEach-Object {
                $candidates.Add($_.FullName)
            }
        }
    }

    foreach ($candidate in ($candidates | Select-Object -Unique)) {
        $resolved = Test-JavaCandidate $candidate
        if ($resolved) {
            return $resolved
        }
    }

    throw "Could not find a usable JDK 17+. Pass -JavaHome with a JDK path."
}

function Test-TcpPort {
    param(
        [string]$Hostname,
        [int]$Port
    )

    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $async = $client.BeginConnect($Hostname, $Port, $null, $null)
        $connected = $async.AsyncWaitHandle.WaitOne(1000, $false)
        if (-not $connected) {
            return $false
        }
        $client.EndConnect($async) | Out-Null
        return $true
    } catch {
        return $false
    } finally {
        $client.Close()
    }
}

function Wait-TcpPort {
    param(
        [string]$Hostname,
        [int]$Port,
        [int]$RetryCount = 15
    )

    for ($attempt = 0; $attempt -lt $RetryCount; $attempt++) {
        if (Test-TcpPort -Hostname $Hostname -Port $Port) {
            return $true
        }
        Start-Sleep -Seconds 1
    }

    return $false
}

function Get-MysqlAuthArgs {
    param(
        [string]$Hostname,
        [int]$Port,
        [string]$User,
        [string]$Password
    )

    $args = @("--protocol=tcp", "-h$Hostname", "-P$Port", "-u$User")
    if ($Password -ne "") {
        $args += "-p$Password"
    }
    return $args
}

function Ensure-MySqlListening {
    param(
        [string]$MysqlRoot,
        [string]$Hostname,
        [int]$Port
    )

    if (Test-TcpPort -Hostname $Hostname -Port $Port) {
        Write-Step "MySQL is already listening on ${Hostname}:$Port."
        return
    }

    $mysqldExe = Join-Path $MysqlRoot "bin\mysqld.exe"
    $dataDir = Join-Path $MysqlRoot "data"

    if (-not (Test-Path $mysqldExe)) {
        throw "mysqld.exe was not found under $MysqlRoot\bin."
    }
    if (-not (Test-Path $dataDir)) {
        throw "MySQL data directory was not found at $dataDir."
    }

    Write-Step "Starting MySQL from $MysqlRoot."
    $baseDirArg = "--basedir=$($MysqlRoot -replace '\\', '/')"
    $dataDirArg = "--datadir=$($dataDir -replace '\\', '/')"
    Start-Process -FilePath $mysqldExe -ArgumentList @($baseDirArg, $dataDirArg, "--port=$Port", "--character-set-server=utf8mb4") -WindowStyle Hidden | Out-Null

    if (-not (Wait-TcpPort -Hostname $Hostname -Port $Port -RetryCount 20)) {
        throw "MySQL did not start listening on ${Hostname}:$Port in time."
    }
}

function Test-MysqlLogin {
    param(
        [string]$MysqlRoot,
        [string]$Hostname,
        [int]$Port,
        [string]$User,
        [string]$Password
    )

    $mysqlExe = Join-Path $MysqlRoot "bin\mysql.exe"
    if (-not (Test-Path $mysqlExe)) {
        throw "mysql.exe was not found under $MysqlRoot\bin."
    }

    $args = Get-MysqlAuthArgs -Hostname $Hostname -Port $Port -User $User -Password $Password
    $commandResult = Invoke-NativeCommand -FilePath $mysqlExe -Arguments ($args + @("-e", "SELECT 1;"))
    return ($commandResult.ExitCode -eq 0), $commandResult.CombinedOutput
}

function Ensure-MySqlDatabase {
    param(
        [string]$MysqlRoot,
        [string]$Hostname,
        [int]$Port,
        [string]$User,
        [string]$Password,
        [string]$DatabaseName
    )

    $mysqlExe = Join-Path $MysqlRoot "bin\mysql.exe"
    if (-not (Test-Path $mysqlExe)) {
        throw "mysql.exe was not found under $MysqlRoot\bin."
    }

    $args = Get-MysqlAuthArgs -Hostname $Hostname -Port $Port -User $User -Password $Password
    $sql = "CREATE DATABASE IF NOT EXISTS $DatabaseName CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
    $commandResult = Invoke-NativeCommand -FilePath $mysqlExe -Arguments ($args + @("-e", $sql))
    if ($commandResult.ExitCode -ne 0) {
        throw "Failed to create or access MySQL database '$DatabaseName'. Details: $($commandResult.CombinedOutput)"
    }
}

Push-Location $projectRoot
try {
    $resolvedJavaHome = Resolve-JavaHome -Preferred $JavaHome
    $env:JAVA_HOME = $resolvedJavaHome
    $env:Path = "$resolvedJavaHome\bin;$env:Path"

    Write-Step "Using JDK at $resolvedJavaHome."
    Write-Step "Demo account: demo@school.edu.cn / demo123456"

    if ($Profile -eq "local") {
        $env:SPRING_PROFILES_ACTIVE = "local"
        Write-Step "Using local profile with H2 database."
    } else {
        if ($DbName -notmatch '^[A-Za-z0-9_]+$') {
            throw "DbName can only contain letters, numbers, and underscores."
        }

        $resolvedMysqlHome = (Resolve-Path $MysqlHome).Path
        Ensure-MySqlListening -MysqlRoot $resolvedMysqlHome -Hostname $DbHost -Port $DbPort

        $loginResult = Test-MysqlLogin -MysqlRoot $resolvedMysqlHome -Hostname $DbHost -Port $DbPort -User $DbUser -Password $DbPassword
        if (-not $loginResult[0]) {
            throw "MySQL authentication failed for ${DbUser}@${DbHost}:$DbPort. Re-run with -DbUser and -DbPassword, or use -Profile local. Details: $($loginResult[1])"
        }

        Ensure-MySqlDatabase -MysqlRoot $resolvedMysqlHome -Hostname $DbHost -Port $DbPort -User $DbUser -Password $DbPassword -DatabaseName $DbName

        $env:SPRING_PROFILES_ACTIVE = "mysql"
        $env:DB_URL = "jdbc:mysql://$DbHost`:$DbPort/$DbName?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai"
        $env:DB_USERNAME = $DbUser
        $env:DB_PASSWORD = $DbPassword

        Write-Step "Using MySQL database '$DbName' on ${DbHost}:$DbPort."
    }

    if ($CheckOnly) {
        Write-Step "Preflight checks passed."
        return
    }

    Write-Step "Starting Spring Boot..."
    $mavenArgs = @("spring-boot:run", "-Dspring-boot.run.profiles=$Profile")
    & "$projectRoot\mvnw.cmd" @mavenArgs
    exit $LASTEXITCODE
} finally {
    Pop-Location
}

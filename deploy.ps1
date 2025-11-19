# --- 从环境变量中读取配置 ---
# 在 IDEA 的 Run Configuration 中设置这些变量
$PveUser = $env:PVE_USER
$PveHost = $env:PVE_HOST
$CtId = $env:CT_ID
$CtTargetDir = $env:CT_TARGET_DIR
$DockerContainerName = $env:DOCKER_CONTAINER_NAME

# --- 检查必需的环境变量是否已设置 ---
if (-not $PveUser) { Write-Host "错误: 环境变量 PVE_USER 未设置！" -ForegroundColor Red; exit 1 }
if (-not $PveHost) { Write-Host "错误: 环境变量 PVE_HOST 未设置！" -ForegroundColor Red; exit 1 }
if (-not $CtId) { Write-Host "错误: 环境变量 CT_ID 未设置！" -ForegroundColor Red; exit 1 }
if (-not $CtTargetDir) { Write-Host "错误: 环境变量 CT_TARGET_DIR 未设置！" -ForegroundColor Red; exit 1 }
if (-not $DockerContainerName) { Write-Host "错误: 环境变量 DOCKER_CONTAINER_NAME 未设置！" -ForegroundColor Red; exit 1 }

# 强制控制台输出为 UTF-8 编码，解决中文乱码
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

# --- 主标题 ---
Write-Host "Minecraft 插件一键部署流水线" -ForegroundColor Magenta

# 步骤 1: 使用 Maven 重新构建 JAR 文件
Write-Host "[步骤 1/4] " -NoNewline -ForegroundColor Blue
Write-Host "正在使用 Maven 构建 JAR 文件..." -NoNewline
$env:MAVEN_OPTS = "--add-opens java.base/sun.misc=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED" # 设置 MAVEN_OPTS 来禁用非法访问警告
mvn -q clean package # 执行构建
Remove-Item Env:MAVEN_OPTS # 清理临时设置的环境变量（可选，但好习惯）
if ($LASTEXITCODE -ne 0) {
    Write-Host "" # 换行
    Write-Host "错误: Maven 构建失败！请检查代码。" -ForegroundColor Red
    exit 1
}
Write-Host " 构建完成" -ForegroundColor Green

# 步骤 2: 将 JAR 文件上传到 PVE 主机的临时目录
$JarFile = Get-ChildItem -Path "target" -Filter "*.jar" -Recurse | Where-Object { !$_.Name.Contains("-sources.jar") } | Select-Object -First 1
$JarName = $JarFile.Name
Write-Host "[步骤 2/4] " -NoNewline -ForegroundColor Blue
Write-Host "正在上传 JAR 文件到 PVE 主机 ($PveHost)..." -NoNewline
scp -q $JarFile.FullName "${PveUser}@${PveHost}:/tmp/"
if ($LASTEXITCODE -ne 0) {
    Write-Host "" # 换行
    Write-Host "错误: SCP 上传失败！请检查网络和SSH连接。" -ForegroundColor Red
    exit 1
}
Write-Host " 上传成功" -ForegroundColor Green

# 步骤 3 & 4: 在 PVE 主机上执行命令
Write-Host "[步骤 3/4] " -NoNewline -ForegroundColor Blue
Write-Host "正在将 JAR 文件推送到 CT ($CtId) 容器..."
Write-Host "[步骤 4/4] " -NoNewline -ForegroundColor Blue
Write-Host "正在重启 Docker 容器 ($DockerContainerName)..."

$RemoteScript = @"
# 如果任何命令失败，则立即退出脚本
set -e
pct push ${CtId} /tmp/${JarName} ${CtTargetDir}/${JarName}
pct exec ${CtId} -- docker restart ${DockerContainerName}
rm /tmp/${JarName}
"@
$LinuxFormattedScript = $RemoteScript.Replace("`r", "")
$remoteOutput = ssh ${PveUser}@${PveHost} $LinuxFormattedScript 2>&1

if ($LASTEXITCODE -eq 0) {
Write-Host "部署流水线执行成功！" -ForegroundColor Magenta
} else {
Write-Host "部署流水线执行失败！" -ForegroundColor Magenta
Write-Host "" # 换行
Write-Host "--- 远程命令错误输出 ---" -ForegroundColor Magenta
Write-Host $remoteOutput
}
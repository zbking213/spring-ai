$ErrorActionPreference = "Stop"

Write-Host ""
Write-Host "Spring AI + DeepSeek 项目启动脚本"
Write-Host "--------------------------------"

$jdk17 = "D:\Java\jdk-17"
if (Test-Path $jdk17) {
    $env:JAVA_HOME = $jdk17
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
    Write-Host "已使用本机 JDK 17: $jdk17"
} else {
    Write-Host "没有找到 $jdk17，请确认本机已安装 JDK 17。"
    exit 1
}

if (-not $env:DEEPSEEK_API_KEY) {
    $key = Read-Host "请输入你的 DeepSeek API Key"
    if (-not $key) {
        Write-Host "未输入 DeepSeek API Key，项目仍会启动，但 AI 接口会提示先配置 Key。"
    } else {
        $env:DEEPSEEK_API_KEY = $key
    }
}

if (-not $env:DEEPSEEK_MODEL) {
    $env:DEEPSEEK_MODEL = "deepseek-chat"
}

Write-Host ""
Write-Host "启动中..."
Write-Host "浏览器打开: http://localhost:8080"
Write-Host "DeepSeek 接口: POST http://localhost:8080/api/ai/deepseek/chat"
Write-Host ""

mvn spring-boot:run

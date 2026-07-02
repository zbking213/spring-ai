# 怎么运行这个 Spring AI + DeepSeek 项目

## 1. 准备 DeepSeek API Key

去 DeepSeek 控制台创建 API Key。拿到以后不要写进代码里，启动时输入即可。

## 2. 启动项目

在项目目录打开 PowerShell:

```powershell
cd C:\Users\feng\Desktop\springboot_new
.\run-deepseek.ps1
```

脚本会提示你输入 DeepSeek API Key。

启动成功后打开:

```text
http://localhost:8080
```

## 3. 测试 DeepSeek 接口

另开一个 PowerShell 窗口，执行:

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/ai/deepseek/chat" `
  -Method Post `
  -ContentType "application/json; charset=utf-8" `
  -Body '{"message":"用三句话解释 Spring AI 能做什么"}'
```

## 4. 新增的后端接口

```text
POST /api/ai/deepseek/chat
```

请求体:

```json
{
  "message": "你想问 DeepSeek 的问题",
  "systemPrompt": "可选，给模型的角色设定"
}
```

`systemPrompt` 不传也可以。

## 5. 关键代码位置

- `pom.xml`: Spring Boot 3.4.6、Java 17、Spring AI 依赖
- `src/main/resources/application.yml`: DeepSeek 配置
- `src/main/java/com/example/psychology/service/DeepSeekChatService.java`: Spring AI 调用 DeepSeek
- `src/main/java/com/example/psychology/controller/DeepSeekController.java`: 对外接口

## 6. 常见问题

如果提示不能运行脚本，先执行:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
.\run-deepseek.ps1
```

如果 Maven 还在用 JDK 8，不要直接 `mvn spring-boot:run`，用 `.\run-deepseek.ps1` 启动。

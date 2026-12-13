# Wisteria

Wisteria 是 Super Resolution（SR）的附加模组。

它为 SR 提供了 **NVIDIA DLSS Frame Generation** 的 Streamline 和 NVNGX 后端。

## 开发

你需要先克隆 SR 的仓库，随后运行：

```powershell
git submodule update --init -- modules/wisteria
```

等待 IDE 同步完成后你应该能看到多个`wisteria-<loader>`的子项目 ，你可以运行如下命令来启动客户端/构建Wisteria：
```powershell
./gradlew.bat :wisteria-fabric:build

./gradlew.bat :wisteria-fabric:runClient
```
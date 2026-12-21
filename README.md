# Karot Client 🥕

Client Minecraft **1.8.9** nhẹ, thân thiện PvP: tăng FPS, tắt hiệu ứng thừa, HUD tuỳ chỉnh, menu **Right Shift** kiểu Badlion, điều khiển camera/menu bằng **phím mũi tên** (như Minecraft PE / Bedrock), hỗ trợ OptiFine và cài thêm mod.

> **Trạng thái:** v1.0.0 – khung hoàn chỉnh, **chưa được build/chạy thử trên máy thật** (môi trường tạo repo không tải được Minecraft/Forge). Lần build đầu có thể cần sửa vài chỗ – xem mục [Khắc phục sự cố](#khắc-phục-sự-cố). Mở issue nếu gặp lỗi.

## Tính năng

| Nhóm | Chức năng |
|---|---|
| **Optimization** | Bỏ kiểm tra lỗi GL mỗi draw call · giới hạn FPS khi cửa sổ bị ẩn · ẩn entity ở xa · JVM flags (G1GC) và IPv4/DNS cache do installer đặt sẵn |
| **Effects** (OptiFine không có) | Bật/tắt: particle khi đào · particle khi phá block · particle đánh (crit/sharpness) · rung camera khi bị đau · lửa che màn hình · overlay dưới nước · vết nứt block · bóng entity |
| **HUD** | FPS · CPS · Ping · Toạ độ · Hướng · RAM · Đồng hồ · Keystrokes · Armor · Potion – chỉnh màu/size/nền, **kéo thả** vị trí trong *Edit HUD* |
| **PvP** | Keystrokes, CPS, Armor/Potion status, Auto Sprint, tắt particle đánh |
| **Controls** | `←↑↓→` xoay camera (tốc độ chỉnh được) · `←↑↓→` di chuyển giữa các nút menu, `Enter` để chọn |
| **Mod** | Dựa trên Forge 1.8.9 → bỏ mod Forge vào thư mục `mods` của client (nút *Mods folder* trong menu) |

Nhấn **Right Shift** (đổi được trong Options › Controls) để mở menu. Nút **Karot Menu** cũng có ở menu chính và menu tạm dừng.

Không có tính năng gian lận (reach, killaura, v.v.) – client này nhằm vào hiệu năng và tiện ích hợp lệ.

### Về "tối ưu mạng"
Client không thể giảm độ trễ của server. Những gì có sẵn: ưu tiên IPv4 (tránh timeout IPv6 khi kết nối), cache DNS 60 s, Netty native transport của 1.8.9, và HUD Ping để theo dõi.

## Cài đặt (người chơi)

1. Tải `KarotInstaller.jar` ở trang [Releases](../../releases) (cần Java 8+).
2. Chạy installer (nhấp đúp, hoặc `java -jar KarotInstaller.jar`). Nó sẽ:
   - tải Forge 1.8.9 từ Maven chính thức và tạo version `Karot-1.8.9`,
   - đặt `KarotClient.jar` vào thư mục game riêng `.minecraft/karot-client/mods`,
   - tạo profile **Karot Client** trong Minecraft Launcher với JVM flags đã tối ưu.
3. Mở Minecraft Launcher → chọn profile **Karot Client** → Play (launcher tự tải 1.8.9 nếu chưa có).

CLI: `java -jar KarotInstaller.jar --cli [--dir <.minecraft>] [--optifine <OptiFine.jar>]`

Dùng Prism/MultiMC? Tạo instance 1.8.9 + Forge 11.15.1.2318, rồi bỏ `KarotClient-x.y.z.jar` vào `mods`.

### OptiFine
OptiFine **không được phân phối lại** (giấy phép của nó cấm), nên repo này không chứa file OptiFine. Cách dùng:
- tải *OptiFine 1.8.9 HD U M5* từ <https://optifine.net/downloads>,
- chọn file đó trong installer (ô *OptiFine jar*) – hoặc tự bỏ vào `.minecraft/karot-client/mods`.

Karot chạy được cả khi không có OptiFine.

## Build từ source

Cần JDK 8 và 17 (Gradle chạy bằng 17, game được biên dịch bằng toolchain Java 8).

```bash
./gradlew build                       # -> build/libs/KarotClient-<version>.jar
./gradlew runClient                   # chạy thử trong môi trường dev
./gradlew -p installer shadowJar -PclientJar=$PWD/build/libs/KarotClient-1.0.0.jar   # -> installer/build/libs/KarotInstaller-1.0.0.jar
```

CI (`.github/workflows/build.yml`) build cả hai và đính kèm vào Release khi bạn push tag `v*` (vd. `git tag v1.0.0 && git push --tags`).

## Cấu trúc

```
src/main/java/dev/karot/client/
  KarotClient.java      entry point (Forge @Mod, Right Shift keybind)
  ClientEvents.java     toàn bộ Forge event hook
  module/               Module, ModuleManager, các module (Performance, Effects, ArrowControls, AutoSprint)
  hud/                  HudModule + các phần tử HUD
  gui/                  ModMenuScreen (menu), HudEditorScreen (kéo thả HUD)
  input/MenuNavigator   điều hướng nút bằng phím mũi tên
  mixin/                Mixin vào Minecraft / EffectRenderer / EntityRenderer / RenderGlobal / GuiScreen
  config/ConfigManager  lưu .minecraft/karot-client/config/karot-client.json
installer/              installer Swing + CLI (Gradle project riêng)
```

Thêm module mới: tạo class kế thừa `Module` (hoặc `HudModule`), thêm `Setting`, đăng ký trong `ModuleManager.init()`. Menu, config tự nhận.

## Khắc phục sự cố

- **Không resolve được `org.spongepowered:mixin:0.7.11-SNAPSHOT` / plugin loom:** repo Sponge/Essential hay đổi địa chỉ – kiểm tra `settings.gradle.kts` và `build.gradle.kts`.
- **Mixin báo "target not found" trong log:** tên method/class có thể khác khi chạy cùng OptiFine. `defaultRequire = 0` nên game vẫn chạy, chỉ riêng tính năng đó không hoạt động; mở issue kèm `latest.log`.
- **Điều hướng mũi tên không hoạt động ở một màn hình:** cố ý tắt ở màn hình có ô nhập chữ / danh sách cuộn (chat, server list, video settings…) vì ở đó phím mũi tên đã có nghĩa khác.

## Pháp lý

Karot Client không phải sản phẩm của Mojang/Microsoft và không liên kết với họ. Repo không chứa mã nguồn hay file của Minecraft, và không chứa OptiFine. Code của dự án theo giấy phép [MIT](LICENSE).

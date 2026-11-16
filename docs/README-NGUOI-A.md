# Bàn giao người A — phiên chơi, checkpoint và build

Phần này triển khai từ [phân công 5 người](README-LO-TRINH.md). Người dùng đảm nhận **A**. Các tài liệu định hướng còn lại ghi nhận thời điểm khảo sát trước triển khai; xem file này để biết hành vi hiện tại.

## Chức năng đã triển khai

- Menu `PLAY` bắt đầu phiên; `CONTINUE` chỉ xuất hiện khi còn phiên chưa kết thúc. `NEW GAME` luôn tạo phiên mới.
- `Esc` hoặc `S` trong màn chơi tạm dừng vào menu; `Esc` trong menu tiếp tục phiên. Chuyển sang túi/NPC cũng ngừng cập nhật thế giới như trước.
- HP hết, player inactive hoặc rơi quá đáy map dẫn tới màn thua. `Enter` thử lại checkpoint, `Esc` về menu. Thua được ưu tiên nếu player và mục tiêu chết cùng tick.
- Rat khởi đầu là mục tiêu hoàn thành tạm. Dummy và loot không nằm trong điều kiện thắng. Khi animation chết của Rat hoàn tất, màn kết quả xuất hiện; `Enter` chơi mới.
- Mỗi retry dựng lại PlayState/player/Soul/enemy/VFX/camera và panel inventory/thợ rèn/kim hoàn, đồng thời gắn lại `Enemy.p`, `Npc.p`, drop map. Không dùng lại object gameplay cũ.
- Checkpoint RAM ban đầu ở trại. Dữ liệu người chơi được sao chụp, nên mất máu, nhận tiền hoặc sửa đồ sau checkpoint sẽ được hoàn tác khi retry. Cooldown, các trạng thái hiệu ứng và đạn được reset.
- Snapshot giữ level/EXP/stats, coin/gem, inventory/filter, slot trang bị, durability, gem socket, roll modifier, passive đã mở, rank/mở khóa/gán active skill và năng lượng Soul. Bản chụp không dùng chung các món đồ mutable với phiên chạy.
- Bộ chơi thường có kiếm cấp 1 được trang bị, máu/shield/stamina đầy và 0 coin; đồ test cũ chỉ xuất hiện khi bật `-Ddaden.debugLoadout=true`. Vật liệu thử ở thợ rèn cũng chỉ bật trong chế độ này.
- Input bàn phím được đưa vào hàng đợi rồi xử lý ở game thread, bỏ key repeat, giữ được tap ngắn; đổi màn xóa hành động còn giữ. Mất focus xóa input và pause. Swing khởi động trên EDT.

## Chạy, kiểm thử và đóng gói

Tại thư mục repo, dùng JDK 25 và PowerShell:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1 -Run
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1 -Test
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1 -Test -Package
```

`Bypass` chỉ áp dụng cho tiến trình PowerShell này, không đổi execution policy của máy. Mỗi lần build tạo thư mục mới `build/session-<id>`, không dùng class cũ và không xóa thư mục đang có. Script báo đường dẫn ở cuối. Trong thư mục `DaDenAdventure` được tạo, chạy `play.cmd`; giữ JAR, `lib/` và `Music/` cùng nhau. Tài nguyên runtime được nhúng vào JAR, bản vẽ PSD không đóng gói. Máy nhận vẫn cần Java 25; đây chưa phải bộ cài kèm JVM.

`-Test -Package` chạy test hai lần: từ class vừa biên dịch và từ JAR trong chính thư mục phát hành (không có `src/` hay `res/` ngoài JAR). Bộ test không cần thiết bị âm thanh và bao gồm dựng hình kết quả. Không đưa test class vào JAR phát hành.

Để dùng loadout thử, thêm `-Ddaden.debugLoadout=true` vào lệnh `java` trước `-cp`. Không dùng loadout này để đánh giá cân bằng.

## API dành cho C và D

Các API sau được gọi từ luồng update của game. Không gọi chúng trong `draw()` hoặc listener UI tự tạo.

### Mục tiêu cuối màn

Sau khi spawn boss/đợt cuối:

```java
playState.setCompletionTargets("Danh bai ke canh giu", java.util.List.of(boss));
```

Đối tượng phải là `Enemy` hoặc `FlyingEnemy`, nằm trong thế giới được cập nhật, và cuối vòng đời đặt `active = false`. Không chỉ xóa enemy còn active khỏi list. Đây là mục tiêu **cuối màn**, không dùng cho từng wave trung gian; C/D tự quản lý wave, rồi đăng ký mục tiêu cuối. `StateManager.completeLevel()` cũng có thể được gọi cho điều kiện hoàn thành riêng; hàm chống gọi lặp và xử lý ưu tiên thua.

### Checkpoint giữa màn

```java
smg.activateCheckpoint("Truoc boss", spawnX, spawnY, fresh -> {
    fresh.enemyList.clear();
    // Tạo lại enemy/trigger/tiến trình đúng mốc này bằng object mới.
    Rat target = new Rat(fresh.gp, 2000, 800, 200, 200, 1);
    fresh.enemyList.add(target);
    fresh.setCompletionTargets("Danh bai muc tieu", java.util.List.of(target));
});
```

Ngay lúc gọi, API chụp dữ liệu player và tọa độ respawn. Callback chạy khi retry, sau khi player mới đã được khôi phục, trước khi dựng lại các panel. Callback phải dựng **thế giới đúng checkpoint**, bao gồm wave, cờ nhận thưởng, trigger và mục tiêu cuối; tuyệt đối không giữ player/enemy/PlayState của lần cũ trong closure. Các giá trị immutable như ID và tọa độ có thể giữ.

Map nền mặc định được dựng lại trước callback. Nếu checkpoint thuộc map mới, D phải cấu hình lại tiles/map/NPC/VFX tương ứng trong callback hoặc một hàm dựng thế giới dùng chung. Hiện chưa có tự động snapshot mọi map tùy ý. Không gọi `activateCheckpoint` từ chính callback phục hồi.

Đặt checkpoint ở vùng an toàn, sau khi đã commit phần thưởng trước đó. Nếu muốn hồi đầy, hồi tài nguyên **trước** khi chụp. API giữ nguyên HP/Soul tại thời điểm chụp, không tự tặng thêm đồ hay tiền. Tránh gọi mỗi tick đứng trong vùng; trigger chỉ kích hoạt một lần khi tới mốc mới. Chính sách rollback này ngăn giữ loot của lần thất bại rồi hồi sinh nguồn loot để nhân đôi.

## Phần phối hợp với B/E

- B tiếp tục luật i-frame, damage và cast; A chỉ chặn vòng update khi đã thua, chưa thay công thức chiến đấu.
- E điều chỉnh bộ khởi đầu nếu cần, cấp phần thưởng chắc chắn cho nâng cấp đầu và xử lý stack overflow/giao dịch. `Equipment.copyExact()` dành cho snapshot; constructor copy dùng tạo template vẫn giữ hành vi roll cũ.
- Snapshot của loại item mới cần thêm copier trong `PlayerCheckpoint`; loại không được hỗ trợ sẽ báo lỗi rõ, không âm thầm làm mất dữ liệu. Snapshot stats hiện hợp lệ vì `EntityStats` chỉ có trường primitive; khi thêm field object phải bổ sung cách sao chép.
- NPC và Enemy vẫn giữ static reference để tương thích code cũ, nhưng luôn được gắn lại khi tạo phiên. Nếu B/C chuyển chúng thành instance reference, giữ bộ test retry để xác nhận.

## Kiểm chứng và phần còn lại

Test tích hợp tại `tests/GameStates/SessionIntegrationTest.java` kiểm tra chơi mới, pause/resume, retry ba lần, rollback đồ/coin, không reroll, slot skill, đúng player trong ba panel, chuyển NPC/túi sau retry, thắng khi còn loot, ưu tiên thua và render ngoài màn hình.

Kiểm thử JAR đã phát hiện và dẫn tới sửa đường dẫn `/statusbar` thành `/Statusbar` trong HealthBar: Windows filesystem bỏ qua hoa/thường, còn JAR yêu cầu đúng tên.

Kiểm tra cửa sổ thật bằng computer-use bị từ chối quyền truy cập ứng dụng `javaw`. Chưa xác nhận bằng thao tác GUI thực tế, playtest người mới, âm thanh, hiệu năng hoặc máy khác. Đóng gói chưa biến prototype thành chương 10 phút: boss, encounter/hướng dẫn, cân bằng Soul và phần thưởng vẫn cần B/C/D/E hoàn thiện. Các settings volume/FPS/rung cũ cũng chưa được nối toàn bộ; cần xử lý trước bản nộp cuối.

T01 phần build/loadout và T02 đã có triển khai cùng test. T08 phần hook thắng và T10 phần script đóng gói đã sẵn sàng; nghiệm thu chương hoàn chỉnh và diễn tập cả nhóm vẫn phụ thuộc các phần nội dung còn lại.

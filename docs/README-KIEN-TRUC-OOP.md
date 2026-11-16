# Kiến trúc OOP: hoàn thiện theo từng đường đi của game

[Về README chính](../README.md) · [Các vấn đề trong code hiện tại](README-HIEN-TRANG.md)

Giảng viên yêu cầu dùng Java, chưa yêu cầu một số lượng pattern hoặc sơ đồ cụ thể. Vì vậy, ưu tiên **một game chạy được và các lớp có trách nhiệm giải thích được**. Các lớp mang tên mới dưới đây là đề xuất, chưa tồn tại trong repo. Không phải làm hết chúng trước 30/11.

## 1. Hiểu kiến trúc đang có

Luồng chính hiện tại:

```mermaid
flowchart TD
    A[main.initiator] --> B[gamepanel]
    B --> C[StateManager]
    C --> D[PlayState]
    C --> E[Menu / Inventory / NPC UI]
    D --> F[Playertest và entities]
    D --> G[TrainingGroundMap và TileManager]
    F --> H[states.State: hành động]
    F --> I[EntityStats / Inventory / Skill managers]
```

Hai hệ state phải phân biệt:

- `GameStates.GameState`: người chơi đang ở màn nào; điều phối update/draw cho menu, chơi, túi đồ.
- `states.State`: một thực thể đang làm gì; chạy, đánh, nhảy, trúng đòn, chết.

Giữ cách phân chia này. Khi thêm màn thua hoặc kết quả, dùng hệ thứ nhất; khi thêm đòn boss, dùng trạng thái hành động hoặc một AI nhỏ riêng. Không gộp menu và animation vào một enum khổng lồ.

## 2. Việc kiến trúc tối thiểu phải làm trong hai tuần

### A. Có một nơi chịu trách nhiệm tạo và reset phiên chơi

Có thể thêm `GameSession` để giữ player, map, tiến trình màn và checkpoint, hoặc trước mắt dùng một hàm khởi tạo phiên tập trung trong `StateManager`. Chọn cách ít xáo trộn hơn nhưng phải có một đường reset duy nhất.

Phân biệt ba hành động:

- `resume`: quay lại cùng phiên đang tạm dừng.
- `retryCheckpoint`: phục hồi trạng thái đã chốt tại checkpoint, dựng lại cuộc chạm trán cần chơi lại.
- `newGame`: tạo phiên hoàn toàn mới từ bộ khởi đầu chuẩn.

Trong reset phải xử lý player, HP/stamina/Soul, action state, hitlist, cooldown, hitstop/timestop, enemy, projectile, loot, particle/VFX, camera, input và tiến trình encounter. Các panel inventory/NPC phải được tạo lại hoặc gắn với dữ liệu mới. Kiểm tra `Enemy.p` và `Npc.p` static; hướng bền vững là truyền player/session đúng vào đối tượng thay cho lưu static.

Đừng chỉ đặt lại `player.active = true` hoặc chuyển menu về `playstate`. Cũng đừng thay player mà để Soul/panel tiếp tục giữ owner cũ. Một bài kiểm tra quan trọng: chạy mới → chết → thử lại → nói chuyện NPC → mở túi → đánh quái, lặp ba lần và vẫn cùng một phiên dữ liệu.

### B. Tách luật trúng đòn khỏi hiệu ứng hiển thị

Đường đích mong muốn:

```mermaid
flowchart LR
    A[AttackContext: thông tin đòn] --> B[Kiểm tra có được trúng]
    B --> C[Tính HitResult]
    C --> D[Áp dụng lên HP / shield]
    D --> E[Phản hồi: text / âm thanh / VFX]
```

Bắt đầu từ `DamageCal` hiện có, không viết lại toàn bộ combat. Đề xuất trả `HitResult` chứa sát thương lên shield/HP, crit, block và trạng thái có chấp nhận đòn hay không, thay vì phụ thuộc `lastHitCrit/lastHitBlocked` static. Kết quả phải được giữ riêng cho từng đòn, nhất là khi passive gây thêm sát thương.

Nhóm cần ghi rõ luật shield trước khi sửa: hiện cách tính trong `DamageCal` khác giữa shield và HP. Không vô tình đổi công thức trong một PR chỉ định tách lớp. Kiểm tra i-frame trước khi trừ tài nguyên; xác định chống choáng có phải một bộ đếm riêng không.

Projectile nên giữ thông tin đòn tại lúc phóng theo chính sách đã chọn, thay vì bất ngờ lấy hệ số của hành động mới của owner. Với scope ngắn, chỉ cần các trường dữ liệu cần thiết; chưa cần hệ event tổng quát.

### C. Luật vật phẩm phải dùng được ngoài panel

`UpgradePanel` đang chứa cả điều kiện, chi phí, kết quả nâng cấp và giao diện. Khi sửa giao dịch dùng trong demo, đưa luật đó vào một lớp như `UpgradeService` hoặc một đối tượng nghiệp vụ phù hợp. Panel nhận kết quả để hiển thị thông báo.

Một giao dịch phải kiểm tra đủ điều kiện trước, sau đó áp dụng đúng một lần: đủ coin, đủ vật liệu, món hợp lệ, chưa chạm giới hạn. Thất bại do thiếu tài nguyên không được trừ một phần; nhấn đúp không gây số dư âm. Tương tự, `Inventory` phải báo rõ nhận đủ, nhận một phần hay từ chối, giữ nguyên lượng vật phẩm còn dư.

Đây là cách dùng đóng gói có ích: bảo vệ quy tắc của inventory và trạng thái sức khỏe. Không cần đổi mọi trường `public` trong 119 file thành getter/setter trong một lần.

## 3. Quy tắc cho hệ thống mới

- **`PlayState` điều phối**, tránh tiếp tục nhét toàn bộ luật boss, giao dịch và lưu file vào `update()`.
- **Map/encounter quản lý mục tiêu**, đánh dấu đã bắt đầu/đã hoàn thành; phát thưởng một lần. Đếm kẻ địch còn sống thuộc encounter, không đếm toàn bộ `enemyList` đang chứa loot.
- **UI gửi yêu cầu**, không âm thầm thay đổi nhiều thuộc tính rải rác. Thông báo thất bại cần lý do cụ thể: thiếu stamina, thiếu vật liệu, túi đầy.
- **`draw()` dùng để vẽ**, không làm nơi trừ máu, mở kỹ năng hoặc phát thưởng. Các hiệu ứng trang trí nên cập nhật theo nhịp update đã chọn.
- **Dữ liệu mẫu khác dữ liệu từng món:** `ItemRegistry` giữ template; trang bị của người chơi phải là instance độc lập. Sửa một món không được đổi món cùng ID trong túi hoặc template.
- **Kế thừa khi đúng quan hệ**, composition khi chỉ dùng lại khả năng. `Npc extends VFXDraw` và `Soul extends Particle` đang thuận tiện cho render, nhưng về lâu dài có thể tách phần vẽ khỏi logic; đây không phải việc bắt buộc của bản tháng 11.

## 4. Swing, input và thời gian

Theo [tài liệu Swing của Oracle](https://docs.oracle.com/javase/tutorial/uiswing/concurrency/dispatch.html), thao tác Swing thông thường phải ở Event Dispatch Thread (EDT), và công việc trên EDT cần ngắn để giao diện không bị chặn. Đối chiếu repo: khởi tạo cửa sổ, input và game loop hiện chưa có một chính sách thread thống nhất.

Đề xuất giữ loop hiện có trong giai đoạn này, nhưng quy định **game thread là nơi thay đổi trạng thái gameplay**. Listener nhận phím/click rồi gửi sự kiện hoặc snapshot qua cơ chế đồng bộ phù hợp; game thread xử lý ở đầu tick. Xóa trạng thái phím khi mất focus và phân biệt “vừa nhấn” với “đang giữ”. Không dùng vài biến `volatile` như thay thế cho tính nguyên tử của toàn bộ giao dịch.

`update()` và `paintComponent()` hiện đồng bộ trên panel: đây là cơ chế đã có, cần hiểu trước khi sửa. Không bỏ khóa rồi cho EDT đọc trực tiếp `ArrayList` đang bị thay đổi. Nếu cần cải thiện, render đọc snapshot hoặc dùng cơ chế bảo vệ nhất quán. Chưa cần chuyển sang engine hay ECS.

Các cooldown/animation hiện dùng tick với giả định 60 update/giây. Khi đo thấy game chậm theo FPS, có thể sửa loop sang bước thời gian cố định có accumulator, giới hạn số bước bù mỗi lượt và không tích nợ thời gian khi pause. **Số update, số repaint được yêu cầu và số frame thực vẽ là ba đại lượng khác nhau.** Không đổi đồng loạt toàn bộ state sang delta time ngay trước hạn nộp.

## 5. Pattern có giá trị trong repo

- **State — đã có:** `states.State` và các lớp con. Chứng minh bằng một luồng chuyển trạng thái có điều kiện rõ, `exit/enter` được gọi đúng, state chết không tùy ý bị thay bằng đánh.
- **Registry và factory đơn giản — đã có:** `ItemRegistry.createItem`. Đây không mặc nhiên là GoF Factory Method. Tham số `level` đang kiêm số lượng cho material/gem; tách API theo ý nghĩa khi sửa phần đó để tránh lặp lỗi đồ test.
- **Strategy — chỉ thêm nếu có nhu cầu:** boss và quái có thể dùng `EnemyBehavior` nếu nhiều hành vi cần thay thế. Hai quái đơn giản chưa bắt buộc có tầng strategy riêng.
- **Observer — callback hiện có là điểm bắt đầu:** `PassiveSkillManager.notifyOnHitEnemy` và `handleIncomingDamage` có thể tiến tới listener. Chưa cần event bus toàn game cho một chương ngắn.

Một thiết kế OOP tốt phải cho thấy thay một hành vi có phạm vi ảnh hưởng nhỏ và bảo vệ được dữ liệu. Không lấy số interface, số lớp hoặc số pattern làm chỉ tiêu.

## 6. Map và dữ liệu nội dung

`TileManager` hiện dùng kích thước 50×50 và quy ước layer 2 là nền va chạm. `PlayState` đang nạp tileset/TMX trực tiếp. Khi màn đầu cần thêm map, gom cấu hình vào một điểm như `MapDefinition`: đường dẫn, layer collision, điểm spawn, trigger, enemy và phần thưởng.

Đầu tiên dùng cấu hình Java nhỏ cũng được; TMX/CSV vẫn là dữ liệu. Nếu tăng kích thước, đọc kích thước từ dữ liệu và kiểm tra giới hạn thay vì chỉ sửa camera. Cần hiểu GID/offset tileset; loader hiện bỏ các bit flip khi đọc TMX, chưa thể coi là hỗ trợ đầy đủ mọi tính năng của Tiled.

## 7. Save/load: sau khi checkpoint đã chạy ổn

Bản tháng 11 không bắt buộc lưu ra đĩa. Checkpoint trong RAM và nút chơi lại là ưu tiên. Nếu làm save sau đó, lưu `SaveData` độc lập gồm phiên bản schema, map/checkpoint ID, tiến trình, level/EXP, tài nguyên, vật phẩm với thuộc tính đã roll, slot trang bị và kỹ năng đã mở/gán.

Không lưu nguyên object graph `gamepanel → PlayState → player → gp`, thread, Clip, ảnh hoặc VFX. Không gọi factory random để dựng lại toàn bộ món đồ rồi làm mất substat đã roll. Tách việc đọc dữ liệu, kiểm tra hợp lệ và dựng lại runtime. Một định dạng đơn giản bằng API Java sẵn có đủ cho bản đầu; không bắt buộc thêm thư viện.

## 8. Thứ tự refactor an toàn

1. Ghi lại hành vi hiện tại và case lỗi cần sửa.
2. Tách đúng phần đang cản tính năng: tạo phiên, xử lý hit hoặc giao dịch vật phẩm.
3. Giữ API chuyển tiếp nếu giúp giảm số file phải đổi cùng lúc.
4. Kiểm thử tình huống quan trọng, tích hợp ngay vào bản chạy chung.
5. Đổi tên `Playertest`, `gamepanel`, package viết hoa và các tên chưa rõ sau khi luồng chính ổn, bằng PR nhỏ riêng. Không mass-rename trong lúc cả 5 người sửa gameplay.

Nếu một đề xuất kiến trúc không giúp hoàn thành màn chơi, sửa lỗi hoặc trình bày rõ trách nhiệm lớp, đưa nó vào backlog sau tháng 11.

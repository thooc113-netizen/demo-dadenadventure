# Hiện trạng: từ prototype nhiều hệ thống đến một game hoàn chỉnh

[Về README chính](../README.md) · [Bước tiếp theo: định hướng game](README-DINH-HUONG-GAME.md)

Khảo sát ngày 16/11/2026 bằng đọc mã nguồn và biên dịch toàn bộ 119 file Java bằng JDK 25.0.5, kết quả thành công. Chưa chơi thử trực tiếp; dưới đây phân biệt những gì code thể hiện với vấn đề cần kiểm chứng bằng chạy game.

## 1. Nền móng đáng giữ

**Vòng lặp và màn hình.** [`gamepanel`](../src/main/gamepanel.java) cập nhật và yêu cầu vẽ với mục tiêu 60 lần/giây. [`StateManager`](../src/GameStates/StateManager.java) quản lý menu, màn chơi, inventory, thợ rèn, thợ kim hoàn và nhạc. Đây là nền tốt để thêm luồng hoàn thành/chơi lại.

**Nhân vật có nhiều hành động.** [`Playertest`](../src/entities/Playertest.java) kết hợp các state chạy, nhảy, đánh thường, đánh trên không, né và kỹ năng. [`State`](../src/states/State.java) có `enter`, `exit`, `update`, `getCurrentFrame`. Đây là ví dụ State pattern có giá trị cho môn OOP, cần hoàn thiện luật chuyển trạng thái hơn là thêm tiếp nhiều state.

**Chiến đấu đã có chuỗi xử lý.** [`PlayState`](../src/GameStates/PlayState.java), [`DamageCal`](../src/entities/DamageCal.java), [`Entity`](../src/entities/Entity.java) và [`Projectile`](../src/entities/Projectile.java) xử lý hitbox, danh sách mục tiêu đã trúng, crit, giáp, block, energy shield, knockback và chết. Đã có damage text và hitstop.

**Tiến trình sức mạnh đã có nhiều thành phần.** [`EntityStats`](../src/entities/EntityStats.java) có level/EXP; [`DropItemGenerate`](../src/entities/DropItemGenerate.java) cấp EXP và sinh loot khi được gọi từ luồng chết. Inventory, equipment, upgrade, repair/salvage, reforge và socket đã có mã xử lý. Đây là nền cần cân bằng và kiểm tra giao dịch, chưa thể suy ra cả hệ thống kinh tế đã hoàn chỉnh.

**Kỹ năng chủ động và bị động.** [`ActiveSkillManager`](../src/Skill/ActiveSkillManager.java) có 3 ô trang bị, hiện đăng ký `DarkBlister` và `NecroBall`. [`PassiveSkillManager`](../src/Skill/PassiveSkillManager.java) có đồ thị node, điều kiện mở và callback chiến đấu; `MAX_NODES = 140` là kích thước hệ thống, không phải bằng chứng 140 lựa chọn đã cân bằng.

**Soul và phần trình bày có thể thành bản sắc.** [`Soul`](../src/entities/Soul.java), [`SoulRelease`](../src/states/SoulRelease.java), [`SoulAtk`](../src/entities/SoulAtk.java) đã gắn năng lượng với ánh sáng, hút mảnh hồn và đòn tấn công. Map có parallax và ánh sáng động; [`GetImageClass`](../src/entities/GetImageClass.java) đã cache nhiều sprite bằng trường static, không nên mặc định rằng mọi animation đều tải lại từ đĩa.

## 2. Nội dung hiện được nối vào màn chơi

[`PlayState` constructor](../src/GameStates/PlayState.java) tạo `TrainingGroundMap`, nạp các tileset và các layer từ `res/Map/TrainingGround/GAY.tmx`, rồi gọi `spawnMob()`.

[`TrainingGroundMap.spawnMob()`](../src/Map/TrainingGroundMap.java) hiện tạo **3 Dummy và 1 Rat cấp 1**. Có lớp [`Bat`](../src/entities/Bat.java) và [`FlyingEnemy`](../src/entities/FlyingEnemy.java), nhưng Bat không nằm trong danh sách spawn khởi đầu này. `EnemyTier.BOSS` có tồn tại, song một nhãn tier chưa tạo thành boss có hành vi riêng.

Các đường dẫn CSV trong `TrainingGroundMap` không phải tuyến nạp map đang dùng ở constructor `PlayState`. Khi làm màn mới, đi từ luồng TMX thật sự đang chạy, tránh sửa dữ liệu không được gọi.

**Kết luận:** repo hiện gần với một phòng thử cơ chế có nhiều công cụ RPG. Khoảng trống lớn nhất là thiết kế cuộc chạm trán và vòng chơi trọn vẹn, không phải thiếu thêm danh mục vật phẩm.

## 3. Những điểm chặn bản chơi hoàn chỉnh

### A. Chết và kết thúc chưa thành luồng sản phẩm — ưu tiên P0

Trong [`DeadState.update()`](../src/states/DeadState.java), hết animation sẽ đặt `active = false`. Chưa thấy cơ chế đưa người chơi tới màn thua và phục hồi một phiên chơi sạch. Nút PLAY trong [`MenuState`](../src/GameStates/MenuState.java) chỉ chuyển sang `smg.playstate` đang tồn tại.

Chưa tìm thấy luồng checkpoint, victory, new game/reset hoặc save/load hoàn chỉnh trong `src/`. Cần bổ sung điều kiện thắng, màn kết quả và chơi lại; checkpoint trong RAM đủ cho bản ngắn tháng 11. Lưu ra đĩa là hạng mục sau, trừ khi nhóm còn thời gian.

### B. Bộ khởi tạo vẫn mang tính thử nghiệm — ưu tiên P0

`Playertest` khởi tạo HP bằng 1/5 máu cơ bản, shield 50, thêm 10.000 coin và nhiều vật phẩm. Đặc biệt `ItemRegistry.createItem(1, 100)` tạo trang bị **cấp 100**, không phải 100 món: tham số thứ hai được diễn giải khác nhau theo loại vật phẩm.

Tách cấu hình chơi thật và cấu hình test trước khi cân bằng. Người thử phải bắt đầu cùng một bộ đồ thấp cấp; phát đồ mạnh thủ công sẽ che lỗi độ khó và kinh tế.

### C. Luật miễn sát thương cần thống nhất — ưu tiên P0

`Entity.takeDamage()` trừ shield/HP trước phần kiểm tra `invinciblecounter`; điều kiện này hiện ảnh hưởng phản ứng hit và bộ đếm, không chặn việc trừ máu ngay đầu hàm. `Projectile.canHit()` cũng không kiểm tra bộ đếm đó. Không nên mặc định “đã có biến invincible” nghĩa là đã có i-frame đúng thiết kế.

Nhóm cần chốt bộ đếm dùng cho miễn sát thương hay chống choáng, rồi thử né xuyên đòn, nhiều nguồn sát thương cùng tick và chuỗi bị đánh. Đây là kết luận từ đường code; mức ảnh hưởng khi chơi chưa được đo.

### D. Reset có thể giữ tham chiếu phiên cũ — ưu tiên P0 khi làm chơi lại

[`Enemy.p`](../src/entities/Enemy.java) và [`Npc.p`](../src/NPC/Npc.java) là static và chỉ lấy player khi đang null. Nhiều panel giữ player từ constructor. Chỉ gán một `PlayState` mới sẽ không tự đảm bảo mọi nơi dùng nhân vật mới.

Khi triển khai restart, kiểm tra cả quái, NPC, inventory UI, Soul, projectile và map. Mục tiêu là một phiên mới độc lập; xem phương án tối thiểu trong [kiến trúc](README-KIEN-TRUC-OOP.md).

### E. Inventory có trường hợp làm mất phần dư — ưu tiên P0 nếu dùng vật liệu

[`Inventory.addItem()`](../src/items/Inventory.java) gộp `Material` bằng `Math.min(maxStack, tổng)` rồi trả `true`; phần vượt stack chưa được giữ lại. `shouldAutoCollect()` loại trường hợp túi đầy trước khi xét khả năng gộp, còn vật liệu không thuộc hai nhánh auto-collect equipment/consumable.

Cần kiểm tra rõ nhặt vật liệu khi đứng chạm vật rơi, túi đầy và stack gần đầy; xác định chính sách giữ phần dư ở mặt đất hoặc tạo stack mới. Phần clamp làm mất lượng vượt giới hạn là thấy được từ code; trải nghiệm nhặt đồ cần chạy thử cả luồng.

## 4. Rủi ro nên xử lý theo phạm vi demo

- **Cài đặt chưa nối tới hệ thống:** `volume`, `showFPS`, `screenShake` hiện được dùng trong `MenuState`; chưa thấy nơi áp dụng chúng ngoài menu. Nối setting thật hoặc ẩn lựa chọn chưa hoạt động trong bản phát hành.
- **Input và luồng Swing:** `KeyHandler` ghi các boolean và gọi xử lý menu từ event thread; `gamepanel` cập nhật ở thread khác. `update()` và `paintComponent()` có `synchronized`, nhưng điều đó không bao phủ mọi ghi input. Chưa thấy reset phím khi mất focus. Test giữ phím → Alt-Tab → quay lại; không kết luận game đã crash do race khi chưa tái hiện.
- **Thời gian game phụ thuộc số update:** cooldown, stamina và animation dùng tick. Loop hiện không có accumulator bù các tick bị lỡ; chạy chậm có thể làm thời gian trong game chậm theo. Bộ đếm `frames` của loop chưa phải số khung thực tế đã được Swing vẽ.
- **Sát thương dùng trạng thái hiện tại:** `DamageCal` đọc `attacker.currentstate.dmgmulti` và lưu cờ kết quả trong static. Projectile sống qua nhiều state cần được kiểm tra để tránh sát thương đổi theo hành động mới của chủ sở hữu.
- **Danh sách lẫn trách nhiệm:** `enemyList` chứa cả quái lẫn vật rơi; code phải loại `DropItem` ở nhiều nơi. Khi làm mục tiêu “diệt hết quái”, không dùng `enemyList.isEmpty()` vì coin/loot còn ở đó.
- **Âm thanh:** `SpotifyState` là trình phát MP3 local qua JLayer, không phải tích hợp dịch vụ Spotify. Không cần mở rộng nó trong lịch hai tuần.

## 5. Thứ tự giải quyết

1. Chốt cấu hình chơi thật, build thống nhất và một vòng thắng/thua/chơi lại.
2. Chốt luật hit/né/Soul, sửa các trường hợp mất tài nguyên dùng trong demo.
3. Tạo một tuyến encounter và một boss có tín hiệu báo đòn.
4. Cho người ngoài nhóm chơi, sửa phần khiến họ không hiểu hoặc thấy không công bằng.
5. Chỉ mở rộng hệ thống sau khi đạt tiêu chí của [bản tháng 11](README-LO-TRINH.md).

Không cần tổng refactor 119 file trước khi có màn chơi. Mỗi lần tách lớp phải phục vụ một hành vi sắp làm hoặc một lỗi có thể kiểm tra.

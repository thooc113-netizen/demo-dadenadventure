# Hướng dẫn người C — quái, boss và cách làm trận đánh thú vị

[Về README chính](../README.md) · [Ảnh quái và nguồn tài nguyên](README-TAI-NGUYEN-QUAI.md) · [Phân công cả nhóm](README-LO-TRINH.md)

Tài liệu lập ngày **16/11/2026**, cho bản nộp cuối tháng 11 của nhóm 5 người. Đây là **hướng triển khai cho C**, chưa phải bàn giao tính năng đã làm xong. Đợt viết tài liệu này không thêm quái vào game và không sửa mã nguồn.

**Kết quả C cần giao: hai quái thường có vai trò khác nhau và một boss có hai đòn đọc được, né được, phản công được.** Đề xuất cụ thể: hoàn thiện Rat + Bat, sau đó dùng sprite Mimic đang có để làm boss. Chưa cần thêm hàng chục loại quái.

## 1. Đọc gì và phối hợp với ai?

Đọc [bàn giao B](README-NGUOI-B.md) trước để hiểu damage, i-frame và Soul; đọc [bàn giao A](README-NGUOI-A.md) để hiểu chết, mục tiêu cuối và retry. Xem [tài nguyên quái](README-TAI-NGUYEN-QUAI.md) khi chọn hình và cắt animation.

- **C sở hữu:** tạo hình lựa chọn, animation, AI, đòn đánh, báo đòn, khoảng nghỉ, hitbox và vòng đời quái/boss.
- **B phối hợp:** luật nhận damage, phản ứng trúng đòn, chống choáng, projectile và khả năng né của player. Dùng lại hệ thống B đã làm.
- **D phối hợp:** đặt quái, độ cao bay, địa hình, số lượng, wave và hướng dẫn. C giao từng loại quái hoạt động độc lập; D tạo cuộc chạm trán.
- **A phối hợp:** ghép vào `PlayState`, checkpoint, điều kiện thắng và bản build. Khi sửa file dùng chung, trao đổi trước để tránh hai người sửa cùng luồng.
- **E phối hợp:** lượng EXP/coin/loot, đồ khởi đầu và playtest. C không tự phát thêm thưởng bên cạnh death flow sẵn có.

Mọi tên và thông báo hiện trên màn hình tiếp tục dùng **tiếng Anh**. Giữ phông chữ hiện tại; README này không đề xuất thay giao diện chung.

## 2. Repo thực sự đang có gì?

### Đã có code và sprite

- [`Rat`](../src/entities/Rat.java) kế thừa [`Enemy`](../src/entities/Enemy.java), dùng chung `IdleState`, `WalkState`, `AtkNo1State`, `HitState`, `DeadState`. Sprite ở `res/Enemies/Rat/`.
- [`Bat`](../src/entities/Bat.java) kế thừa [`FlyingEnemy`](../src/entities/FlyingEnemy.java). Có bay, đuổi, tấn công, bị đánh và chuỗi rơi/chết; sprite ở `res/Enemies/Bat/`.
- [`TrainingGroundMap.spawnMob()`](../src/Map/TrainingGroundMap.java) hiện tạo **3 Dummy + 1 Rat**, chưa spawn Bat. [`PlayState`](../src/GameStates/PlayState.java) đang dùng Rat làm mục tiêu hoàn thành tạm.
- Rat và Bat hiện đều gọi `initMonsterStats(level, 10, 10, 1, 1)`: đây là chỉ số nền trong code, **chưa phải kết quả cân bằng**. Với đồ khởi đầu thật, cần đo số đòn giết quái; quái chết quá nhanh sẽ không kịp dạy người chơi đọc đòn.

### Đã có ảnh nhưng chưa có lớp quái

- **Mimic:** có idle đóng/mở/biến hình, opening, transform, walk, **hai attack**, hurt và death trong `res/Enemies/Mimic/`.
- **Slime:** có idle, walk, attack, hurt và death trong `res/Enemies/Slime/`.
- Khảo sát các file `.java` chưa thấy phần triển khai Mimic/Slime. Có ảnh trong thư mục không đồng nghĩa quái đã chạy được.

Vì vậy, **Mimic là ứng viên boss tiết kiệm công chuẩn bị hình ảnh nhất trong repo**. Cần xác minh nguồn/giấy phép ảnh với thành viên đã đưa chúng vào, như hướng dẫn trong tài liệu tài nguyên.

## 3. Bộ quái nên làm cho bản tháng 11

Các tên, hành vi và thời gian dưới đây là **đề xuất để thử**, chưa được lập trình hoặc xác nhận bằng playtest. Các số tick quy đổi theo mục tiêu 60 update/giây; khi máy chạy chậm, thời gian thực có thể khác.

### Rat — đối thủ dạy khoảng cách

**Hình:** dùng chuột xám sẫm hiện có, thân thấp, mõm nhô và đuôi dài. Giữ dáng ngồi chuẩn bị cắn khác rõ với dáng chạy. Xem [sprite Rat](README-TAI-NGUYEN-QUAI.md#rat).

**Vai trò:** tiến lại gần, dừng báo đòn, cắn một lần, nghỉ. Người mới học rằng đứng lì trước mặt quái sẽ bị đánh; né đúng lúc tạo cơ hội phản công.

- Phát hiện player → tiếp cận đến tầm cắn → **báo đòn 30 tick** → **gây sát thương 8 tick** → **hồi phục 30 tick** → quyết định tiếp.
- Trong báo đòn, hạ thân/ngẩng đầu bằng pose phù hợp; có thể giữ một frame lâu hơn. Không cần vẽ lại cả bộ ảnh.
- Khóa hướng khi bắt đầu báo đòn cho bản đầu. Player đi qua phía sau thì Rat cắn hụt; không xoay tức thì trong cửa sổ gây damage.
- Chỉ vùng miệng/phía trước gây damage; không dùng toàn bộ khung PNG làm vùng cắn.
- Sau cú hụt vẫn nghỉ đủ lâu. Rat không lập tức cắn lại chỉ vì collisionbox còn giao nhau.
- Mốc thử: chịu được khoảng **3–5 đòn kiếm thường** với bộ khởi đầu chuẩn. Chỉnh HP sau khi đo damage thực, không lấy số này làm công thức cứng.

**Nghiệm thu riêng:** một người mới nhìn thấy lần cắn đầu, tự né được một lần sau vài lần thử và giải thích được lúc nào nên đánh trả.

### Bat — đối thủ dạy quan sát độ cao

**Hình:** dùng dơi tím sẫm hiện có, hai cánh rộng và đầu nhỏ. Tạo pose khựng/thu cánh trước khi lao, khác nhịp vỗ cánh thường. Xem [sprite Bat](README-TAI-NGUYEN-QUAI.md#bat).

**Vai trò:** tạo hướng tiếp cận khác Rat, buộc người chơi đổi vị trí; vẫn phải có lúc xuống đủ thấp để kiếm đánh được.

- Bay tuần tra trong vùng D giao → đuổi tới vị trí chuẩn bị → **báo đòn 36 tick** → **lao 10 tick** → **hồi phục 36 tick**.
- Chốt hướng/điểm lao trong báo đòn; sau đó bay theo hướng đã chọn, không bám chính xác player mỗi tick trong cú lao.
- Khi hụt, dừng ở vùng player có thể phản công. Không bay mãi ngoài tầm kiếm, không buộc phải còn Soul mới giết được.
- Cùng D xác định khoảng cách với sàn, trần, tường và giới hạn đuổi. Kiểm tra góc tường, không mặc định quái bay đã có đầy đủ va chạm địa hình.
- Đề xuất chịu khoảng **2–4 đòn kiếm thường**, tạo áp lực bằng vị trí thay vì HP cao.
- Giữ chuỗi chết bay → rơi → kết thúc. Kiểm tra chết trên vực: không để mục tiêu còn `active` mãi rồi chặn tiến trình.

Code bay hiện có cách tấn công riêng; các mốc trên là mục tiêu chỉnh nhịp, không phải mô tả thời gian hiện tại của `FlyAttackState`.

### Boss đề xuất: Soul Devourer — Mimic giữ linh hồn

**Ý tưởng:** một chiếc rương nuốt linh hồn nằm ở cuối khu vực. Khi player tiến vào đấu trường, rương mở thành sinh vật có hàm răng và lưỡi dài. Hạ nó sẽ giải phóng vật phẩm/ánh sáng mục tiêu do D/E tích hợp.

Đây là phương án cụ thể hóa boss bằng asset có sẵn. Tên **Kẻ giữ đèn** trong [định hướng ban đầu](README-DINH-HUONG-GAME.md) vẫn là phương án khác, chưa có quyết định bắt buộc về cốt truyện. Bản tháng 11 chỉ chọn **một** boss.

**Hình:** thân rương tím xám, răng sáng, miệng rộng, lưỡi dễ nhận ra; có thể thêm ánh sáng tím ở miệng bằng VFX sau khi gameplay ổn. Làm thân nhìn lớn hơn quái thường nhưng kiểm tra khoảng trống thật trong map. Xem [Mimic và hai attack sẵn có](README-TAI-NGUYEN-QUAI.md#mimic).

**Mở trận:** báo hiệu rương sống trước khi gây sát thương: rung/mở nắp/biến hình, khoảng 45–60 tick an toàn để người chơi nhận biết. Có thể bắt đầu ngay ở dạng đã biến hình trong bản thử đầu.

**Đòn 1 — Tongue Sweep, quét lưỡi gần:**

- Lùi đầu/thu lưỡi, báo đòn **42 tick**; giữ nguyên hướng đã báo.
- Bung lưỡi về phía trước, vùng gây damage tồn tại **12 tick**.
- Thu lưỡi và nghỉ **48 tick**, cho phép player áp sát đánh trả.
- Cách tránh dự kiến: rời tầm phía trước hoặc sang phía sau. Nếu muốn cho phép nhảy qua, phải thử với hitbox thực trước khi đưa vào hướng dẫn.
- `attack_2.png` là ứng viên hình cho động tác lưỡi. C phải xem từng frame để chọn khoảng active, không lấy số thứ tự file làm luật damage.

**Đòn 2 — Lunging Bite, lao cắn:**

- Co thân, báo hướng lao **48 tick**.
- Lao tối đa **18 tick**, giới hạn quãng đường và chặn bằng va chạm tường. Khóa hướng, không quay lại đuổi trong cùng đòn.
- Khi kết thúc hoặc đụng tường, nghỉ **54 tick**. Tín hiệu hồi phục phải khác pose chuẩn bị đánh.
- Cách tránh dự kiến: rời đường lao hoặc dùng `Q` đúng lúc. Thử cả hai phía và khi sát tường.
- `attack_1.png` là ứng viên hình cho động tác cắn; phần dịch chuyển thân do code điều khiển, ảnh không tự tạo chuyển động trong thế giới.

**Chọn đòn:** bản đầu cho luân phiên hai đòn, chỉ bắt đầu khi ở vị trí hợp lý. Không bốc random mỗi tick. Chưa cần triệu hồi lính, độc, tàng hình hay pha 2.

**Chống đánh ngắt vô hạn:** cùng B chốt boss có bị ngắt đòn hay không. Đề xuất: báo đòn/active vẫn nhận damage nhưng không đổi sang `HitState`; recovery vẫn nhận damage bình thường. Không dùng `isinvincible` để thay cho chống choáng, vì nó sẽ làm mất khả năng gây damage.

**Cân bằng:** nhắm trận đầu khoảng **60–120 giây** với bộ đồ chuẩn, gồm thời gian né và tìm cửa phản công. Đo một lượt thực rồi chỉnh HP, damage và recovery riêng từng nhóm; tránh chỉ tăng HP để kéo dài trận. Duy trì ít nhất một cách thắng khi Soul đã cạn.

### Slime — nội dung có thể thêm sau

Dùng hình xanh có sẵn để làm quái chậm, nén người rồi vươn/cắn, phù hợp đoạn giới thiệu hoặc nhánh thưởng. Nó chỉ đáng thêm khi tạo được tình huống khác Rat. **Chưa làm chia đôi, ao độc hoặc đàn Slime trong mốc tháng 11.** Nếu T04/T08 trễ, bỏ Slime trước.

## 4. Một đòn đánh phải có đủ ba phần

1. **Báo đòn (windup):** player nhìn được đối thủ sắp làm gì; `hitbox = null`.
2. **Gây sát thương (active):** hitbox bám đúng bộ phận đang tấn công; mỗi mục tiêu chỉ nhận số hit đã thiết kế.
3. **Hồi phục (recovery):** `hitbox = null`; địch chưa được mở đòn mới ngay, người chơi có cơ hội đánh trả.

Ví dụ Rat: `30 tick chuẩn bị → 8 tick cắn → 30 tick nghỉ`. Đây là thời gian gameplay, **không bắt buộc có 68 ảnh**. Có thể giữ một pose nhiều tick hoặc phát các frame với tốc độ khác nhau.

Tín hiệu nên gồm **dáng + chuyển động + âm thanh** nếu có; màu sáng chỉ bổ trợ. Thử lúc Soul cạn và nền tối. Không để VFX, damage text hoặc rung màn che toàn bộ báo đòn.

## 5. Nối vào code hiện tại thế nào?

### Tách hành vi riêng nhưng giữ các hệ thống chung

Đề xuất `MimicBoss extends Enemy`, có các state riêng cho quét lưỡi, lao cắn và hồi phục; đây là tên/lớp **chưa tồn tại**. Tái sử dụng stats, collision, `Combat`, `HitState`/`DeadState` khi phù hợp. Với hai loại quái đầu, chưa cần dựng behavior tree hoặc engine AI mới.

Các điểm phải đọc trước khi code:

- [`Enemy.update()/patrol()/tracing()`](../src/entities/Enemy.java) vẫn tự quyết định đi/đánh. AI mới cần chặn quyết định này lúc windup/active/recovery/hurt/dead, nếu không state riêng có thể bị thay ngay sau update. Dùng override có chủ đích; đừng chạy hai bộ AI cùng lúc.
- [`AtkNo1State`](../src/states/AtkNo1State.java) đang dùng chung với player. Rat dùng 12 frame nhưng state này bật hitbox từ frame 3 đến 12, nên animation Rat hiện gần như không có đoạn cuối nghỉ riêng. Không sửa timing chung tùy tiện vì sẽ đổi đòn kiếm của B.
- Các field `atkno1state`, `atkno2state` trong [`Entity`](../src/entities/Entity.java) có **kiểu lớp cụ thể**. Không thể gán một subclass bất kỳ của `State` vào đó. Quái mới có thể giữ field riêng kiểu `State`, rồi chuyển bằng `tryChangeState`.
- `Entity.isAtkState()` hiện nhận diện qua các field sẵn có. State boss mới không tự được nhận diện. Cùng B xử lý rõ chính sách ngắt đòn; không coi việc kế thừa `State` đã đủ tạo chống choáng.
- Dùng `initMonsterStats(level, hpLevel1, damageLevel1, defenseLevel1, defMod)` và kiểm tra stat cuối. Boss mặt đất đặt `tier = Enemy.EnemyTier.BOSS` để death flow biết tier; E duyệt phần thưởng tương ứng.

### Chỉ có một nơi xử lý hit cho mỗi đòn

Với quái mặt đất, cách ghép đơn giản là **state chỉ dựng hitbox trong đoạn active**, để vòng melee của [`PlayState`](../src/GameStates/PlayState.java) gọi `Combat.strike()` và quản lý `enemy.hitlist`. Không gọi thêm damage trực tiếp trong state cho cùng đòn.

Bat hiện có cả `FlyingEnemy.damagePlayer()` được gọi trong `FlyAttackState` và đường kiểm tra hitbox chung ở `PlayState`. Khi chỉnh Bat, C/B cần thống nhất một đường xử lý hoặc một cơ chế chống lặp chung; không dựa vào i-frame của player để che việc hai nơi cùng thử gây hit.

- Không tự trừ `player.stats.hp`, không tự tính crit/armor lần nữa. Đọc [`Combat`](../src/entities/Combat.java) và đặc tả B.
- Chỉ đánh dấu mục tiêu đã trúng khi `HitResult.accepted()` là true. Đòn đang bị né chưa phải hit thành công.
- `tryChangeState()` tự xóa hitlist khi chuyển state thành công. Không xóa mỗi tick; nhiều nhịp đánh phải có ranh giới action rõ.
- Khi thoát state do bị đánh/chết, bỏ hitbox và ngừng dịch chuyển của đòn. Không để animation cũ tiếp tục đánh sau khi đã chuyển state.
- Nếu thêm projectile sau mốc chính, dùng [`Projectile`](../src/entities/Projectile.java) và snapshot damage hiện có; không đọc lại damage tùy state của owner lúc đạn trúng.
- Hiện né có 12 tick miễn damage, player bị đánh có 30 tick bảo vệ tiếp theo. Không thiết kế đa hit dồn dập rồi kỳ vọng tất cả đều trừ máu; xem lại contract với B.

### Chết, thưởng, kết thúc và retry

- Dùng death flow chung; quái phải đi đến `active = false`. Không chỉ xóa khỏi `enemyList` trong khi vẫn active.
- [`DeadState`](../src/states/DeadState.java) đã phát loot/Soul khi kết thúc. Kiểm tra toàn bộ đường thưởng trước khi thêm EXP/coin; một quái không phát cùng phần thưởng hai lần.
- A/D đăng ký boss qua `playState.setCompletionTargets("Defeat the Soul Devourer", List.of(boss))`, sau khi boss là object trong thế giới được cập nhật.
- **Phải thay mục tiêu Rat tạm từ lúc thiết lập tuyến chơi**, trước khi player có thể giết Rat. Nếu chờ đến cửa boss mới đổi, game có thể thắng sớm ở Rat đầu. A/D chọn tạo boss trước hoặc điều chỉnh cơ chế mục tiêu để hỗ trợ spawn muộn.
- API trên dành cho **cuối màn**, không gọi cho từng wave. `enemyList` còn chứa loot, nên không dùng `enemyList.isEmpty()` để kết luận sạch quái.
- Retry phải tạo enemy/state/hitlist/cooldown mới. Callback checkpoint không giữ boss hoặc player của phiên trước; theo API A.
- Logic AI/timer chạy trong update của game, không dùng `Thread.sleep`, thread riêng hoặc timer thời gian thực làm quái tiếp tục đánh khi pause.

## 6. Quy trình thực hiện cho C

### Bước 1 — một quái trong phòng thử

Tạo khu thử cùng D/A: sàn phẳng, một enemy, player dùng bộ đồ chuẩn, chưa trộn wave. Bật `showcollisionbox` và `showhitbox` khi kiểm tra. Thử hai hướng nhìn, sát tường, mép sàn và khi bị đánh giữa animation.

Chốt: vị trí chân/tâm, kích thước thân, vùng cắn, khoảng aggro và giới hạn đuổi. Hoàn thiện Rat trước để có mẫu chuẩn cho cách thêm quái.

### Bước 2 — Bat và Mimic lần lượt

Cho Bat chơi được bằng kiếm trước khi trộn với Rat. Sau đó làm Mimic với **một đòn**, kiểm tra chết/retry, rồi mới thêm đòn thứ hai. Giao bản có thể spawn cho D sớm, không chờ tất cả VFX hoàn hảo.

### Bước 3 — thử theo tình huống

- [ ] Một cú cắn chạm player nhiều frame vẫn chỉ hit theo thiết kế; ra đòn mới có thể hit lại.
- [ ] Né xuyên vùng đánh không mất HP/shield; không phát feedback trúng đòn khi hit bị từ chối.
- [ ] Player đổi phía trong báo đòn/active: quái không quay vô lý; hitbox vẫn khớp hình.
- [ ] Player chết hoặc quái chết giữa cú lao: không còn damage từ đòn đã kết thúc.
- [ ] Bat chết trên sàn và trên vực đều kết thúc vòng đời; không treo mục tiêu.
- [ ] Boss có thể bị gây damage nhưng không bị combo giữ ngắt đòn vô hạn theo chính sách đã chốt.
- [ ] Pause khi đang windup, resume: timer/pose tiếp tục nhất quán, không đánh ngay do timer ngoài game.
- [ ] Soul cạn: vẫn thấy báo đòn và có thể thắng bằng kiếm/né.
- [ ] Retry ít nhất 3 lần: đúng HP/vị trí/AI của checkpoint, không đạn hoặc thưởng từ phiên cũ.
- [ ] Boss chết khi còn loot trên sàn vẫn kết thúc đúng; không thắng sớm khi mới diệt Rat đầu.

Khi sửa combat/state, chạy bộ kiểm tra A/B và bổ sung case cho **hành vi mới có rủi ro** như một hit/action, hủy đòn khi chết, boss không bị AI đổi state sai. Các test hiện có chưa chứng minh AI Mimic tương lai đã đúng.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1 -Test
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1 -Run
```

Trước bàn giao bản nộp, cùng A chạy `-Test -Package` và thử bản JAR. Cần chơi trực tiếp để đánh giá animation, âm thanh và độ vui; test tự động không thay việc này.

## 7. Mốc bàn giao và cách cắt việc

- **16–17/11:** xem sprite, xác minh nguồn, chốt Rat/Bat/Mimic và hợp đồng damage với B; dựng phòng thử với D.
- **18–20/11 — T04:** Rat/Bat có báo đòn, active, recovery; xử lý hai hướng, tường/sàn và chết. D nhận bản để ghép tuyến.
- **21–22/11:** Mimic một đòn chạy được, chết/retry được; sau đó bổ sung đòn thứ hai.
- **23–24/11 — T08:** boss ghép vào tuyến thật, mục tiêu cuối và checkpoint đúng; từ 24/11 dừng thêm loại quái/hệ thống mới.
- **25–27/11:** quan sát ít nhất 3 người ngoài nhóm, ghi lần chết khó hiểu; sửa hitbox/tín hiệu/nhịp đánh trước khi thêm trang trí.
- **28–29/11:** C cùng A/E kiểm tra bản đóng gói, credits, nguồn ảnh, demo và hạn chế còn lại.

Nếu chậm: cắt Slime, biến thể màu, intro dài, pha 2 và đòn thứ ba. Giữ lại hai loại quái có vai trò khác nhau, boss hai đòn, tín hiệu rõ và retry ổn.

## 8. Gói bàn giao cuối cùng của C

Mỗi loại quái cần có: class/hàm khởi tạo, asset và frame mapping, mô tả state, thông số timing, hitbox/offset, phạm vi spawn phù hợp, nguồn/license và các tình huống đã thử. Ghi riêng phần chưa làm, không đánh dấu hoàn thành chỉ vì đã hiện được sprite.

Gửi D một ví dụ spawn hoạt động và yêu cầu địa hình; gửi B các thay đổi ở state/damage; gửi A cách dựng lại boss cho checkpoint; gửi E chỉ số/thưởng để cùng cân bằng. Một video ngắn có đủ báo đòn → né → phản công → chết/retry sẽ giúp cả nhóm duyệt nhanh.

**Ba việc C nên bắt đầu ngay:** hoàn thiện nhịp cắn Rat; đưa Bat vào phòng thử và chốt một đường xử lý hit; cắt thử Mimic, căn chân/hitbox rồi lập trình một đòn boss.

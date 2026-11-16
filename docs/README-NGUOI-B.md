# Bàn giao người B — điều khiển, combat, Soul và giao diện tiếng Anh

Triển khai dựa trên [phân công](README-LO-TRINH.md) và [bàn giao người A](README-NGUOI-A.md). Người dùng hiện đảm nhận **B**. Phần này hoàn thiện T03/T06 và cập nhật chữ/phông theo yêu cầu mới; boss và tuyến màn vẫn do C/D phụ trách.

## 1. Luật chiến đấu đã chốt

- `Entity.tryChangeState(next)` trả kết quả chuyển trạng thái. Trạng thái null, lặp lại, đã chết hoặc thiếu stamina bị từ chối trước khi thay hitlist/tính chi phí. Các caller cũ vẫn dùng được `changeState(next)`; combo hết stamina tự về idle/fall để tránh kẹt ở frame cuối.
- Chi phí stamina nằm trong constructor của action state, không trừ trực tiếp trong `enter()`. Đòn đầu và đòn thứ hai tốn 10, nhánh combo trung gian tốn 5, đòn kết thúc tốn 20; né lùi và air dash tốn 15. Các hành động không được khai báo chi phí vẫn miễn phí. Quái dùng cùng state nhưng không bị tính stamina của player.
- **Né lùi `Q`:** miễn sát thương 12 tick đầu (0,2 giây tại 60 update/giây). Air dash có cùng khoảng miễn sát thương và chỉ dùng một lần cho mỗi lần lên không; tiếp đất khôi phục quyền dash. Kết thúc hoặc rời state sẽ xóa miễn sát thương của né.
- **Sau khi player nhận đòn:** 30 tick bảo vệ khỏi damage tiếp theo (0,5 giây), tách khỏi bộ đếm chống choáng `staggerCounter`. Địch không có khoảng miễn damage này để combo nhiều hit vẫn có tác dụng.
- Đòn bị né/miễn không trừ HP/shield/durability, không hiện damage text, không kích hoạt passive và không tiêu pierce. Một đòn melee đã trúng một mục tiêu không đánh lại mục tiêu đó trong cùng action.
- HP và shield không âm; chết là trạng thái cuối. Player chết không cast hoặc hút Soul; quái bay vẫn chạy được chuỗi rơi/chết riêng. Loot/EXP từ death được phát một lần; dummy hướng dẫn không phát loot/EXP.
- Giữ nguyên chính sách tính toán cũ: **shield nhận raw damage; armor/block giảm phần tràn vào HP**. Block text chỉ xuất hiện khi block thực sự ảnh hưởng tới HP. Nếu muốn shield cũng hưởng giáp, nhóm cần thay đặc tả và test cùng nhau.

## 2. Đường xử lý hit dành cho C

```java
DamageCal.Attack attack = DamageCal.Attack.capture(enemy, enemy.currentstate.dmgmulti);
DamageCal.HitResult result = Combat.strike(enemy, player, attack);
if (result.accepted()) {
    enemy.hitlist.add(player);
}
```

`Combat.strike()` kiểm tra người đánh còn sống và mục tiêu nhận được damage, tính toán, áp dụng damage, gọi callback passive rồi tạo feedback. Nó không tự quản lý định danh từng action của boss; caller quản lý hitlist/đợt đánh và chỉ thêm mục tiêu sau khi hit được chấp nhận. Boss nhiều nhịp nên tạo các action rõ ràng, không xóa hitlist mỗi frame.

`DamageCal.HitResult` là giá trị độc lập gồm damage vào shield/HP, crit và block. `DamageCal.calculate(attack, stats, random)` không thay đổi entity và nhận nguồn ngẫu nhiên để kiểm thử. Các biến `lastHitCrit/lastHitBlocked` và `dmgCalFunc` còn lại chỉ phục vụ tương thích; gameplay hiện không đọc chúng.

Projectile giữ `Attack` tại lúc phóng và áp dụng hệ số `dmgmulti` của projectile đúng một lần trước khi tính giáp/shield. Chuyển state, đổi đồ hoặc buff cho owner sau đó không đổi sát thương của đạn đã bay. `Projectile.canHit` bỏ mục tiêu chết, loot, owner, mục tiêu đã trúng và mục tiêu đang miễn sát thương.

Các passive nhận damage được gọi **sau khi damage đã áp dụng**, chỉ với đòn được chấp nhận. Emergency Aegis, Phantom Step và Abyssal Pact đọc HP/shield còn lại, không trừ damage lần thứ hai để dự đoán. Bonus damage của Executioner đi qua `takeDamage` để giết địch đúng death flow, không tự sửa HP rồi bỏ sót animation/reward.

## 3. Skill và Soul dành cho D/E

- Bắt đầu có **Dark Blister hạng 1 trong ô `U`**. Các slot `I/O` và hệ nâng cấp cũ vẫn hoạt động khi mở khóa/gán.
- Dark Blister hạng 1 dùng **18 stamina + 15 Soul**, cooldown **180 tick (3 giây)**; các rank/gear tính chi phí/cooldown theo công thức sẵn có. HUD hiển thị readiness, năng lượng và lý do cast thất bại.
- `ActiveSkill.tryActivate(player)` là giao dịch duy nhất: đồng bộ chi phí → kiểm tra sống/trạng thái/cooldown/tài nguyên → vào được action → trừ Soul và bắt đầu cooldown. `Entity.tryChangeState` tính stamina một lần. Animation không trừ Soul thêm lần nữa.
- Cast được từ idle/đi/chạy và fall; không dùng skill để cắt ngang đòn đánh, bị choáng, né hoặc cast khác. Mỗi lần bấm U/I/O yêu cầu một cast, giữ phím không tự lặp sau cooldown. Nhảy cũng cần bấm riêng để double jump.
- Soul bắt đầu active với 60 năng lượng. **Không tự hao khi đứng chờ, khám phá hoặc mở UI**. Trúng đòn kiếm vào quái thật hồi **4 Soul**; mảnh hồn khi giết quái hồi thêm theo hệ thống cũ. Không cần năng lượng để đánh kiếm hoặc để nhận hồi năng lượng.
- `R` stow/release giữ nguyên năng lượng, không biến thành hàng trăm mảnh random. Release dài 30 tick, trong đó thế giới dừng 6 tick; `exit()` bảo đảm bỏ time stop. Ánh sáng tối thiểu là 180 world pixel để vẫn đọc được đường đi khi cạn/stow.
- Đòn Soul barrage cũ ở `1` có giá **30 Soul**, cooldown **480 tick (8 giây)**, cần Soul active và mục tiêu sống trong 500 pixel; không có mục tiêu thì không trừ tài nguyên. Giới hạn 48 particle tấn công mỗi volley, damage snapshot cho từng particle, thay cho số lượng tùy thuộc toàn bộ ma trận.
- Barrage giữ mục tiêu đã chọn trong lượt cast để chuyển động của Soul không tự hủy đòn đã trả năng lượng. Nếu mục tiêu chết trước lúc bắn thì lượt cast kết thúc; không phát đạn vào xác chết. Hai node cũ giảm Soul decay nay cho +5 maximum Soul mỗi node để vẫn có tác dụng khi bỏ passive drain.
- Pause/menu/inventory đóng băng update gameplay, bao gồm cooldown. Hitstop cũng ngừng update thế giới. Trong 6 tick time stop của Soul release, player và particle tiếp tục cập nhật như nhánh time stop hiện có; cooldown của player tiếp tục đếm trong khoảng ngắn này.

E có thể đổi starter skill hoặc chi phí để cân bằng, nhưng giữ test “thất bại không mất tài nguyên” và “animation không tính phí lần hai”. D không khóa đường bắt buộc bằng tài nguyên có thể cạn; dùng checkpoint API của A để cung cấp mức khởi đầu trước boss nếu cần.

## 4. Tiếng Anh và typography

- Objective, hướng dẫn phím, kết quả thắng/thua, thông báo cast, tên sách kỹ năng đều dùng tiếng Anh. Music Library dùng nhãn `Track 01`, `Track 02`… thay vì tên file tiếng Việt; tìm theo nhãn này, file nhạc trên đĩa không đổi tên.
- Theo yêu cầu điều chỉnh sau triển khai B, menu, inventory, skill panel, NPC, HUD, damage text, Music Library và result đã dùng lại phông chữ cũ và cách vẽ viền chữ cũ. Menu/damage text/music dùng Upheaval theo loader ban đầu; panel và HUD dùng các loader/font fallback ban đầu. Kích thước chữ menu và result cũng được phục hồi.
- Phần **mục tiêu và hướng dẫn góc trái phía dưới màn chơi** dùng `Fonts.bold(18)` và `Fonts.body(14)`, cùng họ phông với bảng Soul góc trên phải. Các helper `body/bold/heading` dùng font cũ từ `font1/font2`. Chữ vẫn có antialiasing; sprite giữ nearest-neighbor.
- Mô tả active skill tự xuống dòng trong khung, bỏ thông số lặp. Định dạng số trên các panel dùng `Locale.ROOT`, nên cooldown hiển thị `2.7s` thay vì phụ thuộc dấu thập phân của hệ điều hành.
- Các tài nguyên Lato và helper `hintBody/hintBold` còn được giữ để tương thích, hiện không dùng cho chữ màn chơi. Nếu phân phối các tài nguyên này, giữ `Lato-OFL.txt` theo giấy phép SIL Open Font License. Nguồn: [Lato](https://github.com/google/fonts/tree/main/ofl/lato). Cinzel không còn sử dụng.
- Bình luận mã nguồn và tài liệu bàn giao vẫn viết tiếng Việt. Các đường dẫn asset giữ nguyên để không làm hỏng resource.

## 5. Chạy và kiểm chứng

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1 -Run
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1 -Test -Package
```

`build.ps1 -Test` chạy test phiên/checkpoint của A và test combat của B, sau đó dựng ảnh preview từ draw path thực tế. Các ảnh ở `build/session-<id>/previews/`, gồm menu, màn chơi, inventory, active/passive skills, thợ rèn, kim hoàn, music và thắng/thua. `-Test -Package` chạy lại từ JAR với tài nguyên/font nhúng, không dựa vào thư mục res bên ngoài.

Test kiểm tra damage/shield/crit/block xác định, không lẫn kết quả hai hit, né và grace, không mòn đồ khi né, chết terminal, cast atomic, chi phí đúng một lần, một projectile/cast, projectile snapshot, khôi phục Soul từ 0, stow/release không mất năng lượng, pause cooldown, chống hit lặp và hoàn tất death của quái bay. Test checkpoint của A vẫn kiểm tra retry ba lần và dữ liệu trang bị/kỹ năng.

Ảnh preview được kiểm tra bố cục bằng mắt; đây là render ngoài màn hình, chưa thay thế chơi trực tiếp hoặc đo FPS/âm thanh. C/D vẫn cần hoàn thiện boss/encounter, cả nhóm cần thử với người mới để chỉnh cửa sổ né, nhịp combo và lượng Soul. Các thông số tick nêu trên là lựa chọn khởi đầu đã có test về hành vi, chưa được xác nhận cân bằng bởi playtest.

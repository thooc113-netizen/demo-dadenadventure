# Hình ảnh và tài nguyên cho quái DaDen Adventure

[Về README chính](../README.md) · [Nhiệm vụ và cách triển khai của C](README-NGUOI-C.md)

Tài liệu ngày **16/11/2026**. Ảnh minh họa dưới đây lấy từ **asset đã có trong repo**, không phải ảnh mới tạo và không khẳng định nhóm là tác giả. Các nguồn bên ngoài là gợi ý đã xem trang tác giả/nhà phát hành; chưa tải, mua hoặc đưa pack mới vào game trong đợt này.

**Chọn nhanh:** dùng Rat + Bat hiện có; ưu tiên Mimic làm boss; Slime để sau. Nếu cần asset thay thế, xem hai pack CC0 của LuizMelo ở phần 5. Xác minh nguồn các ảnh hiện tại trước khi phát hành.

## 1. Nhìn bộ quái hiện tại

Các ảnh dài là **sprite sheet**: nhiều khung hình đặt cạnh nhau, không phải nhiều quái cùng xuất hiện. Bấm ảnh/đường dẫn để xem kích thước gốc. Phần trong suốt quanh nhân vật là vùng đệm, không phải toàn bộ kích thước thân cần va chạm.

### Rat

![Sprite sheet idle của Rat hiện có](../res/Enemies/Rat/idle.png)

Thân thấp màu xám than, chân và đuôi nâu, mõm hướng ra trước. Phù hợp vai trò quái mặt đất đầu tiên. Dùng dáng dừng chuẩn bị cắn để người chơi đọc đòn; không cần đổi sprite chỉ để tạo khác biệt.

**Đã xác nhận theo ảnh và loader:** ô **70×70**, `idle.png` 10 frame; `run.png` 8; `attack_bite.png` 12; `hurt.png` 3; `rat-death.png` 6. [`Rat.java`](../src/entities/Rat.java) dùng scale 3, nhưng thân va chạm được đặt riêng: 110×60, không phải 210×210.

Xem [animation cắn](../res/Enemies/Rat/attack_bite.png). Giữ pose chuẩn bị lâu hơn và thêm recovery bằng code trước khi quyết định vẽ thêm frame.

### Bat

![Sprite sheet bay của Bat hiện có](../res/Enemies/Bat/fly.png)

Cánh tím sẫm dang rộng, thân nhỏ, đầu có điểm đỏ. Bóng dáng khác Rat ngay cả khi không thấy màu. Dùng khoảng khựng/thu cánh làm tín hiệu trước cú lao.

**Đã xác nhận theo ảnh và loader:** ô **87×87**, `fly.png` 11 frame; `attack.png` 11; `hurt.png` 3; `fly-to-fall.png` 3; `fall.png` 5; `death.png` 4. [`Bat.java`](../src/entities/Bat.java) dùng scale 2, collisionbox 80×55 và offset riêng.

Xem [animation tấn công](../res/Enemies/Bat/attack.png). Cần kiểm tra vùng đòn ở đầu/thân, không lấy toàn bộ chiều rộng cánh làm hitbox gây damage mặc định.

### Mimic

![Rương Mimic đóng](../res/Enemies/Mimic/Idle_closed.png)

![Sprite sheet Mimic sau biến hình](../res/Enemies/Mimic/idle_transformed.png)

Một chiếc rương biến thành sinh vật có hàm răng lớn, thân tím xám và lưỡi dài. Tạo hình này hợp ý tưởng **Soul Devourer**: chiếc rương giữ linh hồn cuối màn. Tên và vai trò boss là đề xuất mới; repo hiện chưa có code Mimic.

- [Attack 1 — xem dải hình cắn](../res/Enemies/Mimic/attack_1.png).
- [Attack 2 — xem dải hình lưỡi](../res/Enemies/Mimic/attack_2.png).
- [Opening](../res/Enemies/Mimic/opening.png) và [transform](../res/Enemies/Mimic/transform.png) có thể dùng cho mở trận sau khi gameplay hoàn chỉnh.

**Gợi ý cắt ảnh theo ô vuông 146×146:** `Idle_closed.png` 1 frame; `idle_open.png` 1; `idle_transformed.png` 9; `opening.png` 6; `transform.png` 7; `walk.png` 6; `attack_1.png` 14; `attack_2.png` 13; `hurt.png` 3; `death.png` 6.

Các số này tính từ kích thước PNG và bố cục dải ảnh; **chưa có loader/animation runtime để xác nhận mapping**. C phải chạy preview từng frame, kiểm tra điểm chân, hướng gốc và thứ tự trước khi gắn hitbox. Tên `Idle_closed.png` có chữ `I` hoa, cần giữ chính xác khi load từ JAR.

**Brief tạo hình boss:** dùng thân hiện có; ưu tiên thấy rõ miệng và lưỡi. Nếu thêm màu/VFX, chỉ nhấn một vùng phát sáng, giữ đủ tương phản với nền tối. Hai đòn phải có pose báo hiệu khác nhau: thu lưỡi cho quét gần, co thân cho lao cắn. Ánh sáng hay màu không thay thế chuyển động báo đòn.

### Slime

![Sprite sheet idle của Slime hiện có](../res/Enemies/Slime/idle.png)

Khối nhầy xanh sáng, hình thấp và mềm. Phù hợp quái chậm với nhịp nén người → vươn đánh → xẹp xuống. Là lựa chọn mở rộng sau khi Rat/Bat/boss đã ổn; tránh thêm chỉ để tăng số lượng loại quái.

**Gợi ý cắt theo ô 156×156:** `idle.png` 14 frame; `walk.png` 6; `attack.png` 19; `hurt.png` 3; `death.png` 11. Đây cũng là mapping suy từ ảnh, chưa có loader Java. Xem [animation tấn công](../res/Enemies/Slime/attack.png) trước khi quyết định là cú nhảy, vươn hay cắn trong gameplay.

## 2. Giữ hình ảnh nhất quán như thế nào?

Game đang là pixel art nhìn ngang với nền tối và ánh sáng Soul. Chọn hình dựa trên **góc nhìn, độ lớn nét pixel, bảng màu, dáng và animation**, không chỉ vì ảnh quảng cáo đẹp.

- Dùng sprite nhìn ngang. Một bộ nhìn từ trên xuống thường không phù hợp dù có tên “RPG enemies”.
- Căn theo **phần thân nhìn thấy** cạnh player. Ô PNG 146×146 chứa nhiều khoảng trống không có nghĩa con quái lớn gấp đôi ô 70×70.
- Giữ scale nguyên và cách vẽ pixel hiện tại; tránh kéo giãn khác nhau theo chiều ngang/dọc hoặc làm mờ để chữa lệch phong cách.
- Dùng ít màu nhấn: thân quái sẫm, bộ phận nguy hiểm rõ. Có thể thử tím cho Mimic và màu ấm ở báo đòn, nhưng phải xem cùng màu Soul/VFX để không nhầm tín hiệu.
- Giữ đường chân/tâm ổn định giữa các frame. Quái “nhảy” vài pixel vì crop khác nhau thường nhìn kém hơn một animation ít frame nhưng ổn định.
- Phân biệt hình thân nhận đòn với phần trang trí như cánh/đuôi. Hitbox gây damage chỉ bật khi bộ phận thật sự tấn công.
- Mọi biến thể mạnh hơn phải có dấu hiệu ngoài màu: dáng, kích thước bộ phận, animation hoặc tên. Đổi đỏ rồi tăng HP không tự tạo một đối thủ mới thú vị.

Trước khi chọn pack, đặt **một frame của ứng viên cạnh player, Rat và Bat trong phòng thử**. Xem cả nền sáng, nền tối, khi di chuyển và khi bị đánh. Nếu phải sửa gần như toàn bộ ảnh mới hợp game, ưu tiên pack khác hoặc dùng ảnh đang có.

## 3. Bộ animation C cần chuẩn bị

Với quái mặt đất mới, cần idle, di chuyển, báo đòn, active, recovery, hurt và death. Ba đoạn của một đòn có thể lấy từ cùng một sheet; không bắt buộc tác giả đặt tên file giống state của game.

Với quái bay, thêm trạng thái bay và cách kết thúc khi chết trên không. Với boss, cần hai báo đòn phân biệt được và một cách nhận biết đã chết. Intro, chuyển pha, gọi lính và animation trang trí có thể để sau.

**Điểm xuất phát khi tự vẽ mới:** idle 4–6 frame, đi/bay 6–8, một đòn 6–10, hurt 2–3, death 5–8. Đây là ngân sách tham khảo, không phải yêu cầu sửa các sheet hiện có về số frame này.

Mỗi animation cần ghi:

- Tên file và đường dẫn classpath; kích thước ô, số hàng/cột, số frame, hướng nhìn gốc.
- Điểm chân/tâm, scale, sprite offset và collisionbox dự kiến.
- Thời gian mỗi đoạn; frame nào chỉ báo đòn, frame nào được bật hitbox, frame nào hồi phục.
- Có lặp hay không, chuyển đi đâu khi xong, xử lý khi bị đánh/chết giữa animation.

**Lưu ý từ loader hiện tại:** `FlyingEnemy.loadSheet(path, frameCount)` cắt một hàng ngang và chia chiều rộng cho số frame. Sheet nhiều hàng, có padding hoặc atlas cắt sát từng frame không tự đọc đúng bằng hàm đó. Chuẩn hóa ảnh hoặc viết loader phù hợp; kiểm tra chiều rộng chia hết, không đoán frameCount.

## 4. Tìm và đưa asset vào repo theo quy trình ngắn

1. **Ghi nhu cầu trước:** “boss nhìn ngang, hai đòn, có hurt/death, hợp pixel art hiện có”. Dành một buổi chọn tối đa 2–3 ứng viên rồi chốt.
2. **Xem animation thật:** một ảnh poster không đủ. Kiểm tra file có PNG/sprite sheet; pack chỉ có prefab riêng của engine khác sẽ tốn thêm công xuất tài nguyên.
3. **Đọc điều kiện ở trang tác giả và trong gói tải:** dùng trong game, chỉnh sửa và đưa ảnh nguồn lên repo là các việc cần xem riêng. Ưu tiên nguồn có điều kiện rõ và phù hợp cách nhóm nộp/chia sẻ source.
4. **Giữ bản gốc và thông tin nguồn**, xuất bản dùng trong game vào `res/Enemies/<EnemyName>/`. PNG nền trong suốt, ô đều, cùng điểm neo; giữ tên hoa/thường nhất quán.
5. **Load một animation trước**, kiểm tra cả hai hướng. Sau đó mới nối toàn bộ state, hitbox, VFX và âm thanh.
6. **Chạy từ JAR với A** trước khi bàn giao. Ảnh hiện đúng khi chạy bằng IDE chưa đảm bảo đường dẫn đúng trong gói nộp.

Không đổi kích thước/crop hàng loạt sprite đang dùng để làm đẹp riêng một con. Khi cần chỉnh ảnh, giữ file làm việc bên ngoài tài nguyên runtime hoặc ở thư mục nguồn rõ ràng; chỉ đóng gói file thực sự cần chạy.

## 5. Nguồn tài nguyên nên xem

Thông tin sau được đối chiếu ngày 16/11/2026 trên các trang được dẫn. Mở trang nguồn để xem **ảnh/GIF preview và điều kiện của phiên bản tải về**. Đánh giá “hợp vai trò nào” là đề xuất cho project này, không phải tính năng Java có sẵn trong pack.

### Ưu tiên 1 — Monsters Creatures Fantasy, LuizMelo

[Xem ảnh, animation và tải tại trang tác giả](https://luizmelo.itch.io/monsters-creatures-fantasy).

Pack gồm Skeleton, Mushroom, Goblin và Flying Eye cho game hành động/platformer; trang tác giả ghi **CC0**, cho dùng thương mại và phi thương mại. Có các animation chiến đấu, bị đánh và chết; Skeleton có thêm shield. Đây là nguồn nên xem đầu tiên nếu cần một bộ quái mới có phong cách cùng nhau.

Gợi ý cho game: Skeleton làm lính canh sau tháng 11; Goblin tạo áp lực mặt đất; Flying Eye là phương án thay Bat nếu nhóm quyết định đổi cả phong cách liên quan. Chỉ chọn một ứng viên để thử, chưa đưa cả pack vào lịch hiện tại. Không mặc định file của các phiên bản tải khác nhau có cùng frame mapping.

### Ưu tiên 2 — Medieval Warrior Pack 2, LuizMelo

[Xem nhân vật và animation tại trang tác giả](https://luizmelo.itch.io/medieval-warrior-pack-2).

Trang tác giả ghi **CC0**; có idle, run, jump/fall, take hit, death và các animation đánh với bốn vũ khí. Có thể làm cơ sở cho boss dạng chiến binh **Kẻ giữ đèn** nếu nhóm chọn hướng đó thay Mimic.

Đèn, ánh sáng và danh tính boss là phần nhóm cần thiết kế thêm; pack không tự cung cấp toàn bộ concept này. Với thời gian hiện tại, chỉ chọn hướng chiến binh nếu đã có người nhận phần chỉnh hình và hai đòn. Tránh làm đồng thời hai boss khác tạo hình.

### Nguồn mở rộng — Pixel-art RPG Enemies Pack, koschei

[Xem pack và preview của tác giả](https://koscheidev.itch.io/small-dungeon-enemies-pack).

Trang liệt kê nhiều đối thủ như Slime, Bat, Mimic, Rat, Goblin và Ghost. Đây là **pack trả phí**, có điều kiện riêng về ghi công, sửa đổi và không phân phối lại asset riêng lẻ; trang cũng ghi hạn chế dùng asset trong sản phẩm tạo bằng AI. Đọc bản license đi kèm trước khi chọn.

Tên các loài giống thư mục repo **không chứng minh ảnh hiện tại lấy từ pack này**. Chỉ dùng đây như một nguồn tham khảo/mua thêm nếu cần và cả nhóm thấy phù hợp, không tự ghi tác giả cho tài nguyên cũ dựa trên tên quái.

### Âm thanh — Kenney

- [RPG Audio](https://kenney.nl/assets/rpg-audio): trang nguồn ghi 50 file, CC0; phù hợp tìm âm thanh vũ khí/bước chân.
- [Impact Sounds](https://kenney.nl/assets/impact-sounds): trang nguồn ghi 130 file, CC0; phù hợp thử âm va chạm/cắn/đập.

Vai trò cụ thể cần nghe thử; không phải file nào cũng hợp quái. Ưu tiên một âm báo đòn, một âm trúng và một âm chết rõ ràng. Chọn hoặc xuất WAV phù hợp hệ âm thanh hiện tại, thử nhiều quái cùng phát để tránh âm lượng chồng quá lớn. Không cần mở rộng hệ nhạc để hoàn thành C.

### Công cụ chỉnh sprite — Piskel

[Piskel](https://www.piskelapp.com/) là công cụ miễn phí trên trình duyệt để vẽ pixel art/animation, có preview và xuất PNG sprite sheet/GIF. Dùng để căn ô, kiểm tra animation, vẽ vài pose bổ sung hoặc sửa màu khi giấy phép ảnh cho phép.

Công cụ làm asset không đổi việc **game runtime viết bằng Java**. Nếu nhóm đã quen một phần mềm vẽ khác thì tiếp tục dùng; không cần học nhiều công cụ cùng lúc.

### Từ khóa tìm thêm

Tìm trong trang asset của tác giả hoặc kho như itch.io bằng các cụm:

- `pixel art side scroller enemy idle attack hurt death`
- `pixel art mimic chest monster spritesheet`
- `pixel art bat attack death animation platformer`
- `pixel art boss telegraph attack recovery`

Thêm `CC0` khi muốn tìm tài nguyên có điều kiện phù hợp chia sẻ source; vẫn kiểm tra trang gốc. Google Images/Pinterest chỉ giúp tìm tác giả/tham khảo hình, không tự cung cấp quyền lấy ảnh vào game. Tránh rip sprite từ một game thương mại chỉ vì tìm thấy file PNG trên mạng.

## 6. Nguồn ảnh cũ và ghi công

Trong đợt đọc repo này chưa tìm thấy tài liệu nguồn/license cho các ảnh Rat/Bat/Mimic/Slime. **Không kết luận chúng không được phép dùng**, cũng không tự gán CC0. Hỏi thành viên đã tải ảnh để lấy URL, tên tác giả và license gốc; đối chiếu đúng file/phiên bản.

Sau khi xác minh hoặc thêm asset mới, ghi vào `CREDITS.md` ở gốc repo và giữ license thích hợp. Đây là **đề xuất file để C/E bổ sung khi có thông tin thật**; tài liệu này không tạo bản ghi nguồn giả.

Mẫu một mục để điền:

```text
Tên asset / tên pack:
Tác giả:
Trang nguồn:
Phiên bản / ngày tải:
License và nơi lưu bản license:
Điều kiện ghi công / phân phối file nguồn:
File đang dùng trong res/:
Những chỉnh sửa của nhóm:
Người đã đối chiếu nguồn:
```

`build.ps1` hiện đóng gói các `.txt` trong `res/`, nên license văn bản đặt cạnh asset có thể đi cùng JAR. `CREDITS.md` ở gốc không tự được copy bởi quy tắc đó; A cần đưa credits vào bản phát hành khi nhóm hoàn thiện danh sách.

## 7. Nếu muốn tự thiết kế hoặc dùng AI lấy ý tưởng

Ưu tiên chỉnh một vài pose của bộ được phép sửa, hoặc tự phác concept. Một ảnh concept đẹp chưa phải sprite chạy được: vẫn phải có khung đều, điểm chân ổn định, hướng nhất quán và animation đúng timing.

Brief tham khảo cho concept **tự tạo từ mô tả**, không cần dùng ảnh của pack khác làm đầu vào:

> Side-view pixel art enemy concept for a dark fantasy action platformer. A cursed treasure chest with worn violet-gray wood, pale teeth and a long tongue, containing a faint captive soul light. Clear readable silhouette. Show idle, tongue-windup and crouched-lunge poses at the same scale, facing right, aligned to the same ground line. No text, no UI, transparent background.

Đây là mô tả định hướng hình, **không phải cam kết AI tạo được sprite sheet sản xuất ngay**. Nếu dùng ảnh nguồn làm tham chiếu/chỉnh bằng AI, kiểm tra điều kiện riêng của ảnh đó; không dùng pack có điều khoản cấm. Sau khi có concept, C vẫn cần vẽ/chỉnh và thử từng frame trong game.

Đến hạn tháng 11, lựa chọn hiệu quả nhất vẫn là hoàn thiện bộ Rat/Bat/Mimic có sẵn, tìm thêm tài nguyên chỉ khi thiếu một phần thật sự cần cho gameplay hoặc cần thay ảnh chưa xác minh được nguồn.

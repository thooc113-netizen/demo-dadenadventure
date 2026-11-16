# Lộ trình cho 5 người: chốt bản chơi được trước 30/11/2026

[Về README chính](../README.md) · [Thiết kế chương đầu](README-DINH-HUONG-GAME.md) · [Nghiệm thu](README-KIEM-THU-VA-DEMO.md)

Kế hoạch dựa trên thông tin nhóm có **5 người**, muốn hoàn thành **ngay trong tháng 11**, môn học yêu cầu **Java**. Tính từ ngày khảo sát 16/11, nhóm có khoảng hai tuần. Chưa biết số giờ rảnh của từng thành viên; các mốc là mục tiêu phối hợp, không phải cam kết thời lượng. Ngày 30/11 dành làm đệm nộp bài, tránh để tính năng mới tới ngày cuối.

## 1. Chốt phạm vi trước khi chia việc

### P0 — bản tháng 11 phải có

- Một tuyến chơi khoảng 10 phút: hướng dẫn → quái → phần thưởng/nâng cấp đơn giản → boss → kết quả.
- Di chuyển, nhảy, đánh, một cách né và một active skill gắn với Soul đủ rõ để người mới dùng được.
- Một loại quái mặt đất, một loại quái có cách tiếp cận khác nếu kiểm chứng được; một boss tối thiểu hai đòn có báo trước.
- Cấu hình chơi thật, loại đồ test khỏi lượt chơi chuẩn; HP và tài nguyên khởi đầu đã chốt.
- Thua, retry tại checkpoint trong RAM, thắng, về menu và bắt đầu phiên mới.
- Một giao dịch nâng cấp chắc chắn hoạt động; túi đồ không mất vật phẩm hoặc trừ tài nguyên sai trong tuyến demo.
- Bản build độc lập với máy tác giả, hướng dẫn chạy và các lỗi chặn chơi được xử lý.

Trong trường hợp Bat không ổn, thay bằng biến thể Rat có nhịp tấn công khác; xem thứ tự cắt phạm vi bên dưới. Không cần mở lại toàn bộ thiết kế để cứu một loại quái.

### P1 — làm khi P0 đã chơi trọn vẹn

- Settings âm thanh/rung hoạt động thật; những lựa chọn chưa hoạt động phải được ẩn trước phát hành.
- Tinh chỉnh nhịp combo, input buffer, camera và giới hạn hiệu ứng nếu playtest cho thấy cần.
- Một nhánh thưởng tùy chọn hoặc hai lựa chọn build nhỏ dùng node đã có.
- Lưu settings hoặc checkpoint ra đĩa, nếu round-trip dữ liệu kiểm tra được và còn thời gian sửa lỗi.

### Sau tháng 11

Nhiều khu vực, campaign dài, boss mới, cây kỹ năng mở rộng, cân bằng toàn bộ rarity/socket/reforge, hệ nhiệm vụ tổng quát, save/load đầy đủ, đổi engine, multiplayer hoặc procedural map. Giữ ý tưởng trong backlog, không để chúng kéo chậm bản đầu.

## 2. Chia vai trò cho 5 người

Điền tên thật sau buổi họp đầu. Đây là quyền chịu trách nhiệm, không phải chia cứng để mỗi người chỉ được đụng một thư mục.

**Người A — tích hợp, phiên chơi và bản build.** Phụ trách vào game, pause/menu, new game, retry, kết quả, checkpoint và reference sau reset. Quản lý các thay đổi ở `StateManager`, `PlayState`, `gamepanel`; làm đầu mối ghép code và bản chạy chung. Người E làm dự phòng cho quy trình build để tránh một người giữ toàn bộ kiến thức.

**Người B — điều khiển, combat và Soul.** Phụ trách `Entity`, các action state, damage, stamina, i-frame, một active skill và phản hồi hit. Chốt contract trúng đòn với C; báo mọi thay đổi tới điều kiện cast và resource cho E.

**Người C — quái và boss.** Hoàn thiện Rat/Bat hoặc biến thể thay thế; làm hai đòn boss, báo đòn và thời gian hồi phục. Dùng cùng luật damage với B. Đưa enemy cho D đặt vào encounter qua hàm tạo/config thống nhất.

**Người D — màn chơi, nhịp encounter và hướng dẫn.** Phụ trách TMX, vị trí spawn, trigger, khóa/mở đường, mục tiêu và chỉ dẫn theo ngữ cảnh. Chốt với A cách báo encounter hoàn thành; chốt với C số lượng và vai trò quái. Có thể dùng một map với nhiều vùng để tiết kiệm thời gian.

**Người E — inventory, nâng cấp và điều phối QA.** Làm bộ khởi đầu, phần thưởng chắc chắn, nhặt vật liệu, túi đầy và một luồng thợ rèn; kiểm tra UI đọc được. Tổ chức người ngoài nhóm chơi thử và giữ danh sách lỗi. Mỗi người vẫn tự kiểm thử phần mình, không dồn toàn bộ test cho E.

Mỗi hạng mục có **một owner và một reviewer**. Các file hay xung đột như `PlayState`, `Entity`, `Playertest` phải báo trước khi sửa; tách PR nhỏ hoặc ghép qua A. Một người chịu trách nhiệm tích hợp không có nghĩa phải tự viết lại công việc của cả nhóm.

## 3. Các mốc theo ngày

### 16–17/11 — Khóa phạm vi và bản nền

- Cả nhóm chạy được source với cùng JDK, ghi lại hành vi hiện tại và lỗi dễ tái hiện.
- A làm khung phiên mới/thua/thắng, có thể dùng trigger và enemy tạm.
- B chốt luật nhận damage, né, chết và cast; E chốt bộ khởi đầu thật.
- C làm một Rat có nhịp đòn rõ; D phác tuyến màn bằng asset hiện tại.
- Chốt API tối thiểu: cách bắt đầu encounter, cách xác nhận enemy chết, cách gọi hoàn thành màn, cách retry.

**Qua mốc khi:** có một bản chung mở được, điều khiển được, đi tới một mục tiêu thử và có thể bắt đầu lại. Sơ đồ và danh sách lớp không thay cho bản chạy.

### 18–20/11 — Có một vòng chơi khép kín

- A hoàn thiện death/retry/new game và checkpoint RAM.
- B sửa luật damage/né và nối một skill Soul đủ dùng.
- C có hai loại hành vi địch, một bộ khung boss.
- D nối hướng dẫn → encounter → phần thưởng → cửa cuối.
- E hoàn thiện nhặt đồ và nâng cấp, bỏ phụ thuộc vào coin/đồ test.

**Qua mốc khi:** đi từ menu tới kết quả, có thể cố ý chết rồi chơi lại, NPC/UI đều dùng đúng player, không phải mở IDE để reset. Boss có thể vẫn dùng hình tạm.

### 21–24/11 — Hoàn thiện nội dung của chương

- C làm xong boss hai đòn; B và C thử công bằng hitbox/báo đòn.
- D chỉnh vị trí quái, camera, nhịp nghỉ và checkpoint trước boss.
- E bảo đảm phần thưởng đủ cho nâng cấp đầu; A tích hợp và xử lý chuyển màn.
- Mỗi ngày có một bản end-to-end. Mời người ngoài nhóm chơi sớm, ngay cả khi hình còn thô.

**Qua mốc khi:** hoàn thành một chương với cấu hình chơi thật, không cần lệnh debug hoặc người đứng cạnh giải thích. Sau **24/11 ngừng thêm hệ thống mới**.

### 25–27/11 — Playtest, sửa lỗi và cân bằng

- Ít nhất 3 người ngoài nhóm thử; ghi nguyên nhân vướng, không chỉ nhận xét “hay/dở”.
- Ưu tiên crash, kẹt tiến trình, reset hỏng, mất đồ và đòn không thể đọc.
- Chỉnh một nhóm thông số mỗi lần để biết thay đổi nào có tác dụng.
- Chạy liên tục và retry nhiều lần; xử lý input bị kẹt, danh sách entity/VFX không được dọn.

**Qua mốc khi:** không còn lỗi chặn vòng chơi; ít nhất 2/3 người thử hiểu mục tiêu và dùng được cơ chế chính mà không cần chỉ dẫn miệng. Đây là tiêu chí nội bộ với mẫu nhỏ, không phải thống kê tổng quát.

### 28–29/11 — Đóng gói và diễn tập

- Chốt một bản ứng viên phát hành; thử từ thư mục mới trên máy khác, không dùng sẵn class trong `bin/`.
- Cập nhật README theo phím và behavior thật; ghi hạn chế còn lại.
- Chuẩn bị demo 5–7 phút và phần giải thích trách nhiệm lớp. UML ngắn nếu nhóm thấy hữu ích, không coi là yêu cầu giảng viên chưa đưa ra.
- Chỉ nhận sửa lỗi cần thiết, kiểm tra lại tình huống liên quan trước khi đổi bản nộp.

**Qua mốc khi:** ít nhất hai thành viên tự dựng/chạy bản nộp được và cả nhóm biết cách demo khi một lần đánh boss thất bại.

### 30/11 — Ngày đệm

Kiểm tra gói nộp, hướng dẫn chạy, file cần gửi và demo lần cuối. Không dùng ngày này để thêm skill, đổi package hàng loạt hoặc cân bằng lại toàn bộ trang bị.

## 4. Mười đầu việc có thể tạo issue ngay

1. **T01 — Cấu hình chơi thật và build chuẩn.** Owner A+E, hoàn thành 17/11. Có một bộ level/HP/đồ/coin khởi đầu rõ; chạy từ source bằng JDK chung. Đồ test chỉ vào bằng chế độ test tách biệt.
2. **T02 — Phiên mới, thua và thử lại.** Owner A, phụ thuộc T01. Retry ba lần liên tiếp; enemy/NPC/panel trỏ đúng player; không còn đạn, time stop, input hoặc loot từ lần cũ. Hoàn thành 20/11.
3. **T03 — Luật hit và chết.** Owner B, phụ thuộc T01. Mỗi đòn chỉ gây số hit theo thiết kế; i-frame/chống choáng có định nghĩa; chết không cast hoặc nhận thưởng tiếp. Hoàn thành 20/11.
4. **T04 — Rat và Bat/biến thể.** Owner C, phụ thuộc contract T03. Báo đòn và vùng trúng khớp; có ít nhất hai cách tiếp cận khác nhau; không kẹt ở địa hình của D. Hoàn thành 20/11.
5. **T05 — Hướng dẫn và encounter theo tuyến.** Owner D, phụ thuộc T02+T04 để nghiệm thu đầy đủ. Người mới biết đi đâu, cổng mở đúng khi diệt quái; loot trên sàn không khóa cổng. Hoàn thành 21/11.
6. **T06 — Một active skill và chu trình Soul.** Owner B, phụ thuộc T03. Đủ năng lượng thì cast đúng một lần, thiếu thì báo rõ; dùng hết Soul vẫn có cách tiếp tục. Hoàn thành 21/11.
7. **T07 — Phần thưởng và một nâng cấp.** Owner E, phụ thuộc T01 và hook hoàn thành encounter của T05. Phần thưởng phát một lần, đủ coin/vật liệu, giao dịch không âm tiền và không mất phần dư stack. Hoàn thành 22/11.
8. **T08 — Boss hai đòn và chiến thắng.** Owner C, A+D tích hợp; phụ thuộc T02+T03+T05. Có báo đòn, cửa sổ phản công, boss chết dẫn tới kết quả đúng một lần. Hoàn thành 24/11.
9. **T09 — Playtest và sửa lỗi chặn chơi.** Owner E điều phối, mọi người sửa phần mình; bắt đầu khi T05 chơi được, chốt sau T08. Có ghi chép ít nhất 3 người và kiểm tra lại các lỗi đã sửa. Hoàn thành 27/11.
10. **T10 — Bản nộp và kịch bản demo.** Owner A, E kiểm tra độc lập; phụ thuộc T09. Chạy trên máy khác, README khớp bản phát hành, diễn tập một lần lỗi/thua và phục hồi được. Hoàn thành 29/11.

Không cần chờ một task xong toàn bộ mới viết phần độc lập của task sau. Tuy nhiên chỉ đánh dấu hoàn thành khi đường tích hợp hoạt động. Những ngày trên có thể dịch sớm hơn theo thời gian rảnh; tránh kéo dài liên tiếp rồi ăn hết đệm.

## 5. Nếu bị chậm, cắt theo thứ tự

1. Cắt lưu ra đĩa, nhánh thưởng, pha 2/đòn thứ ba của boss, lựa chọn build phụ.
2. Giảm phần skill/passive/socket được giới thiệu; chỉ giữ một active skill và một nâng cấp. Không cần xóa các hệ thống cũ khỏi repo để giảm scope trải nghiệm.
3. Nếu Bat thiếu ổn định, dùng biến thể quái mặt đất với nhịp đòn khác; giảm số encounter, tái sử dụng map và asset.
4. Nếu đến 24/11 vẫn chưa có vòng chơi hoàn chỉnh, chốt bản **5–8 phút**, một khu nhỏ và một boss hai đòn.

**Không cắt:** điều khiển đáng tin, mục tiêu rõ, thắng/thua, retry, tính đúng của tài nguyên và khả năng chạy trên máy nộp. Một boss nhỏ hoàn chỉnh có giá trị hơn ba boss chỉ đánh được trong môi trường debug.

## 6. Quy trình làm việc hằng ngày

- Đầu buổi, mỗi người ghi: hôm nay bàn giao hành vi gì, đang chờ ai, file dùng chung nào sẽ sửa.
- Mỗi PR giải quyết một hành vi, nêu cách thử và kết quả; có reviewer đọc phần ảnh hưởng.
- Trước ghép, cập nhật từ nhánh chung và chạy lại tình huống chính của phần mình.
- Cuối ngày, A hoặc người thay thế chạy tuyến menu → chơi → chết/retry → thắng. Ghi vấn đề ngay, không chờ tới ngày QA.
- Giữ bản chung có thể chạy; tính năng chưa xong có thể chưa đưa vào tuyến chính.

Định nghĩa “xong”: code đã ghép, behavior đúng trong game, người khác thử được, không phá tuyến chơi và tài liệu liên quan đã cập nhật. Không đánh dấu xong chỉ vì đã tạo lớp hoặc giao diện.

## 7. Sau khi nộp

Đầu tháng 12 chỉ chọn một mục tiêu: nâng chất lượng combat nếu người chơi khó điều khiển, hoặc mở một khu vực mới nếu họ đã thích vòng chơi. Sau đó mới đầu tư save/load, dữ liệu map và build phong phú. Quyết định dựa trên phản hồi thực tế của bản tháng 11, không dựa vào số tính năng còn thiếu so với game thương mại.

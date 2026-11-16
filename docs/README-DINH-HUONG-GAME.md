# Định hướng game: một cuộc phiêu lưu ngắn xoay quanh Soul

[Về README chính](../README.md) · [Kế hoạch triển khai](README-LO-TRINH.md)

Toàn bộ nội dung dưới đây là **đề xuất thiết kế cho bản tháng 11**, không phải mô tả những gì đã có đầy đủ. Mục tiêu: một người chưa biết repo có thể tự chơi một chương khoảng **10 phút**, với khoảng chấp nhận ban đầu **8–15 phút** không tính nhiều lần thử lại.

## 1. Lời hứa với người chơi

> Dùng kiếm mở đường, giữ linh hồn sáng và chọn đúng thời điểm giải phóng sức mạnh để vượt qua kẻ canh giữ bóng tối.

Chọn game hành động nhập vai 2D một người chơi, theo tuyến màn ngắn. Tận dụng chuyển động, combo, Soul, ánh sáng và NPC đang có. Bản tháng 11 chỉ cần một loại vũ khí chính, hai kiểu quái thường và một boss. Nhóm có thể chốt lại bối cảnh, tên boss và lời thoại mà không phải thay đổi vòng chơi này.

Ba điều cần khiến người chơi cảm nhận được:

- **Mình làm chủ nhân vật:** thao tác phản hồi nhất quán, đòn có khoảng cam kết rõ, né thành công có thể nhận biết.
- **Mình hiểu đối thủ:** nhìn tín hiệu trước đòn, chọn cách tránh, tìm khoảng trống để phản công.
- **Mình có một quyết định về Soul:** dùng sức mạnh ngay hay giữ tài nguyên cho tình huống tiếp theo.

Không đặt độ hay bằng số skill, số trang bị hay số particle. Sau mỗi tính năng mới, hỏi: nó làm quyết định nào của người chơi thú vị hơn?

## 2. Vòng chơi cần hoàn thiện

```mermaid
flowchart LR
    A[Trại: học di chuyển và đánh] --> B[Chạm trán: đọc đòn và né]
    B --> C[Nhận Soul và phần thưởng]
    C --> D[Chọn một nâng cấp]
    D --> E[Thử phối hợp cơ chế]
    E --> F[Checkpoint trước boss]
    F --> G[Boss]
    G -->|Thắng| H[Kết quả và chơi lại]
    G -->|Thua| F
```

**Trong vài giây:** quan sát → di chuyển/né → đánh → phản hồi trúng đòn → đổi vị trí.

**Trong một cuộc chạm trán:** học một tình huống → xử lý → nhận phần thưởng nhìn thấy được.

**Trong cả chương:** học cơ bản → dùng Soul → thử một nâng cấp → áp dụng vào boss → nhận kết thúc rõ ràng.

Trước hết hoàn thiện chuỗi này bằng map hiện có và một kẻ địch tạm làm đích cuối. Sau đó thay nội dung thử bằng encounter có chủ đích. Không chờ asset boss hoàn hảo mới kiểm tra điều kiện thắng.

## 3. Thiết kế chương đầu

### Đoạn A — Trại và khu luyện tập, khoảng 1–2 phút

Dùng lại `TrainingGroundMap` và dummy. Điểm xuất phát an toàn, máu đầy theo cấu hình chơi thật. Một dòng chỉ dẫn ngay gần vật cần tương tác: đi, nhảy, đánh dummy; tránh một bảng liệt kê tất cả phím lúc mở game.

Cho người chơi nhận biết thanh HP, stamina và Soul bằng hành động. Chỉ bắt buộc các phím di chuyển, nhảy, đánh và một cách né. Combo trên không, chạy và các hành động nâng cao là lựa chọn khám phá.

Điều kiện rời khu: đánh trúng dummy và chạm cổng/trigger. Không yêu cầu farm dummy. Dummy hướng dẫn không phát phần thưởng lặp vô hạn.

### Đoạn B — Rat đơn lẻ rồi một nhóm nhỏ, khoảng 2 phút

Rat đầu tiên dạy đọc đòn: đứng chuẩn bị cắn → đòn xuất hiện → hụt và hồi phục. Thêm một Rat ở lượt sau để kiểm tra chọn vị trí, không thả đông ngay từ đầu.

Phần thưởng chắc chắn gồm đủ tài nguyên cho **một lần nâng cấp đầu tiên**. Coin và loot ngẫu nhiên bổ sung niềm vui, nhưng không quyết định người chơi có được học cơ chế hay không.

### Đoạn C — Soul và phối hợp quái, khoảng 2–3 phút

Cho một active skill được mở và gán sẵn, có hướng dẫn ngắn cách dùng. Tận dụng `Bat` để tạo đối thủ có hướng tiếp cận khác Rat, nhưng cần kiểm tra AI/va chạm trước khi đưa vào.

Sắp xếp lần đầu gặp Bat riêng, sau đó mới phối hợp một Bat với một Rat. Soul giúp giải quyết áp lực; kiếm và né vẫn đủ để thắng nếu người chơi tiêu hết năng lượng.

Một nhánh ngắn chứa vật thưởng tùy chọn có thể thêm nếu tuyến chính đã ổn. Cấm khóa đường bắt buộc bằng một tài nguyên có thể dùng hết mà không hồi lại được.

### Đoạn D — Chuẩn bị và boss, khoảng 2–4 phút

Đặt checkpoint ở vị trí an toàn gần boss, cung cấp lượng HP/Soul khởi đầu ổn định. Hiển thị mục tiêu rõ: đánh bại kẻ canh giữ để mở lối ra. Có thể dùng cùng map và các vùng trigger cho bản đầu; không bắt buộc xây nhiều TMX mới.

Sau chiến thắng: dừng nguy hiểm, hiện xác nhận hoàn thành, thống kê ngắn và lựa chọn chơi lại/menu. Người chơi phải nhận ra đã kết thúc, không tiếp tục đi trong map không mục tiêu.

## 4. Luật Soul nên chốt

Code hiện đã có Soul, năng lượng, ánh sáng, trạng thái giải phóng và kỹ năng tiêu năng lượng. Đề xuất cho bản ngắn:

1. Nguồn hồi chính là đánh bại đối thủ; checkpoint cấp mức khởi đầu đã định. Cơ chế cụ thể phải có đường hồi phục ngay cả khi thanh đã cạn.
2. Chi tiêu chính là **một active skill hữu ích**. Không thêm một ultimate mới chỉ để làm màn trình diễn.
3. Ánh sáng thể hiện mức năng lượng, nhưng nền tối nhất vẫn phải cho nhìn rõ sàn, quái và tín hiệu báo đòn. Không phạt người đang yếu bằng việc làm game không thể đọc được.
4. Giải phóng/thu Soul bằng `R` phải có hướng dẫn và trạng thái dễ nhận biết. Nếu người thử không hiểu sau một lần hướng dẫn, đơn giản hóa cách trình bày hoặc cơ chế trước khi thêm chức năng.
5. Hiệu ứng dừng thời gian của `SoulRelease` cần ngắn và có mục đích. Đo xem nó tạo khoảnh khắc thú vị hay làm gián đoạn chiến đấu khi dùng lại nhiều lần.

Ví dụ để thử cân bằng, **chưa phải thông số chốt**: thang 100 năng lượng, một skill tốn khoảng 20–30, một encounter ngắn hoàn lại đủ cho 1–2 lần dùng. Chỉnh nguồn hồi, chi phí và giá trị skill cùng nhau sau playtest. Nếu giữ drain theo thời gian, phải đổi từ tick ra thời gian rõ ràng và không để đứng đọc hướng dẫn cũng bị phạt.

## 5. Một boss đủ đáng nhớ

Tên tạm: **Kẻ giữ đèn**. Có thể tái sử dụng sprite phù hợp hoặc biến thể quái đang có. Nét riêng nằm ở nhịp đánh; sprite to và HP cao chưa đủ tạo boss.

Ba hành vi tối đa cho bản tháng 11:

- **Quét gần:** giơ vũ khí/báo sáng rõ → quét trước mặt → có khoảng hở sau đòn. Người chơi tránh ra sau hoặc lùi khỏi tầm.
- **Lao thẳng:** báo hướng trước → khóa hướng → lao → dừng đủ lâu để phản công. Không quay tức thì theo player trong khi đã lao.
- **Đòn gây áp lực từ xa:** báo vùng/hướng → đạn hoặc sóng dễ thấy → để lại lối tránh. Dùng lại projectile nếu phù hợp; không cần thêm một hệ phép riêng.

Làm **hai hành vi đầu** thật ổn trước; hành vi thứ ba là phần có thể cắt. Chỉ thêm pha 2 dưới nửa HP khi pha đầu đã công bằng: đổi cách kết hợp hoặc nhịp nghỉ, tránh cùng lúc tăng tốc, sát thương và số quái.

Mốc thử ban đầu: báo đòn khoảng 0,4–0,8 giây; trận khoảng 60–120 giây với bộ đồ chuẩn. Đây là điểm xuất phát để thử, không phải quy tắc cố định. Không để crit hoặc loot may rủi là điều kiện thắng. Người chơi chết phải mô tả được “mình né sớm/quá muộn/đứng sai chỗ”.

## 6. Trang bị và nâng cấp vừa đủ

Bản demo cần kiếm khởi đầu, một món thay thế hoặc một lần nâng cấp tạo khác biệt dễ nhận ra. Dùng NPC thợ rèn hiện có để có một lựa chọn trước boss; bảo đảm đủ coin **và vật liệu** bằng phần thưởng theo mốc.

Giới hạn đường nâng cấp bắt buộc ở mức đơn giản, thành công chắc chắn. Có thể tận dụng các mức nâng thấp đang có xác suất 100%, sau khi kiểm tra chi phí. Không bắt người thử dùng reforge, infuse, socket và cây passive lớn chỉ để vượt chương đầu.

Để tạo khả năng chơi lại sau khi bản chính ổn, thử hai hướng có đánh đổi: kiếm an toàn và Soul chủ động. Có thể chọn vài node hiện có theo một nhánh dễ hiểu; chưa cần thêm node mới hoặc hệ class mới.

## 7. Điều khiển, hình ảnh và âm thanh

- Hướng dẫn xuất hiện đúng lúc: nhắc né trước đòn đầu, nhắc Soul lúc đã có năng lượng, nhắc `E` khi gần NPC.
- Giữ phím hiện tại trong lúc hoàn thiện logic; nếu đổi thì đổi đồng bộ code, HUD và README. Hướng lâu dài là input action có thể gán lại phím.
- Nếu cần input buffer/coyote time, thử trên tình huống người mới hay bấm hụt; thêm từng cơ chế nhỏ. Không biến mọi hành động thành có thể hủy tùy ý, vì sẽ mất ý nghĩa chọn thời điểm ra đòn.
- Phân biệt đòn nguy hiểm với particle trang trí bằng hình dạng, vị trí và âm thanh, không chỉ bằng màu.
- Rung màn và hitstop phải giúp cảm nhận va chạm, không che tín hiệu của kẻ địch. Nút tắt rung phải thực sự có tác dụng.
- Ưu tiên SFX trúng đòn, né, bị đánh, nhận Soul và thắng. Một nhạc nền phù hợp đủ cho bản đầu; trình tìm nhạc không phải mục tiêu gameplay.

## 8. Dấu hiệu bản game đang tốt lên

Với ít nhất 3 người ngoài nhóm, thử không hướng dẫn miệng. Mục tiêu ban đầu là ít nhất 2 người tự hiểu di chuyển/đánh trong phút đầu, hiểu mục tiêu trước phút thứ hai và mô tả được công dụng Soul sau chương đầu.

Ghi lại chỗ họ đứng chờ, bấm không ra hành động, chết không hiểu lý do và thời gian dành trong menu. Nếu phần lớn thời gian là mở bảng hoặc đi qua đoạn trống, sửa nhịp màn trước khi thêm loot. Mẫu thử nhỏ chỉ để phát hiện vấn đề; không coi các tỷ lệ này là đánh giá thống kê về chất lượng game.

Sau 30/11, mở thêm một khu vực và một loại quái tạo quyết định mới nếu nền đã ổn. Save/load, nhánh build và nội dung dài hơn phải phục vụ người muốn quay lại chơi, thay vì kéo dài bằng grind.

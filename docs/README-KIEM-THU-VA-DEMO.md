# Kiểm thử, playtest và bản demo cuối tháng 11

[Về README chính](../README.md) · [Lộ trình và người phụ trách](README-LO-TRINH.md)

Các checklist dưới đây là **công việc nhóm cần thực hiện**, không phải kết quả đã đạt. Trong đợt khảo sát 16/11/2026 chỉ xác nhận biên dịch thành công 119 file Java bằng JDK 25.0.5; chưa mở cửa sổ chơi, đo FPS hoặc xác nhận các luồng bằng playtest.

## 1. Kiểm tra nhanh sau mỗi lần tích hợp

Người tích hợp chạy tuyến sau từ một phiên mới, dùng bộ khởi đầu thật:

- [ ] Mở menu → vào chơi, nhân vật xuất hiện đúng chỗ, camera và HUD hợp lý.
- [ ] Đi, nhảy, đánh, né; thử sát tường và mép sàn để phát hiện xuyên/kẹt địa hình.
- [ ] Giữ phím di chuyển → chuyển ứng dụng → thả phím → quay lại: nhân vật không tiếp tục tự đi.
- [ ] Mở/đóng túi đồ, nói chuyện NPC, vào menu rồi resume: không cast hoặc đánh ngoài ý muốn.
- [ ] Đánh bại quái, nhận thưởng, mở lối; vật rơi còn trên sàn không bị tính là quái chưa chết.
- [ ] Dùng một skill Soul khi đủ và khi thiếu tài nguyên; có phản hồi đúng.
- [ ] Chết → retry → tiếp tục điều khiển và tương tác; không còn đối tượng của phiên cũ.
- [ ] Đánh bại boss → kết quả → new game: mục tiêu, thưởng và enemy trở về trạng thái ban đầu.

Ở mốc chưa có boss, dùng mục tiêu thử để kiểm tra vòng kết thúc. Khi boss đã được ghép, phải thử với boss thật.

## 2. Các case luật game quan trọng

### Damage, hành động và tài nguyên

- Một cú đánh chạm nhiều frame chỉ gây đúng số hit thiết kế; đòn mới vẫn đánh được mục tiêu cũ.
- Nhiều enemy đánh trong cùng tick tuân thủ chính sách i-frame; phân biệt miễn sát thương và miễn choáng.
- Shield còn đủ, shield vừa cạn và damage tràn sang HP đều theo cùng đặc tả. Không để HP/shield âm sau khi áp dụng; HUD và logic phải thống nhất.
- Hết stamina thì không vào trạng thái tiêu stamina; từ chối cast không trừ Soul hoặc bật cooldown.
- Đang chết không nhảy, cast, hút thêm lợi ích ngoài luật đã chốt; giữ phím skill không thoát khỏi state chết.
- Projectile vẫn dùng hệ số theo chính sách đã chốt khi owner đổi từ cast sang chạy hoặc đánh thường.
- Passive phản đòn/crit không tạo vòng gọi sát thương vô hạn hoặc làm cờ kết quả của đòn trước bị ghi đè.
- Hitstop, pause, mở inventory và Soul timestop có chính sách rõ đối với cooldown/regen; khi thoát phải tiếp tục bình thường.

Với công thức thuần, cố định đầu vào và nguồn ngẫu nhiên để test crit/block/giáp; kiểm tra bất biến và trường hợp biên. Tránh test kiểu chỉ so một getter với field do chính test vừa gán.

### Inventory và nâng cấp

- Túi còn chỗ: nhặt một món, túi tăng đúng một món, vật rơi biến mất đúng một lần.
- Túi đầy: món không nhận được phải còn ở thế giới hoặc có thông báo rõ; không mất im lặng.
- Stack gần đầy: ví dụ giới hạn 99, đang có 98 và nhặt thêm 5 thì tổng còn sở hữu/nhặt được phải là 103, theo chính sách tách stack hoặc giữ phần dư. Đây là ví dụ kiểm thử, không khẳng định `maxStack` hiện là 99.
- Có stack chưa đầy nhưng túi hết slot: gộp được nếu thiết kế cho phép.
- Hai equipment cùng ID là hai instance độc lập; nâng cấp/socket một món không làm đổi món còn lại hoặc template.
- Thiếu coin hoặc một loại vật liệu: giao dịch từ chối, không trừ bất kỳ phần nào. Nhấn nhanh hai lần không làm âm tài nguyên.
- Trang bị/tháo ra nhiều lần không cộng dồn stat ngoài ý muốn; gọi tính lại stat nhiều lần với cùng dữ liệu phải ra cùng kết quả.
- Vật liệu chắc chắn từ encounter đủ trả toàn bộ chi phí nâng cấp đầu tiên, không chỉ đủ coin.

### Tiến trình và reset

- Enemy chết chỉ cấp EXP/loot một lần, kể cả animation dead còn được update; dummy hướng dẫn không thành nguồn farm bắt buộc.
- Vào/ra vùng trigger nhiều lần không spawn lại cùng đợt vô hạn hoặc phát thưởng nhiều lần.
- Retry phục hồi một snapshot checkpoint nhất quán: không giữ phần thưởng sau checkpoint mà đồng thời respawn nguồn thưởng để nhân đôi vô hạn. Nhóm phải ghi rõ dữ liệu nào giữ, dữ liệu nào reset.
- Thử retry ít nhất 3 lần, gồm lúc đang có projectile, đang giải phóng Soul và sau khi vào NPC UI.
- Sau new game, quái đuổi đúng nhân vật, NPC mở đúng túi đồ, camera không giữ tọa độ cũ.
- Chết và boss chết gần cùng tick phải có quy tắc thắng/thua rõ, không mở cả hai màn kết quả.

Nếu chọn làm save ra đĩa sau P0: thêm test save → tắt → mở → load; kiểm tra ID, level, roll/substat, slot và tiến trình không đổi. File thiếu/hỏng hoặc sai version có thông báo và đường bắt đầu game mới. Không coi lưu được vài con số là save toàn phiên thành công.

## 3. Tự động hóa vừa đủ cho môn Java

Ưu tiên test các luật có thể chạy không cần cửa sổ: damage, cộng stat, stack/capacity, chi phí upgrade và điều kiện phát thưởng. Nếu chưa tách logic khỏi panel, đó là lý do tốt để tách phần nhỏ ấy, không phải lý do viết lại toàn bộ engine.

Có thể dùng JUnit nếu nhóm chọn thư viện Java cho test, hoặc một chương trình test Java nhỏ dùng kiểm tra rõ và ném `AssertionError`. Nếu dùng từ khóa `assert`, phải bật `-ea` khi chạy. Chưa cần đưa framework test vào chỉ để khẳng định class khởi tạo được.

Tự động hóa không thay thế thử collision, animation, input, UI, âm thanh và độ thú vị. Sau sửa một lỗi, chạy case tái hiện và tuyến tích hợp liên quan; mở rộng test khi có thay đổi/rủi ro mới, tránh chạy lặp toàn bộ một cách máy móc.

## 4. Thử độ ổn định và hiệu năng

Mục tiêu thiết kế là 1280×720 và khoảng 60 update/giây như loop hiện tại; chưa có đo đạc để khẳng định đạt trên máy nào. Ghi máy, JDK, độ phân giải và bản code khi đo.

- Chơi liên tục khoảng 20–30 phút, gồm giao tranh, NPC, Soul, nhiều lần retry và một lần new game.
- So sánh số enemy/projectile/particle/VFX trước và sau cùng một chu kỳ retry; tìm lượng đối tượng tăng mãi thay vì kết luận leak từ một mẫu bộ nhớ.
- Thử lúc Soul tạo nhiều mảnh/ánh sáng; ghi đoạn giật và thao tác để tái hiện. Ưu tiên giới hạn hiệu ứng trang trí trước khi giảm tính rõ ràng của báo đòn.
- Phân biệt tốc độ update với tốc độ vẽ thực tế. Counter trong `gamepanel.run()` hiện không chứng minh Swing đã vẽ đủ số frame đó.
- Kiểm tra âm thanh khi nhiều hit liên tiếp, thoát game và phát/dừng nhạc. Ghi exception hoặc đứng hình; không bỏ qua vì “máy mình vẫn chạy”.

Không tối ưu bằng object pool, đa luồng hoặc đổi renderer khi chưa đo được chỗ nghẽn. Ưu tiên tránh làm việc nặng mỗi frame và kiểm soát vòng đời đối tượng.

## 5. Buổi playtest 15–20 phút

Mời ít nhất 3 người chưa tham gia code. Nói một câu: “Bạn hãy thử hoàn thành màn này”, sau đó quan sát và ghi chép. Chỉ giúp khi họ thật sự không thể tiếp tục; ghi rõ đã phải giúp ở đâu.

Mỗi lượt ghi:

- Mã bản build và người quan sát; có dùng bộ khởi đầu chuẩn không.
- Bao lâu đến lần đánh trúng đầu, lần né chủ động đầu và lần dùng Soul có mục đích đầu.
- Chỗ không biết đi đâu, phím bấm không có phản hồi, chữ khó đọc hoặc menu mất nhiều thời gian.
- Số lần chết, vị trí và nguyên nhân theo lời người chơi; tách hiểu sai cơ chế khỏi lỗi code.
- Thời gian tới boss và hoàn thành; kết thúc lượt chơi vì thắng, vì khó hay vì không muốn tiếp tục.

Sau lượt chơi hỏi: “Bạn đang cố làm gì?”, “Soul giúp bạn thế nào?”, “Lần chết nào thấy khó hiểu?”, “Bạn có muốn thử lại; vì sao?”. Không hỏi dẫn dắt kiểu “combo này rất mượt đúng không?”.

Mốc tham khảo: ít nhất 2/3 người tự hiểu cách đánh trong phút đầu, mục tiêu trong hai phút đầu và công dụng Soul sau màn. Không ép tỷ lệ thắng cao bằng cách cho đồ test; một trận khó nhưng hiểu cách cải thiện vẫn có giá trị. Ba người là mẫu để tìm vấn đề, không đủ kết luận chất lượng đại diện cho mọi người chơi.

## 6. Ghi lỗi sao cho sửa được

Mỗi issue ghi **bản code, điều kiện ban đầu, bước tái hiện, kết quả mong đợi, kết quả thực tế và tần suất**. Thêm ảnh/video hoặc stack trace nếu có; đính kèm cấu hình/seed khi cần.

Ví dụ: “Bản X, bộ khởi đầu chuẩn. Mở Soul → trong animation bị Rat giết → retry. Mong đợi world cập nhật bình thường; thực tế enemy đứng im. Lặp lại 3/3 lần.” Đây là mẫu tình huống để ghi lỗi, không khẳng định lỗi này đã được quan sát trong repo.

Ưu tiên xử lý:

- **Chặn phát hành:** không mở được, crash, không thắng/retry được, mất hoặc nhân đôi tài nguyên đáng kể.
- **Ảnh hưởng trải nghiệm chính:** input kẹt, hitbox sai, đòn không có cách đọc, mục tiêu không rõ.
- **Hoàn thiện:** căn chữ, trang trí, animation phụ, âm thanh ít ảnh hưởng.

## 7. Bản nộp phải tự chạy được

- [ ] Chốt cùng phiên bản JDK cho người build và người chạy; ghi rõ requirement trong README bản cuối.
- [ ] Đóng gói đủ class/JAR, `res`, JLayer và nhạc thực sự dùng; kiểm tra cả trường hợp đường dẫn thư mục có khoảng trắng.
- [ ] Nếu đóng JAR, kiểm tra resource classpath riêng với thư mục `Music` đang được đọc từ filesystem. Copy tài nguyên vào gói thôi chưa chứng minh đường dẫn đúng.
- [ ] Chạy trên máy khác hoặc thư mục mới không dựa vào workspace VS Code và class cũ.
- [ ] Nút PLAY/CONTINUE/NEW GAME thể hiện đúng hành vi; phím trong game khớp hướng dẫn.
- [ ] Không để giao diện hứa settings hoặc tính năng chưa hoạt động; ghi hạn chế thực tế còn lại.
- [ ] Lập danh sách nguồn/tác giả/điều kiện sử dụng của asset và nhạc dùng trong bản gửi; các mục chưa rõ cần được xác minh, không tự ghi là tài nguyên nhóm tạo.
- [ ] Cả A và E tự thực hiện quy trình build/chạy được; có một bản ổn định để quay về nếu bản cuối lỗi.

## 8. Kịch bản demo 5–7 phút

1. **Khoảng 30 giây:** nói mục tiêu game, nền Java/Swing và điểm nhấn Soul.
2. **Khoảng 1 phút:** bắt đầu mới, đi/nhảy/đánh/né, chứng minh hướng dẫn trong game đủ hiểu.
3. **Khoảng 1–2 phút:** encounter, dùng Soul, nhận phần thưởng và thực hiện một nâng cấp.
4. **Khoảng 1–2 phút:** boss có hai đòn, cho thấy báo đòn và cách phản công; nếu thua thì retry ngay để chứng minh vòng chơi.
5. **Khoảng 1–2 phút:** giải thích một luồng OOP từ input → action state → hit → HP → phản hồi, và cách thêm hành vi mà không sửa mọi lớp.

Không mở toàn bộ cây kỹ năng/socket/reforge nếu chúng không đóng góp vào câu chuyện demo. Có thể chuẩn bị chế độ demo riêng để tới boss nhanh, nhưng phải nói rõ đó là chế độ demo và đã có lượt chơi từ đầu được kiểm tra. Video dự phòng hữu ích nếu thiết bị trình chiếu gặp sự cố; không thay cho bản chạy thật.

Mỗi thành viên nên giải thích được lớp mình sở hữu, một quyết định thiết kế, một lỗi đã xử lý và cách kiểm chứng. Đây là chuẩn bị nội bộ cho môn OOP, không phải rubric do giảng viên đã yêu cầu.

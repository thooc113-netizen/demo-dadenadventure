# DaDen Adventure

Game hành động nhập vai 2D nhìn ngang, viết bằng Java với Swing/AWT. Repo hiện có nền tảng chiến đấu, trạng thái nhân vật, Soul, vật phẩm, kỹ năng, NPC và dựng hình. Hướng phát triển đề xuất là **hoàn thành một chương chơi khoảng 10 phút thật rõ ràng, có thử thách và có kết thúc**.

Bộ tài liệu này được viết sau khi khảo sát mã nguồn ngày **16/11/2026**, cho **nhóm 5 người, mục tiêu hoàn thành trước hết tháng 11**. Mốc lập kế hoạch là **30/11/2026**; yêu cầu môn học được cung cấp là dùng Java. Các phần ghi “đề xuất” chưa được triển khai trong code.

**Cập nhật triển khai người A:** đã thêm phiên mới, pause/resume, kết quả, retry checkpoint RAM và script build/test/đóng gói. Xem [bàn giao người A](docs/README-NGUOI-A.md) để chạy bản hiện tại và nối nội dung của B/C/D/E. Phần khảo sát và ánh xạ phím bên dưới phản ánh bản ban đầu; hiện `Esc` hoặc `S` trong màn chơi sẽ pause vào menu.

**Cập nhật triển khai người B:** đã thống nhất damage/i-frame/stamina, skill cast và chu trình Soul; giao diện chuyển sang tiếng Anh. Các màn dùng lại phông chữ cũ; mục tiêu/hướng dẫn góc trái phía dưới màn chơi dùng cùng phông với bảng Soul góc trên phải. Xem [bàn giao người B](docs/README-NGUOI-B.md) cho luật chiến đấu, API tích hợp và kiểm thử. Kỹ năng Dark Blister có sẵn ở `U`, kiếm hồi Soul khi đánh trúng quái.

## Đọc theo thứ tự nào?

1. [Hiện trạng repo](docs/README-HIEN-TRANG.md): đã có gì, thiếu gì, các điểm cần xử lý trước khi thêm nội dung.
2. [Định hướng game](docs/README-DINH-HUONG-GAME.md): trải nghiệm muốn tạo, vòng chơi, Soul, màn đầu và boss.
3. [Lộ trình đến 30/11](docs/README-LO-TRINH.md): phạm vi bắt buộc, phân việc 5 người, mốc nghiệm thu và cách cắt việc khi chậm.
4. [Kiến trúc OOP](docs/README-KIEN-TRUC-OOP.md): tận dụng thiết kế đang có, tách trách nhiệm ở đúng chỗ, tránh viết lại toàn bộ.
5. [Kiểm thử và demo](docs/README-KIEM-THU-VA-DEMO.md): kiểm tra luật game, thử với người mới và chuẩn bị bản nộp.
6. [Hướng dẫn người C](docs/README-NGUOI-C.md): hoàn thiện Rat/Bat, đề xuất boss Mimic, nhịp đòn đánh, API tích hợp và tiêu chí bàn giao.
7. [Hình ảnh và tài nguyên quái](docs/README-TAI-NGUYEN-QUAI.md): sprite sẵn có, tạo hình, frame mapping, nguồn asset/âm thanh và cách ghi công.

**Nếu nhóm chỉ họp được một buổi:** đọc định hướng và lộ trình, chốt một người tích hợp, rồi làm luồng `vào chơi → đánh quái → chết/chơi lại → thắng` trước.

## Hướng đi được đề xuất

Người chơi dùng kiếm và một linh hồn đồng hành để vượt qua một khu vực bị bóng tối bao phủ. Chiến đấu tạo năng lượng Soul; dùng năng lượng đúng lúc tạo lợi thế, nhưng vẫn phải đọc đòn và di chuyển hợp lý. Đây là hướng thiết kế tận dụng hệ thống có sẵn, chưa phải cốt truyện chính thức của nhóm.

Ba ưu tiên cho bản tháng 11:

- **Đánh và né có phản hồi rõ:** nhìn được đòn sắp tới, biết vì sao trúng hoặc hụt, điều khiển đáng tin cậy.
- **Một hành trình hoàn chỉnh:** hướng dẫn ngắn, vài cuộc chạm trán có chủ đích, boss, thắng/thua và chơi lại.
- **Một điểm riêng dễ nhớ:** Soul có ích trong quyết định chiến đấu và gắn với ánh sáng đang có.

Tạm đóng băng việc mở rộng cây kỹ năng, thêm nhiều bậc trang bị, nhiều màn hoặc trình phát nhạc. Các hệ thống này chỉ đáng mở rộng sau khi lượt chơi đầu đã thú vị. “Game hay nhất” trong thời gian này nên được hiểu là bản nhỏ mà người mới tự chơi được và muốn thử lại.

## Chạy mã nguồn hiện tại trên Windows

### Điều kiện đã xác nhận

- Đã biên dịch thành công **119 file `.java` với OpenJDK/javac 25.0.5** và `lib/jlayer-1.0.1.jar`.
- Entry point là [`main.initiator`](src/main/initiator.java).
- `res/` phải nằm trong classpath; trình phát MP3 đọc thư mục `Music/` theo thư mục làm việc.
- Chưa thực hiện playtest bằng cửa sổ game trong đợt khảo sát này. Biên dịch thành công chưa xác nhận hình ảnh, âm thanh, FPS hoặc gameplay hoạt động đúng trên máy khác.

Chưa xác nhận JDK tối thiểu. `Entity.java` và `DamageCal.java` có import `java.lang.foreign.PaddingLayout` không dùng tới; API này được ghi nhận từ Java 22 trong [tài liệu Oracle](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/foreign/PaddingLayout.html). Nhóm nên thống nhất JDK 25 cho bản hiện tại; nếu cần JDK khác, xử lý tương thích và build lại trước khi ghi hỗ trợ.

### PowerShell

Mở terminal **tại thư mục gốc repo**, chạy đoạn sau. Thư mục class được tạo riêng trong thư mục tạm để tránh dùng nhầm class cũ trong `bin/` hoặc `build/`.

```powershell
java -version
javac -version

$dadenBuild = Join-Path ([System.IO.Path]::GetTempPath()) ('daden-run-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $dadenBuild | Out-Null
$dadenSources = @(Get-ChildItem -LiteralPath src -Recurse -File -Filter '*.java' | ForEach-Object { $_.FullName })
& javac -encoding UTF-8 -cp 'lib/*' -d $dadenBuild @dadenSources
if ($LASTEXITCODE -ne 0) { throw 'Build thất bại; xem lỗi javac phía trên.' }
& java -cp "$dadenBuild;res;lib/*" main.initiator
```

Phần biên dịch với các tham số tương ứng đã được chạy khi khảo sát; dòng mở game được cung cấp để nhóm tự chạy. Ý nghĩa `-encoding`, `-cp` và `-d` xem [hướng dẫn javac](https://docs.oracle.com/en/java/javase/25/docs/specs/man/javac.html).

Trong VS Code, [settings hiện tại](.vscode/settings.json) đã khai báo `src`, `res` và JLayer. Chạy `main.initiator`; nếu launch profile trỏ tới tên project cũ, kiểm tra lại profile thay vì đổi package để né lỗi. Bộ tài liệu này không sửa cấu hình IDE.

### Phím hiện tại theo mã nguồn

Đây là ánh xạ trong [`KeyHandler`](src/entities/KeyHandler.java), chưa phải thiết kế điều khiển cuối cùng. Một số hành động chỉ dùng được trong trạng thái phù hợp hoặc sau khi mở khóa/gán kỹ năng.

- `A / D`: di chuyển; `Shift`: chạy; `Space`: nhảy.
- `J`: đánh; `Q`: né lùi; `Ctrl`: hành động dash; `N`: hành động air slam.
- `U / I / O`: ba ô kỹ năng; database hiện đăng ký hai loại active skill.
- `R`: kích hoạt/thu Soul theo trạng thái; `1`: yêu cầu đòn Soul barrage.
- `B`: túi đồ; `E`: tương tác NPC ở gần.
- `S`: về menu từ màn chơi; `M`: trình phát nhạc offline.
- `Esc`: đóng một số màn phụ theo xử lý của từng state; chưa nên mô tả là nút pause thống nhất toàn game.

## Bản đồ mã nguồn

- `src/main/`: khởi động, panel, vòng lặp, âm thanh và MP3.
- `src/GameStates/`: màn chơi/menu/túi đồ/NPC và các panel giao diện.
- `src/states/`: trạng thái hành động của thực thể; khác với trạng thái màn hình ở trên.
- `src/entities/`: nhân vật, quái, va chạm, sát thương, Soul, projectile, vật rơi và hiệu ứng.
- `src/items/`: dữ liệu vật phẩm, inventory, trang bị, vật liệu, gem và registry.
- `src/Skill/`: active skill, passive node và keystone.
- `src/Map/`, `src/tiles/`: map, TMX/CSV, tileset, nền và ánh sáng.
- `res/`, `Music/`, `lib/`: tài nguyên và thư viện hiện có.

Game vẫn viết bằng Java khi dùng Swing/AWT và thư viện Java. Repo hiện có JLayer cho MP3; chưa phải project chỉ phụ thuộc Java standard library. Không cần đổi engine hoặc đưa ngôn ngữ lập trình khác vào để thực hiện lộ trình này.

## Phạm vi của đợt khảo sát

Chỉ bổ sung README định hướng; không chỉnh sửa mã nguồn, asset hoặc cấu hình. Nội dung dựa trên đọc các luồng chính và biên dịch, không phải chứng nhận mọi tính năng đã chạy ổn. Các tiêu chí và con số thiết kế trong tài liệu là mục tiêu để nhóm đo, chưa phải kết quả playtest.

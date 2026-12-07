---
name: game-feel-vfx-audit
description: Kiểm tra tĩnh (static audit) các thiếu sót về Game Feel và VFX cho game 2D Java với chi phí token tối thiểu. Chỉ dùng khi người dùng yêu cầu rà soát lỗi cảm giác điều khiển, state machine, hitstop hoặc hiệu ứng VFX.
---

# Game Feel & VFX Token-Lean Audit

## 1. Quy tắc tiết kiệm token (Bắt buộc)
- **Không đọc toàn bộ dự án.** Chỉ đọc file được người dùng tag bằng `@` hoặc tìm bằng `grep` theo từ khóa trước khi mở đúng đoạn dòng liên quan.
- **Mỗi lần chỉ kiểm tra 1 nhóm:** Hỏi hoặc chọn đúng 1 mảng (`state-movement`, `combat-hitstop`, hoặc `vfx-feedback`) nếu người dùng chưa chỉ rõ.
- **Không tự chạy biên dịch/mô phỏng 60 FPS** trừ khi người dùng yêu cầu rõ ràng.
- **Nếu đã có file tóm tắt (`docs/game-feel-audit.md`)**, đọc file đó trước thay vì đọc lại code gốc.

## 2. Checklist kiểm tra nhanh
- **State & Điều khiển (`state-movement`):**
  - Input nhảy/đánh dùng edge-trigger hay giữ phím; có input buffer khi chuyển state hoặc trong lúc hitstop không.
  - Các state chuyển tiếp (`IdleToWalk`, `WalkToIdle`, `RunTurn`, `RollLanding`) có cho phép cancel sớm theo input thực tế không.
  - State né (`Dodge`, `Slide`) hoặc `HitState` có gọi `super.update()` để không bị treo lơ lửng khi trượt khỏi mép đất không.
- **Chiến đấu & Tài nguyên (`combat-hitstop`):**
  - Hitstop có làm mất input click chuột/phím bấm trong thời gian dừng khung hình không.
  - Kiểm tra stamina/cooldown có đồng nhất trước khi `enter()` state để tránh âm tài nguyên không.
  - `isinvincible` / i-frame có thực sự được kiểm tra trong hàm nhận sát thương (`takeDamage`) không.
- **VFX & Phản hồi (`vfx-feedback`):**
  - Đòn đánh trúng có đi kèm phản hồi đủ rõ không: hit-flash trắng, hitstop, rung camera (screen shake), knockback, tia lửa/hạt (particles) và âm thanh đồng bộ đúng hit-frame.
  - Thời lượng animation (`slowness` × số frame) có khớp với thời điểm gây sát thương và VFX decay không.

## 3. Định dạng trả lời
- Không viết mở bài/kết bài dài dòng. Trả lời bằng 1 bảng duy nhất:
  `| Mảng | Vị trí (File:Dòng) | Thiếu sót / Vấn đề | Cách sửa ngắn |`
- Cuối bảng chỉ liệt kê tối đa 3 việc ưu tiên sửa trước.